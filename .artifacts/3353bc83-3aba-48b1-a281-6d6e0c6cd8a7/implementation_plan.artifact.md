# Implementation Plan - Fix Language Screen showing on every session

The user is experiencing an issue where the `LanguageScreen` opens on every app session, instead of only the first one. The goal is to ensure `isFirstSession` is correctly updated to `false` after the first-run flow is completed.

## Analysis

1.  **Current Flow**: `SplashScreen` checks `isFirstSession` from `SplashViewModel`. If `true`, it goes to `LanguageScreen`.
2.  **The Issue**: `LanguageScreen` (when `isFirstSession` is `true`) navigates directly to `Dashboard` (`goToHome`) but **never calls `writeSplashStatus()`** to mark the first session as complete.
3.  **Onboarding**: The project has an `OnboardScreen` that *does* call `writeSplashStatus()`, but `LanguageScreen` is currently skipping it.

## Proposed Changes

### [Component: UI Screens]

#### [MODIFY] [LanguageScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/LanguageScreen.kt)

I will update `LocalizeScreen` (the component in `LanguageScreen.kt`) to navigate to the `OnboardScreen` instead of `Home` when `isFirstSession` is true. This will allow the onboarding process to complete and correctly save the "not first session" status.

```kotlin
// In applyAndNavigate function:
if (isFirstSession) {
    goToOnboard(navController) // Changed from goToHome(navController)
} else {
    navController.popBackStack()
}
```

> [!NOTE]
> Since `SplashScreen.kt` and `LanguageScreen.kt` are in the same package (`com.example.alldoccompose.ui.screens`), `goToOnboard` is accessible.

## Verification Plan

### Manual Verification
1.  Clear app data or uninstall/reinstall.
2.  Launch the app -> Splash -> Language Screen.
3.  Select language -> Should go to Onboarding Screen.
4.  Complete or skip Onboarding -> Should go to Home (Dashboard).
5.  Close the app and relaunch.
6.  Verify that it goes Splash -> Home (skipping Language and Onboarding).
