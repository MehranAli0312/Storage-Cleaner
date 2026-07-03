package com.example.alldoccompose.util

val junkFileExtensions = setOf(
    "log",
    "tmp",
    "temp",
    "bak",
    "old",
    "cache",
    "dmp",
    "thm",
    "thumbdata",
)

val junkFolderNames = setOf(
    "cache",
    "temp",
    "tmp",
    "logs",
    "log",
    ".thumbnails",
)

val tempFolderNames = setOf(
    "temp",
    "tmp",
)

val tempFileExtensions = setOf(
    "tmp",
    "temp",
)

val cacheFolderNames = setOf(
    "cache",
    ".thumbnails",
)

val cacheFileExtensions = setOf(
    "cache",
    "thm",
    "thumbdata",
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

// Legacy — used by residual folder discovery
val collectAllFolderNames = residualFolderNames
