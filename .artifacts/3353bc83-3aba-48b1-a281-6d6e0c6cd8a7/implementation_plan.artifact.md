# Implementation Plan - Remove `showLog` calls

The goal is to stop calling the `showLog` method in all files except `TrashImageScanner.kt`. This will involve removing the function calls and the corresponding imports if they are no longer used.

## Proposed Changes

### [Component: App Module]

I will remove `showLog` calls and their imports in the following files:

#### [MODIFY] [AllDocumentsSource.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/AllDocumentsSource.kt)
#### [MODIFY] [AppInternalStorageScanner.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/AppInternalStorageScanner.kt)
#### [MODIFY] [AudioDataSource.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/AudioDataSource.kt)
#### [MODIFY] [CacheFilesScanner.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/CacheFilesScanner.kt)
#### [MODIFY] [CleanJunkFilesDeleter.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/CleanJunkFilesDeleter.kt)
#### [MODIFY] [EmptyFoldersScanner.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/EmptyFoldersScanner.kt)
#### [MODIFY] [ImageDataSource.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/ImageDataSource.kt)
#### [MODIFY] [JunkFileScanSupport.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/JunkFileScanSupport.kt)
#### [MODIFY] [JunkResidualFilesScanner.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/JunkResidualFilesScanner.kt)
#### [MODIFY] [LargeFilesDataSource.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/LargeFilesDataSource.kt)
#### [MODIFY] [TempFilesScanner.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/TempFilesScanner.kt)
#### [MODIFY] [VideoDataSource.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/VideoDataSource.kt)
#### [MODIFY] [WhatsAppMediaDataSourceImpl.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/local/whatsAppMedia/WhatsAppMediaDataSourceImpl.kt)
#### [MODIFY] [JunkCleanerRepositoryImpl.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/data/repoImpl/JunkCleanerRepositoryImpl.kt)
#### [MODIFY] [AppsViewModel.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/vm/AppsViewModel.kt)
#### [MODIFY] [FileExtensions.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/util/FileExtensions.kt)

> [!NOTE]
> `TrashImageScanner.kt` will NOT be modified as per instructions.
> `CommonExtensions.kt` (where `showLog` is defined) will also NOT be modified.

## Verification Plan

### Automated Tests
- I will perform a `grep` search for `showLog(` to ensure no calls remain except in `TrashImageScanner.kt` and its definition.
- I will attempt a build to ensure no compilation errors were introduced (e.g., by removing an import that was actually still needed, though unlikely for `showLog`).

### Manual Verification
- None required beyond verification of code changes.
