# Media Scan Performance Playbook

Handover context for making media scan screens (photos / videos / audio / files) load fast
in an Android + Compose + MVVM + Koin cleaner-style app.

**How to use this file**

- New session in this repo: `@MEDIA_SCAN_PLAYBOOK.md` plus "apply this to <screen>".
- Another project: paste the whole file, then say "apply this to <screen>". The Ready-to-paste
  prompt at the bottom is the short version.

Everything below was implemented and build-verified (`assembleDebug`) in this repo.
None of it has been profiled on a physical device yet.

---

## 1. The six symptoms

Look for these before writing any code. Each one has a distinct fix.

**S1 — Loader spins forever when permission is missing.**
The screen only starts the scan when permission is granted, so the state never leaves `Idle`,
and the mapper treats `Idle` as `Loading`. Detection: `if (hasPermission) viewModel.load()` in a
`LaunchedEffect`, plus `isLoading = state is Loading || state is Idle`.

**S2 — Shimmer until the scan is 100% done.**
State goes `Loading` then `Content`, with nothing in between. On a 10k-photo device that is
minutes of shimmer. Detection: the scan function returns `List<T>` instead of emitting.

**S3 — The same cursor is walked N times.**
Every feature that needs "all images" calls `repository.getImages().toList()` separately. With
6 tiles on one screen this was 3 image walks + 2 video walks on every screen entry.
Detection: grep for `.toList()` on a media flow, count the call sites.

**S4 — Per-row waste inside the cursor loop.**
Things like `file.exists() && file.length() > 0` (two stat syscalls where one does), and eager
`toReadableSize()` / `toReadableDate()` string formatting for every row when the screen only
shows a count. 10k photos = 20k syscalls + 20k throwaway strings, multiplied by S3.

**S5 — Expensive per-file work with no cache.**
Perceptual hashing, ML labeling, full-file MD5. Recomputed from scratch on every scan even when
nothing changed. This is almost always the real bottleneck.

**S6 — Over-eager invalidation.**
One global "media changed" counter bumped on every `ContentObserver` callback. Deleting one
photo invalidates the video caches too, and a burst of changes causes a burst of rescans.

---

## 2. The fix, in six layers

Do them in this order. Each layer is shippable on its own, and each later layer is cheaper to
build once the earlier ones are in.

### Layer 0 — Make the states honest (fixes S1)

Complete the presentation state so every real situation has a distinct case:

```
Loading / Ready / Empty / Locked (permission) / Retry (error)
```

Map the **whole** data-layer sealed state with an exhaustive `when`, never with boolean flags.
Never treat `Idle` as `Loading`.

Call the scan **unconditionally** from the screen and let the repository do the permission
check — it already knows how, and it sets `PermissionRequired` synchronously:

```kotlin
LaunchedEffect(hasPermission) {
    viewModel.load(context)   // no `if (hasPermission)` guard
}
```

Keep the key on `hasPermission` so the scan restarts the moment permission is granted.

**Safety net:** if a scan is still running after ~15s, stop the spinner but keep the state
honest (a static "Scanning…" label). Put the timer inside the loading composable itself so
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

### Layer 1 — Stale-while-revalidate (fixes S2 for cold start)

Persist a small summary per scan kind: `itemCount`, `totalSizeBytes`, `thumbnailPath`.
On cold start show it immediately as `Ready` while the real scan runs behind it.

- Store it in its own DataStore / flat file, **not** the app-wide preferences object.
- Validate the thumbnail path on read (`File(path).isFile`) so a deleted file does not give a
  blank tile.
- Expose it as a **separate** `StateFlow` next to the existing state. Do not add a `Stale`
  case to the shared sealed state — that breaks every exhaustive `when` in the app.
- Only `Loading` / `Idle` fall back to the cache. `PermissionRequired` and `Error` must **not**
  show stale data, or you hide a real problem.
- Write the summary from one place (a `publishGroups`-style helper) so scan completion and
  delete both keep it correct.

### Layer 2 — One shared snapshot (fixes S3 and S4)

Add version-keyed, mutex-guarded snapshots to the media repository:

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

- The `Mutex` means six scans launched together cause **one** cursor walk; the rest wait.
- `SoftReference` means the cache is dropped under memory pressure instead of being retained
  forever. A rebuildable cache is exactly what soft references are for.

Then clean the row mapping:

- `file.exists() && file.length() > 0L` → `file.length() > 0L` (`length()` returns 0 for a
  missing file — same result, half the syscalls).
