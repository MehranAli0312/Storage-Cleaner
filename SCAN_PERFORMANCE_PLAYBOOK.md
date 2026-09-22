# Scan Performance Playbook

Handover context for making **any scan-driven screen** load fast in an Android + Compose +
MVVM + Koin cleaner-style app: photos, videos, audio, documents (pdf / doc / xls / zip),
large files, installed apps, junk / folder scans, WhatsApp media.

**How to use this file**

- New session in this repo: `@SCAN_PERFORMANCE_PLAYBOOK.md` plus "apply this to <screen>".
- Another project: paste the whole file, then say "apply this to <screen>". Section 8 has the
  short ready-to-paste prompts.
- Read section 5 first to find which **source family** your feature belongs to. The six layers
  are the same everywhere; only the version signal and the expensive per-item op change.

Everything here is implemented and build-verified (`assembleDebug`) in this repo, and the finished
work was run on a physical device (Vivo 2130, Android 14 / API 34): Home, File Cleaner, App
Manager, Trash, Junk Cleaner, Data Eaters, Screen Time and the app-usage detail all render real
data with no crash and no Koin failure. Nothing has been profiled with a profiler yet - the
numbers below are structural (walks removed, syscalls removed), not measured.

---

## 1. The six symptoms

Look for these before writing any code. Each one has a distinct fix.

**S1 - Loader spins forever when permission is missing.**
The screen only starts the scan when permission is granted, so the state never leaves `Idle`,
and the mapper treats `Idle` as `Loading`. Detection: `if (hasPermission) viewModel.load()` in a
`LaunchedEffect`, plus `isLoading = state is Loading || state is Idle`. The other shape of the
same bug: the data source returns `emptyList()` when permission is missing, so the screen shows
**Empty** ("no apps found") instead of **Locked**.

**S2 - Shimmer until the scan is 100% done.**
State goes `Loading` then `Content`, with nothing in between. On a 10k-item device that is
minutes of shimmer. Detection: the scan function returns `List<T>` instead of emitting.

**S3 - The same cursor / package list is walked N times.**
Every feature that needs "all images" calls `repository.getImages().toList()` separately. With
6 tiles on one screen this was 3 image walks + 2 video walks on every screen entry. Same bug in
non-media code: documents and large files each walk `MediaStore.Files` end to end; apps call
`getInstalledPackages()` + `queryUsageStats()` once per tab.
Detection: grep for `.toList()` on a data flow, or for repeated `getInstalledPackages`, and
count the call sites.

**S4 - Per-row waste inside the loop.**
Things like `file.exists() && file.length() > 0` (two stat syscalls where one does), and eager
`toReadableSize()` / `toReadableDate()` string formatting for every row when the screen only
shows a count. 10k items = 20k syscalls + 20k throwaway strings, multiplied by S3. In the apps
scanner the same sin is `loadIcon()` / `loadLabel()` for every package up front.

**S5 - Expensive per-item work with no cache.**
Perceptual hashing, ML labeling, full-file MD5, per-package icon decode, directory size walks.
Recomputed from scratch on every scan even when nothing changed. This is almost always the real
bottleneck.

**S6 - Over-eager invalidation.**
One global "media changed" counter bumped on every `ContentObserver` callback. Deleting one
photo invalidates the video caches too, and a burst of changes causes a burst of rescans.
Non-media equivalent: no invalidation signal at all, so the cache is either stale forever or
rebuilt on every screen entry.

---

## 2. The fix, in six layers

Do them in this order. Each layer is shippable on its own, and each later layer is cheaper to
build once the earlier ones are in.

### Layer 0 - Make the states honest (fixes S1)

Complete the presentation state so every real situation has a distinct case:

```
Loading / Ready / Empty / Locked (permission) / Retry (error)
```

Map the **whole** data-layer sealed state with an exhaustive `when`, never with boolean flags.
Never treat `Idle` as `Loading`. Never return `emptyList()` for "permission missing".

Call the scan **unconditionally** from the screen and let the repository do the permission
check - it already knows how, and it sets `PermissionRequired` synchronously:

```kotlin
LaunchedEffect(hasPermission) {
    viewModel.load(context)
}
```

Keep the key on `hasPermission` so the scan restarts the moment permission is granted.

