# Refactor Screenshot and Media Screens for UI Consistency

The user requested that `ScreenshotPhotosScreen` should be displayed as a list of items with checkboxes (similar to AI Cleaner) rather than grouped items with branch icons. This refactor will update several screens to use a consistent Grid UI for flat lists (Screenshots, All Videos, Trash Photos) while maintaining the grouped UI for duplicates and similar items.

## Proposed Changes

### 1. UI Components Consistency

#### [MODIFY] [PhotoGroupScreenContent.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/duplicate/PhotoGroupScreenContent.kt)
- Add `useGrid` and `isVideo` parameters.
- If `useGrid` is true, display items using `MediaGrid` from `ui/common`.
- Update `AppBar` menu items to include a Checkbox alongside "Select All" text to match the AI Cleaner UI.

#### [MODIFY] [PhotoGroupScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/duplicate/PhotoGroupScreen.kt)
- Add `useGrid` and `isVideo` parameters to the internal `PhotoGroupScreen` composable.
- Enable `useGrid = true` for `ScreenshotPhotosScreen` and `TrashPhotosScreen`.

#### [MODIFY] [AllVideosScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/video/AllVideosScreen.kt)
- Refactor to use `PhotoGroupScreen` with `useGrid = true` and `isVideo = true`. This removes redundant code and ensures consistency.

#### [MODIFY] [DuplicateAudioScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/duplicate/DuplicateAudioScreen.kt)
- Update `AppBar` menu items to include the Checkbox for "Select All".

#### [MODIFY] [DuplicateFileScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/duplicate/DuplicateFileScreen.kt)
- Update `AppBar` menu items to include the Checkbox for "Select All".

## Verification Plan

### Manual Verification
- Deploy the app to the device.
- Open **Screenshot Photos** and verify it displays as a grid with checkboxes, matching the AI Cleaner style.
- Open **Trash Photos** and verify it also uses the grid UI.
- Open **All Videos** and verify it uses the grid UI.
- Open **Duplicate Photos** and verify it still uses the grouped UI with branch icons, but has the new "Select All" checkbox in the AppBar.
- Verify "Select All" and "Clear Selection" work correctly on all modified screens.