- Delete display strings nobody reads; make the rest computed properties instead of
  constructor values, and `remember(file.path) { buildMeta(file) }` at the list call site so
  scrolling does not re-format.

**Bonus:** once the snapshot exists, derived scans become free. Screenshots and "all videos"
become a filter/sort over the snapshot — no SQL selection needed, and the existing predicate
stays the source of truth so results do not change.

### Layer 3 — Cheap first, expensive later (fixes S5 for hashing)

For duplicate detection, never full-hash everything:

1. Group by exact size (files of different sizes cannot be identical).
2. For each same-size bucket, compute a **partial hash**: first 64 KB + last 64 KB via
   `RandomAccessFile`. Most same-size files separate here and are never read in full.
3. Full MD5 only for files that also match on the partial hash.
4. If the file is smaller than the partial window (`size <= window * 2`), the partial hash
   **is** the full hash — skip step 3 entirely, otherwise small files get read twice.

Accuracy does not change: the partial hash is only a pre-filter, the full hash still confirms.

### Layer 4 — Cache the expensive per-file op (fixes S5 properly)

This is the biggest win. Pattern for perceptual hashes, ML labels, or anything per-file and slow:

**Cache key:** `"$sizeInBytes|$dateModified|$path"`. Size + modified time mean an edited file
misses the cache automatically and a stale value is never used.

**Storage:** a flat tab-separated file in `filesDir`, `value<TAB>key` per line, written via
tmp + rename. 10k entries is roughly 1 MB. DataStore Preferences is the wrong tool for
thousands of keys.

**Cache negatives too.** If the expensive op returns "nothing found", store an empty value.
Otherwise every unlabeled file is reprocessed on every scan.

**Pruning:** on a completed scan, save only the entries for files present in the current
snapshot. Deleted files drop out by themselves.

**Cancel-safety** — this one matters:

```kotlin
var processedEverything = false
try {
    ...loop...
    processedEverything = true
    emit(finalResult())
} finally {
    withContext(NonCancellable) {
        // completed -> pruned set; cancelled -> union, so previously cached
        // entries are not lost by a scan that stopped after 10 files
        val toStore = if (processedEverything) fresh else cached + fresh
        if (toStore != cached) store.save(toStore)
    }
}
```

**Progressive emission:** turn the scan into `Flow<List<T>>` and emit partial results, throttled
by **time** (~1.5s), not by item count. The repository collects it and publishes each emission,
so the tile count grows instead of showing shimmer:

```kotlin
runCatching {
    var latest = emptyList<Group>()
    scanGroups(kind).collect { groups ->
        latest = groups
        publish(kind, groups, persistSummary = false)   // partial: no disk write
    }
    latest
}.onSuccess { groups ->
    publish(kind, groups, persistSummary = true)        // final: persist
}
```

Partial emissions must **not** persist the Layer 1 summary, or one scan causes dozens of writes.

**Bounded parallelism — read the trap in section 3 first.** Where it is safe, use
`Dispatchers.IO.limitedParallelism(3)` over chunks of ~64 files. Never unbounded.

### Layer 5 — Debounced, per-type invalidation (fixes S6)

```kotlin
override fun onChange(selfChange: Boolean, uri: Uri?) = scheduleBump(uri)

private fun scheduleBump(uri: Uri?) {
    val changed = uri?.let(::kindOf)                 // "/images/", "/video/", "/audio/"
    val kinds = if (changed == null) allKinds else listOf(changed)   // unknown -> bump all
    kinds.forEach { kind ->
        handler.removeCallbacks(pendingBumps.getValue(kind))
        handler.postDelayed(pendingBumps.getValue(kind), DEBOUNCE_MS)  // ~700ms
    }
}
```

- Debounce coalesces a burst of `ContentObserver` callbacks into one version bump.
- One counter per media type, plus a combined `version` (sum) for consumers that span types.
- Unknown / null URI must bump everything — fail safe, never fail silent.

Then key each scan off the type it actually reads, so deleting a photo does not invalidate the
video scans.

---

## 3. Traps learned the hard way

**Do not parallelize full-size bitmap decoding.**
ML Kit's `InputImage.fromFilePath()` decodes the image at full resolution — a 12 MP photo is
~48 MB. Three in parallel is ~150 MB and an OOM on low-end devices. Perceptual hashing *is*
safe to parallelize because it decodes with `inSampleSize` down to 32×32. Speed for the ML path
must come from the cache, not from threads.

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