**Safety net:** if a scan is still running after ~15s, stop the spinner but keep the state
honest (a static "Scanning..." label). Put the timer inside the loading composable itself so
every caller gets it for free and the screen stays thin:

```kotlin
@Composable
internal fun LoadingBackground(type: ...) {
    var spinnerVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(SPINNER_TIMEOUT_MS)
        spinnerVisible = false
    }
    ...
}
```

### Layer 1 - Stale-while-revalidate (fixes S2 for cold start)

Persist a small summary per scan kind: `itemCount`, `totalSizeBytes`, `thumbnailPath`.
On cold start show it immediately as `Ready` while the real scan runs behind it.

- Store it in its own DataStore / flat file, **not** the app-wide preferences object.
- Validate the thumbnail path on read (`File(path).isFile`) so a deleted file does not give a
  blank tile. For apps the equivalent is a package name - validate it is still installed.
- Expose it as a **separate** `StateFlow` next to the existing state. Do not add a `Stale`
  case to the shared sealed state - that breaks every exhaustive `when` in the app.
- Only `Loading` / `Idle` fall back to the cache. `PermissionRequired` and `Error` must **not**
  show stale data, or you hide a real problem.
- Write the summary from one place (a `publishGroups`-style helper) so scan completion and
  delete both keep it correct.

### Layer 2 - One shared snapshot (fixes S3 and S4)

Add version-keyed, mutex-guarded snapshots to the repository:

```kotlin
private class Snapshot(val libraryKind: MediaLibraryKind) {
    val mutex = Mutex()
    var version: Long? = null
    var files: SoftReference<List<MediaFile>>? = null
}

private suspend fun Snapshot.cached(load: suspend () -> List<MediaFile>): List<MediaFile> {
    val requestedVersion = versionTracker.version(libraryKind)
    cachedFiles(requestedVersion)?.let { return it }
    return mutex.withLock {
        cachedFiles(requestedVersion)?.let { return@withLock it }
        val loaded = withContext(Dispatchers.IO) { load() }
        files = SoftReference(loaded)
        version = requestedVersion
        loaded
    }
}
```

- The `Mutex` means six scans launched together cause **one** walk; the rest wait.
- `SoftReference` means the cache is dropped under memory pressure instead of being retained
  forever. A rebuildable cache is exactly what soft references are for.
- The snapshot holds **raw rows** (path, name, size, date, mime / package name). Every feature
  is then a filter or sort over it.

Then clean the row mapping:

- `file.exists() && file.length() > 0L` becomes `file.length() > 0L` (`length()` returns 0 for
  a missing file - same result, half the syscalls).
- Delete display strings nobody reads; make the rest computed properties instead of
  constructor values, and `remember(file.path) { buildMeta(file) }` at the list call site so
  scrolling does not re-format.

**Bonus:** once the snapshot exists, derived scans become free. Screenshots and "all videos"
become a filter/sort over the snapshot - no SQL selection needed, and the existing predicate
stays the source of truth so results do not change. Same for documents vs large files vs a
single mime filter: one `MediaStore.Files` walk, many features.

### Layer 3 - Cheap first, expensive later (fixes S5 for hashing)

For duplicate detection, never full-hash everything:

1. Group by exact size (files of different sizes cannot be identical).
2. For each same-size bucket, compute a **partial hash**: first 64 KB + last 64 KB via
   `RandomAccessFile`. Most same-size files separate here and are never read in full.
3. Full MD5 only for files that also match on the partial hash.
4. If the file is smaller than the partial window (`size <= window * 2`), the partial hash
   **is** the full hash - skip step 3 entirely, otherwise small files get read twice.

Accuracy does not change: the partial hash is only a pre-filter, the full hash still confirms.
This works for documents and archives exactly as it does for media - duplicate PDFs are the
same problem as duplicate photos.

### Layer 4 - Cache the expensive per-item op (fixes S5 properly)

This is the biggest win. Pattern for perceptual hashes, ML labels, directory sizes, or anything
per-item and slow:

**Cache key:** `"$sizeInBytes|$dateModified|$path"`. Size + modified time mean an edited file
misses the cache automatically and a stale value is never used. For apps use
`"$packageName|$lastUpdateTime"`; for a directory use `"$path|$lastModified"`.

