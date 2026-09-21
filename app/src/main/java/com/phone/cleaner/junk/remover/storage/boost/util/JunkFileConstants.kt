package com.phone.cleaner.junk.remover.storage.boost.util

val tempFolderNames = setOf(
    "temp",
    "tmp",
    ".temp",
    ".tmp",
    "temporary",
    ".shared",
    ".trash",
    ".recycle",
    ".recyclebin",
)

val tempFileExtensions = setOf(
    "tmp",
    "temp",
    "crdownload",
    "partial",
)

val cacheFolderNames = setOf(
    "cache",
    "caches",
    ".cache",
    ".caches",
    "cachedata",
    "cache_data",
    "imagecache",
    "image_cache",
    "videocache",
    "video_cache",
    "webcache",
    "web_cache",
    "diskcache",
    "disk_cache",
    "localcache",
    ".localcache",
    "glidecache",
    ".glide",
)

val appLeftoverFolderNames = setOf(
    ".offline",
    ".preload",
    ".ads",
    ".adcache",
    "mxplayerad",
    ".system_config",
    ".datastorage",
    ".utsystemconfig",
    ".push_deviceid",
    ".tcookieid",
)

val thumbnailFolderNames = setOf(
    ".thumbnails",
)

val residualFolderNames = setOf(
    "lost.dir",
    "logs",
    "log",
)

val residualFileExtensions = setOf(
    "log",
    "bak",
    "old",
    "dmp",
)

val residualAppFolderPackages: Map<String, Set<String>> = mapOf(
    "shareit" to setOf(
        "com.lenovo.anyshare.gps",
        "com.lenovo.anyshare",
        "shareit.lite",
        "com.lenovo.anyshare.gps.shareitlite",
    ),
    ".shareit" to setOf(
        "com.lenovo.anyshare.gps",
        "com.lenovo.anyshare",
        "shareit.lite",
        "com.lenovo.anyshare.gps.shareitlite",
    ),
    "xender" to setOf(
        "cn.xender",
        "com.xender.app",
    ),
    "zapya" to setOf(
        "com.dewmobile.kuaiya.play",
        "com.dewmobile.kuaiya",
    ),
    "ucdownloads" to setOf(
        "com.UCMobile.intl",
        "com.uc.browser.en",
        "com.UCMobile",
    ),
    "ucbrowser" to setOf(
        "com.UCMobile.intl",
        "com.uc.browser.en",
        "com.UCMobile",
    ),
    "telegram" to setOf(
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thunderdog.challegram",
    ),
    "telegram x" to setOf(
        "org.thunderdog.challegram",
    ),
    "whatsapp" to setOf(
        "com.whatsapp",
    ),
    "whatsapp business" to setOf(
        "com.whatsapp.w4b",
    ),
    "downloaders" to setOf(
        "com.snaptube.premium",
    ),
    "snaptube" to setOf(
        "com.snaptube.premium",
    ),
    "vidmate" to setOf(
        "com.nemo.vidmate",
    ),
    "mxshare" to setOf(
        "com.mxtech.videoplayer.ad",
        "com.mxtech.videoplayer.pro",
    ),
)