**Beware "budget" shortcuts.** Scanning only the N most recent photos for a home tile makes the
tile's count disagree with the detail screen, which reads as a bug. Once the Layer 4 cache is in,
the budget buys very little — prefer progressive emission.

---

## 4. Status in this repo

**Done** — Home photo/video tiles, AI Sort → Smart Albums, and Compress Photo / Video.

| Area | File |
|---|---|
| Card states (Loading/Locked/Retry/Empty/Ready) | `ui/screens/home/models/HomeFeatureCardState.kt`, `ui/screens/home/data/HomeDuplicateCardState.kt` |
| Spinner timeout | `ui/screens/home/components/HomeFeatureCardBackgrounds.kt`, `ui/common/MediaGridShimmer.kt` |
| Summary cache (Layer 1) | `data/local/PhotoGroupSummaryStore.kt`, `domain/models/PhotoGroupSummary.kt` |
| Shared snapshot (Layer 2) | `data/repoImpl/MediaFilesRepositoryImpl.kt` |
| Two-stage hash (Layer 3) | `util/FileExtensions.kt` (`partialContentHash`), `domain/usecase/GetMediaFilesUseCase.kt` |
| pHash cache + parallel + progressive (Layer 4) | `data/local/PerceptualHashStore.kt`, `data/local/SimilarImageScanner.kt` |
| ML label cache (Layer 4) | `data/local/ImageLabelStore.kt`, `data/repoImpl/SortByAiRepositoryImpl.kt` |
| Debounced per-type versions (Layer 5) | `data/local/MediaLibraryVersionTracker.kt`, `domain/models/MediaLibraryKind.kt` |
| Compress Photo / Video (Layers 0–2) | `PhotoGroupScanKind.ALL_PHOTOS`, `PhotoCompressViewModel`, `VideoCompressViewModel` (shares `ALL_VIDEOS`) |

**Not done yet**

- `AiCleanerViewModel` — walks images **and** videos separately; best next step.
- `HeavySignalCollector` (daily notification) — `getImages().toList()` in the background.
- `RemoveDuplicateScreen` tiles — no cached summary (audio/document VMs bypass the repository).
- `TrashMediaScanner` — still does `walkTopDown` over external storage; heaviest remaining path.
- WhatsApp media — folder walk, not MediaStore; needs its own variant of this pattern.
- `PerceptualHashStore` and `ImageLabelStore` are ~50 duplicated lines; a shared key-value
  text store would fold them together.

---

## 5. Ready-to-paste prompt

> Apply the media scan performance pattern to `<screen / feature>`.
>
> Work in this order and keep each step shippable:
> 1. **States** — map the full sealed data state with an exhaustive `when`; give the UI
>    Loading / Ready / Empty / Locked / Retry; never treat `Idle` as `Loading`; call the scan
>    unconditionally and let the repository do the permission check. Add a ~15s spinner timeout
>    inside the loading composable.
> 2. **Stale-while-revalidate** — persist `count` / `size` / `thumbnail` per scan kind in its own
>    store, expose it as a separate `StateFlow`, and show it during `Loading` only.
> 3. **Shared snapshot** — one version-keyed, `Mutex`-guarded, `SoftReference`-held list per media
>    type in the repository; route every scan through it; drop per-row `exists()` checks and eager
>    string formatting.
> 4. **Cheap first** — size grouping, then partial hash (first + last 64 KB), then full hash only
>    for partial matches; skip the full hash when the file is smaller than the partial window.
> 5. **Cache the expensive per-file op** — key `size|dateModified|path`, flat tab-separated file in
>    `filesDir` written tmp+rename, cache negative results too, prune only on a completed scan,
>    save in a `NonCancellable` `finally` (merge on cancel), skip the write when unchanged, and
>    emit partial results as a `Flow` throttled to ~1.5s.
> 6. **Invalidation** — debounce `ContentObserver` bumps (~700ms) and keep one counter per media
>    type, bumping all types when the changed URI is unknown.
>
> Constraints: do not parallelize full-size bitmap decoding (ML Kit `InputImage.fromFilePath` is
> ~48 MB per 12 MP photo — 3 in parallel will OOM); do not add cases to a sealed state that other
> screens `when` over exhaustively; do not show cached data for permission or error states; follow
> the project's existing architecture, DI and comment rules; change nothing outside the named feature.