**Storage:** a flat tab-separated file in `filesDir`, `value<TAB>key` per line, written via
tmp + rename. 10k entries is roughly 1 MB. DataStore Preferences is the wrong tool for
thousands of keys.

**Cache negatives too.** If the expensive op returns "nothing found", store an empty value.
Otherwise every unlabeled file is reprocessed on every scan.

**Pruning:** on a completed scan, save only the entries for items present in the current
snapshot. Deleted files drop out by themselves.

**Cancel-safety** - this one matters:

```kotlin
var processedEverything = false
try {
    ...loop...
    processedEverything = true
    emit(finalResult())
} finally {
    withContext(NonCancellable) {
        val toStore = if (processedEverything) fresh else cached + fresh
        if (toStore != cached) store.save(toStore)
    }
}
```

Completed means prune to the fresh set; cancelled means union, so previously cached entries are
not lost by a scan that stopped after ten files.

**Progressive emission:** turn the scan into `Flow<List<T>>` and emit partial results, throttled
by **time** (~1.5s), not by item count. The repository collects it and publishes each emission,
so the tile count grows instead of showing shimmer:

```kotlin
runCatching {
    var latest = emptyList<Group>()
    scanGroups(kind).collect { groups ->
        latest = groups
        publish(kind, groups, persistSummary = false)
    }
    latest
}.onSuccess { groups ->
    publish(kind, groups, persistSummary = true)
}
```

Partial emissions must **not** persist the Layer 1 summary, or one scan causes dozens of writes.

**Bounded parallelism - read the trap in section 3 first.** Where it is safe, use
`Dispatchers.IO.limitedParallelism(3)` over chunks of ~64 items. Never unbounded.

### Layer 5 - Debounced, per-type invalidation (fixes S6)

```kotlin
override fun onChange(selfChange: Boolean, uri: Uri?) = scheduleBump(uri)

private fun scheduleBump(uri: Uri?) {
    val changed = uri?.let(::kindOf)
    val kinds = if (changed == null) allKinds else listOf(changed)
    kinds.forEach { kind ->
        handler.removeCallbacks(pendingBumps.getValue(kind))
        handler.postDelayed(pendingBumps.getValue(kind), DEBOUNCE_MS)
    }
}
```

- Debounce (~700ms) coalesces a burst of callbacks into one version bump.
- One counter per type, plus a combined `version` (sum) for consumers that span types.
- Unknown / null URI must bump everything - fail safe, never fail silent.

Then key each scan off the type it actually reads, so deleting a photo does not invalidate the
video scans. The **signal** differs per source family (section 5); the debounced-counter shape
does not.

---

## 3. Traps learned the hard way

**Do not parallelize full-size bitmap decoding.**
ML Kit's `InputImage.fromFilePath()` decodes the image at full resolution - a 12 MP photo is
~48 MB. Three in parallel is ~150 MB and an OOM on low-end devices. Perceptual hashing *is*
safe to parallelize because it decodes with `inSampleSize` down to 32x32. Speed for the ML path
must come from the cache, not from threads.

**Never eagerly load app icons for a whole package list.** `loadIcon()` inflates a drawable per
package; 200 apps up front is the apps-flavoured version of the bitmap trap. Keep the icon out
of the domain model and let Coil load it per visible row.

**Adding a case to a shared sealed UI state breaks every screen.**
The data-layer state was consumed by five screens with exhaustive `when`s. Extra presentation
states belong in the *presentation* model; extra data belongs in a *separate* flow.

**`Idle` is not `Loading`.** It means "nobody asked yet", which usually means a bug upstream.

**Do not persist on every partial emission.** Throttle by time, and persist only the final result.

**Do not show cached data for permission or error states.** Stale numbers over a real error look
like the feature works.

**A cancelled scan must not overwrite the cache with its partial set.** Merge instead of prune.

**Skip the write when nothing changed** (`if (toStore != cached)`), otherwise every rescan
rewrites a 1 MB file.

**Beware "budget" shortcuts.** Scanning only the N most recent items for a home tile makes the
tile's count disagree with the detail screen, which reads as a bug. Once the Layer 4 cache is in,
the budget buys very little - prefer progressive emission.

**Domain models stay Android-free.** `Drawable`, `Uri`, `Cursor` and `Bitmap` do not belong in
`domain/models`. If a snapshot needs an icon, carry the package name / path and resolve it in UI.

