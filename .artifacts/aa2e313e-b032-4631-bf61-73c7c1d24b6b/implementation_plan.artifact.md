# Implementation Plan - Fix Synchronous Language Application at Startup

The goal is to ensure the selected language is applied **before** the Splash Screen starts rendering its text. Currently, the application happens in a `LaunchedEffect`, which runs asynchronously *after* the initial composition of the splash screen, leading to a flash of the default English text.

## User Review Required

> [!IMPORTANT]
> The fix involves applying the language configuration directly during the composition phase when the data is first loaded. This ensures that the very first frame of the Splash Screen uses the correct localized resources.

## Proposed Changes

### UI & ViewModel Logic

#### [MODIFY] [LanguageViewModel.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/vm/LanguageViewModel.kt)
- Change the initial value of `currentLanguageCode` to an empty string (`""`). This prevents the app from prematurely applying the default English locale before the saved preference is loaded from `DataStore`.

#### [MODIFY] [MainScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/MainScreen.kt)
- Move the `applyLanguage` call to happen **synchronously** inside the `if (isLanguageLoaded)` block, but wrapped in a `remember(currentLanguageCode)` block to ensure it only runs once per language change.
- This ensures that by the time `AppNavGraph` starts composing, the system resources have already been updated to the correct locale.
- Remove the `LaunchedEffect` for language application as it will now be handled synchronously during the state transition.

## Verification Plan

### Manual Verification
1. Set the app language to something other than English (e.g., Spanish).
2. Kill the app.
3. Open the app and observe the Splash Screen.
4. **Expected Result**: The text "Smart Phone Cleaner & Booster" and its description should appear in the selected language (e.g., Spanish) from the very first moment it appears, with no "English flash."
5. Verify that changing the language while the app is running still works correctly and updates all screens.
