# Junk / Temporary / Cache / Residual — Scan Rules

What each of these four categories actually scans: which folders, which file extensions, and what
to skip.

---

## Common rules

**Scan root:** `Environment.getExternalStorageDirectory()` (`/sdcard`)

**Access:** `MANAGE_EXTERNAL_STORAGE` (API 30+) or `READ+WRITE_EXTERNAL_STORAGE` (≤ API 29).
If it is not granted, skip the scan entirely — without it you can list folder names but see no
files inside them.

**Never scan**

- everything under `Android/` — **except** `Android/media/<package>`
- your own app's package folder and any folder your app creates
- folders that throw `SecurityException` on listing

**Depth limits**

| Rule | Depth |
|---|---|
| Max walk depth | 20 |
| Folder-name match | 9 |
| Files below a matched folder | +10 |
| Temp file match | 6 |
| Residual file match | 7 |

De-duplicate by absolute path, so a file matching two rules is counted once.
Size = `File.length()` per file; a folder's size = sum of files inside it.

---

## 1. Temporary Files

**Folder names** — take **all files inside**, any extension:

```
temp        tmp        .temp       .tmp        temporary
.shared     .trash     .recycle    .recyclebin
```

**File rules** — match anywhere in the allowed region:

- extension `tmp`, `temp`, `crdownload`, `partial`
- or name ending in `.tmp`, `.temp`, `.crdownload`, `.partial`
- or any file whose **parent folder** is one of the temp folder names above

**Region:** outside `Android/`, **plus** inside `Android/media/<package>/...`

---

## 2. Cache Files

**Folder names** — take **all files inside**, any extension:

```
cache        caches        .cache        .caches
cachedata    cache_data
imagecache   image_cache
videocache   video_cache
webcache     web_cache
diskcache    disk_cache
localcache   .localcache
glidecache   .glide
```

**No file-level rule** — the folder name is the only signal.

**Region:** outside `Android/` only. Do not match cache folders inside `Android/media`.

> This is on-disk cache in public storage. It is not the same as app internal cache, which only
> `StorageStatsManager` can report.

---

## 3. Residual Files

Three separate producers feed this category.

### 3.1 Residual files

- extension `log`, `bak`, `old`, `dmp`
- or file name contains `crash` **and** ends with `.txt`

Region: outside `Android/`, max depth 7, and **not** inside a known app folder (see 3.4).

### 3.2 Residual folders

Folder name `lost.dir`, `logs`, `log` → take all files inside.

### 3.3 Leftover folders of uninstalled apps

A folder counts as leftover **only when none of its owner packages is installed**.

**A. Root-level folders** (`/sdcard/<name>`):

| Folder name | Owner packages |
|---|---|
| `shareit`, `.shareit` | `com.lenovo.anyshare.gps`, `com.lenovo.anyshare`, `shareit.lite`, `com.lenovo.anyshare.gps.shareitlite` |
| `xender` | `cn.xender`, `com.xender.app` |
| `zapya` | `com.dewmobile.kuaiya.play`, `com.dewmobile.kuaiya` |
| `ucdownloads`, `ucbrowser` | `com.UCMobile.intl`, `com.uc.browser.en`, `com.UCMobile` |
| `telegram` | `org.telegram.messenger`, `org.telegram.messenger.web`, `org.thunderdog.challegram` |
| `telegram x` | `org.thunderdog.challegram` |
| `whatsapp` | `com.whatsapp` |
| `whatsapp business` | `com.whatsapp.w4b` |
| `downloaders`, `snaptube` | `com.snaptube.premium` |
| `vidmate` | `com.nemo.vidmate` |
| `mxshare` | `com.mxtech.videoplayer.ad`, `com.mxtech.videoplayer.pro` |

**B. `Android/media/<name>`** — no hardcoded list needed. If `<name>` matches a package-name
pattern, that package is not installed, and it is not your own app → the whole folder is leftover:

```
^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$
```

Installed list = `getInstalledApplications()` plus a direct `getPackageInfo()` probe for every
package you hardcode. On API 30+ also add a `<queries><package>` entry for each hardcoded package,
otherwise an installed app reads as "not installed" and its live folder gets marked leftover.


Inside a root folder that belongs to a known app (`WhatsApp/`, `Telegram/`, `Xender/` …), do **not**
pick out individual `.log` / `.bak` / `.old` / `.dmp` files.

All-or-nothing: app uninstalled → whole folder is leftover; app installed → touch nothing inside it.

---

## 4. Junk Files (ad / SDK leftovers)

**Folder names** — take all files inside:

```
.offline         .preload        .ads              .adcache         mxplayerad
.system_config   .datastorage    .utsystemconfig   .push_deviceid   .tcookieid
```

**Region:** outside `Android/` only.

These are ad payloads, preloaded creatives, offline blobs and tracking-id stores written by SDKs
into public storage.