**A blocking scanner cannot be cancelled, even inside `flow { }.flowOn(IO)`.** Wrapping a plain
function in a flow does not make it cooperative - leaving the screen leaves the walk running.
Make the scanner `suspend` and call `ensureActive()` inside the loop.

**Never nest `walkTopDown` inside `walkTopDown`.** Walking to find the directories you want and
then walking again inside each one visits the same entries twice. Walk once, remember the
matching directory prefixes as you pass them (top-down order guarantees the parent comes first),
and test each file against those prefixes.

**Milliseconds vs seconds.** `File.lastModified()` is milliseconds, MediaStore's `DATE_MODIFIED`
is seconds. Mixing them in one model gives sorted-by-date lists with impossible dates in them.
Pick seconds at the data source, before the value reaches the model.

**The same file can arrive twice under two identities.** A scan that reads both MediaStore and the
filesystem gets `content://media/external/images/media/42` from one and `/sdcard/.../pic.jpg` from
the other - two different strings, so a `Set<String>` of paths does not dedupe them, and the user
sees every item twice (this happened in Trash the moment the MediaStore query started returning
rows). Project the row's `DATA` column, dedupe on the **file path**, and decide which identity
wins: the file path renders a thumbnail, the content URI is what MediaStore will let you delete.

---

## 4. Status in this repo

**Done** - Home photo/video tiles, AI Sort to Smart Albums, Compress Photo / Video,
Documents (File Cleaner, Duplicate Files), and
Installed apps (App Manager, Process Manager, Data Usage).

| Area | File |
|---|---|
| Card states (Loading/Locked/Retry/Empty/Ready) | `ui/screens/home/models/HomeFeatureCardState.kt`, `ui/screens/home/data/HomeDuplicateCardState.kt` |
| Spinner timeout | `ui/screens/home/components/HomeFeatureCardBackgrounds.kt`, `ui/common/MediaGridShimmer.kt` |
| Summary cache (Layer 1) | `data/local/PhotoGroupSummaryStore.kt`, `domain/models/PhotoGroupSummary.kt` |
| Shared snapshot (Layer 2) | `data/repoImpl/MediaFilesRepositoryImpl.kt` |
| Two-stage hash (Layer 3) | `util/FileExtensions.kt` (`partialContentHash`), `domain/usecase/GetMediaFilesUseCase.kt` |
| pHash cache + parallel + progressive (Layer 4) | `data/local/KeyValueTextStore.kt`, `data/local/SimilarImageScanner.kt` |
| ML label cache (Layer 4) | `data/local/KeyValueTextStore.kt`, `data/repoImpl/SortByAiRepositoryImpl.kt` |
| Debounced per-type versions (Layer 5) | `data/local/MediaLibraryVersionTracker.kt`, `domain/models/MediaLibraryKind.kt` |
| Compress Photo / Video (Layers 0-2) | `PhotoGroupScanKind.ALL_PHOTOS`, `PhotoCompressViewModel`, `VideoCompressViewModel` (shares `ALL_VIDEOS`) |
| Shared `MediaStore.Files` snapshot (Layer 2) | `data/local/DeviceFilesDataSource.kt`, `data/repoImpl/DeviceFilesRepositoryImpl.kt`, `domain/models/DeviceFileEntry.kt` |
| Documents as a filter over it | `data/repoImpl/AllDocumentRepositoryImpl.kt` |
| Files version counter (Layer 5) | `MediaLibraryKind.FILES`, `data/local/MediaLibraryVersionTracker.kt` |
| Two-stage hash for duplicate documents (Layer 3) | `domain/usecase/AllDocumentsUseCase.kt` |
| Locked state for File Cleaner (Layer 0) | `util/states/AllDocumentsExtractionState.kt`, `ui/vm/AllDocumentViewModel.kt`, `ui/screens/filecleaner/FileCleanerScreen.kt` |
| Package snapshot, one pass for all four app lists (Layer 2) | `data/local/InstalledAppsScanner.kt` (`scanInstalledApps`), `data/repoImpl/AppsRepositoryImpl.kt` |
| Package version counter (Layer 5) | `data/local/PackageChangeVersionTracker.kt` |
| Lazy app icons instead of eager `loadIcon` (Layer 4) | `ui/common/appicon/AppIcon.kt` used by `AppCleanerComponents.kt`, `DataUsageAppRow.kt`, `DataUsageAppScreen.kt` |
| Locked state for App Manager (Layer 0) | `ui/screens/states/AppsUiState.kt`, `ui/vm/AppsViewModel.kt`, `ui/screens/appcleaner/AppCleanerScreen.kt` |
| One snapshot helper for every repository | `data/local/SnapshotCache.kt` (version key + optional TTL + `SoftReference` + `Mutex`) |
| Trash: single cancellable walk + TTL cache (family C) | `data/local/TrashMediaScanner.kt`, `MediaFilesRepositoryImpl.trashedMediaSnapshot()` |
| Trashed rows actually returned on API 30+ | `TrashMediaScanner.queryTrashedFromMediaStore` (`QUERY_ARG_MATCH_TRASHED` = `MATCH_ONLY` in a query `Bundle`) |
| WhatsApp: one scan for all four types + TTL cache | `data/local/whatsAppMedia/WhatsAppMediaDataSourceImpl.kt` (`scanAll`), `data/repoImpl/WhatsAppMediaRepositoryImpl.kt` |
| Junk tree: cancellable walk + TTL cache + invalidate on clean | `data/local/JunkTreeScanner.kt` (suspend, `Buckets.ensureActive`), `data/repoImpl/JunkTreeRepositoryImpl.kt`, `JunkCleanerRepositoryImpl.cleanSelected()` |

**Not done yet** (ordered by value, see section 6)

- Layer 1 for documents - deliberately skipped: no tile shows a cached count for them today
  (the Tools entry is a static menu row). Add `DeviceFilesSummaryStore` the day a card shows a
  number, not before.
- `AppInfo.icon` is still a `Drawable` in `domain/models` - the apps path no longer fills it,
  but `JunkTreeScanner`, `AppUsageDataSource` and `BatteryUsageDataSource` still do. Those three
  screens should move to `AppIcon(packageName)` too, then the field can go.
- `RemoveDuplicateScreen` tiles - no cached summary (audio/document VMs bypass the repository).
- Layer 1 for Trash, WhatsApp and Junk - same reason as documents. The Home junk card is not a
  case for it either: it already shows an honest scanning ring, and a stale size behind that ring
  would just fight the animation.
- `AppCacheScanner` and `BrowserAppsScanner` - still passthrough repositories, no snapshot.
- Usage-stats family (App Usage / Screen Time, Battery Usage, Notification Stats, Calendar) -
  every screen re-queries; a 365-day `queryUsageStats` is not free. Family D, TTL-keyed.
- Trash on API 30+ is fixed and device-checked: trashed rows really come back
  (`QUERY_ARG_MATCH_TRASHED`), one collection URI per type (`VOLUME_EXTERNAL` only - adding
  `VOLUME_EXTERNAL_PRIMARY` returns the same files under a second URI), and MediaStore rows are
  deduped against the folder walk by their `DATA` path, which is what removed the doubled list
  the device showed on the first run. Deleting a trashed item still needs a real device check:
  `FileDeleter` handles `content://` paths, but on a device without all-files access those
  deletes will land in `failedPaths`.

---

## 5. Applying this beyond media - the four source families

The six layers apply to every feature that reads a list from the device. What changes per family
is (a) what the version signal is, (b) what the expensive per-item op is, (c) whether Layer 3
means anything.

### Family A - MediaStore-backed (images, video, audio, documents, large files, zip)

Everything applies unchanged. This is the family documents and large files belong to.

- **Version signal:** `ContentObserver` on the collection URI, already built
  (`MediaLibraryVersionTracker`). Add a `DOCUMENTS` / `FILES` kind keyed off
  `MediaStore.Files.getContentUri(...)`; an unknown URI keeps bumping everything, which is the
  safe default.
- **Snapshot:** one `MediaStore.Files` walk projecting `DATA, DISPLAY_NAME, SIZE,
  DATE_MODIFIED, MIME_TYPE`. Documents = filter by mime/extension. Large files = filter
  `size >= 20 MB`. Archives = another filter. Three features, one cursor.
- **Expensive op:** none by default, so Layer 4 only appears if you add duplicate documents
  (Layer 3 applies verbatim) or content-based classification.
- **Biggest immediate win:** Layer 2 plus the S4 cleanup, then Layer 1 for the tiles.

### Family B - PackageManager-backed (installed apps, app manager, hibernate, app cache)

- **Version signal:** a `BroadcastReceiver` for `ACTION_PACKAGE_ADDED` / `REMOVED` / `REPLACED`
  / `CHANGED` with data scheme `package`, feeding the **same** debounced counter shape as
  `MediaLibraryVersionTracker`. Bump on any package event; that is cheap and rare.
- **Snapshot:** one `installedPackages()` plus one `queryUsageStats()` per version, shared by
  user apps / system apps / all apps / running apps. Today those are four separate rebuilds.
- **Expensive op (Layer 4):** `loadIcon()` and `loadLabel()`. Do **not** write drawables to a
  disk cache - cache the *label* and the *apk size* in the snapshot (key
  `packageName|lastUpdateTime`) and let Coil resolve icons lazily per visible row.
- **Layer 3:** not applicable (no content hashing).
- **Layer 0 is mandatory here:** usage access missing must produce `Locked`, never `emptyList()`.
  This repo has no `QUERY_ALL_PACKAGES` permission (removed deliberately), so the package list
  comes from the launcher-intent query plus usage stats - keep it that way.

### Family C - Filesystem walk (junk tree, WhatsApp media, trash, leftover files, empty folders)

- **Version signal:** there is no cheap OS signal. Use a manual counter bumped after every
  delete/clean, plus a short TTL (re-walk if the snapshot is older than a few minutes). Do not
  attach a `FileObserver` to a deep tree.
- **Snapshot:** one traversal that collects every category in a single pass - the unified junk
  tree traversal already in this repo is exactly that. Never walk the same root twice for two
  categories.
- **Expensive op (Layer 4):** directory size, keyed `path|lastModified`. Cache negatives.
- **Layer 1 matters most here** because the walk is the slowest thing in the app; a persisted
  "junk found last time" number makes the tile instant.
- Cap depth, skip `Android/data` on API 30+, and keep the walk cancellable with `ensureActive()`.

### Family D - System stats (usage stats, battery, data usage, notifications, calendar)

- Mostly Layer 0 plus Layer 1 work: the query itself is one call, but a 365-day
  `queryUsageStats` is not free - compute it once per snapshot version and share it.
- **Version signal:** time-based only (TTL of a few minutes), plus permission state.
- Layers 3 and 4 do not apply.

**One-line answer to "can this be applied everywhere?"** Yes - Layers 0, 1, 2 and 5 apply to
every feature in the app. Layer 3 only applies where you compare file contents. Layer 4 only
applies where a per-item op is slow (hash, ML label, icon, directory size).

---

## 6. Order to roll it out (this repo)

Each step is independently shippable; do not batch them.

1. ~~**Documents**~~ - done: one shared `MediaStore.Files` snapshot, S4 cleanup,
   Locked state, two-stage hash for duplicate documents.
2. ~~**Installed apps**~~ - done: package snapshot + `PackageChangeVersionTracker` + `Locked`
   state + lazy icons. Data Usage now shares the same snapshot instead of its own scan.
3. ~~**`HeavySignalCollector`**~~ - done: the daily notification reads `getImagesSnapshot()`
   instead of walking the image cursor again.
4. ~~**`KeyValueTextStore`**~~ - done: `PerceptualHashStore` and `ImageLabelStore` folded into
   one store, same on-disk format so existing caches survive the update.
5. ~~**`TrashMediaScanner` + WhatsApp media**~~ - done: both scan once behind a `SnapshotCache`
   with a 5-minute TTL, and the trash walk is a single cancellable pass that prunes
   `Android/data` and `Android/obb`.
6. ~~**Junk tree**~~ - done: `JunkTreeScanner.scan()` is `suspend` and checks `ensureActive()` per
   directory entry, the result sits behind a `SnapshotCache` (5-minute TTL) so the Junk screen and
   the daily notification share one walk, and `cleanSelected()` invalidates it before rescanning.
7. ~~**App cache + browser data**~~ - done: both scans are `suspend`, check `ensureActive()` per
   app, and sit behind a `SnapshotCache` (5-minute TTL) that `cleanSelected()` invalidates, so
   the junk scan and the automation-access sync stop re-running `StorageStatsManager` over every
   installed app.
8. ~~**Screen Time detail**~~ - done: `loadAppSeries` walks `UsageEvents` once per day instead of
   once in `loadAppEntry` and again in `hourlySlots`.
9. **Still open (family D):** Battery Usage, Notification Stats and Calendar re-query on every
   screen entry. They need a per-day keyed cache, not the single-value `SnapshotCache`, so do
   them only if a screen actually feels slow - the query is one call, unlike a storage walk.

---

## 7. Checklist for reviewing a converted screen

- [ ] Screen calls `load()` unconditionally; repository owns the permission check.
- [ ] UI state has Loading / Ready / Empty / **Locked** / Retry, mapped by exhaustive `when`.
- [ ] `Idle` is never folded into `Loading`.
- [ ] Spinner has a ~15s timeout inside the loading composable.
- [ ] A persisted summary renders during `Loading` only - never over `Locked` or `Error`.
- [ ] Exactly one walk per source per version; verified by counting call sites.
- [ ] No `exists()` before `length()`; no display strings built inside the loop.
- [ ] Expensive per-item op is cached, keyed by size+mtime (or package+updateTime), negatives
      cached, pruned only on completion, saved in a `NonCancellable` `finally`.
- [ ] Partial results emitted on a ~1.5s time throttle; only the final result persists.
- [ ] Invalidation is debounced (~700ms) and scoped to the type that changed.
- [ ] No comments added (project rule), no new architecture, DI registered in existing modules.
- [ ] Domain layer still Android-free; UI checked in Arabic / RTL if it changed.

---

## 8. Ready-to-paste prompts

### 8.1 Apply to one feature (any project)

> Apply the scan performance pattern to `<screen / feature>`.
>
> Work in this order and keep each step shippable:
> 1. **States** - map the full sealed data state with an exhaustive `when`; give the UI
>    Loading / Ready / Empty / Locked / Retry; never treat `Idle` as `Loading`; never return an
>    empty list for "permission missing"; call the scan unconditionally and let the repository do
>    the permission check. Add a ~15s spinner timeout inside the loading composable.
> 2. **Stale-while-revalidate** - persist `count` / `size` / `thumbnail` per scan kind in its own
>    store, expose it as a separate `StateFlow`, and show it during `Loading` only.
> 3. **Shared snapshot** - one version-keyed, `Mutex`-guarded, `SoftReference`-held list per
>    source in the repository; route every feature through it as a filter/sort; drop per-row
>    `exists()` checks and eager string formatting.
> 4. **Cheap first** (only if you compare file contents) - size grouping, then partial hash
>    (first + last 64 KB), then full hash only for partial matches; skip the full hash when the
>    file is smaller than the partial window.
> 5. **Cache the expensive per-item op** (only if one is slow) - key `size|dateModified|path`
>    (or `packageName|lastUpdateTime`), flat tab-separated file in `filesDir` written tmp+rename,
>    cache negative results too, prune only on a completed scan, save in a `NonCancellable`
>    `finally` (merge on cancel), skip the write when unchanged, and emit partial results as a
>    `Flow` throttled to ~1.5s.
> 6. **Invalidation** - debounce the change signal (~700ms) and keep one counter per type,
>    bumping all types when the changed key is unknown. MediaStore means `ContentObserver`;
>    packages mean a `PACKAGE_ADDED` / `REMOVED` / `REPLACED` receiver; folder walks mean a
>    manual bump after a clean plus a short TTL.
>
> Constraints: do not parallelize full-size bitmap decoding (ML Kit `InputImage.fromFilePath` is
> ~48 MB per 12 MP photo - 3 in parallel will OOM); never eagerly `loadIcon()` a whole package
> list; do not add cases to a sealed state that other screens `when` over exhaustively; do not
> show cached data for permission or error states; keep the domain layer Android-free; follow the
> project's existing architecture, DI and comment rules; change nothing outside the named feature.

### 8.2 Bootstrap another project

> Read this playbook end to end. Then, without changing any code yet, audit `<project>` and
> report: which features belong to source families A-D, which of the six symptoms each one has
> (with file and line), and a rollout order with the highest win-to-risk feature first. After I
> approve the order, apply section 8.1 to the first feature only.
