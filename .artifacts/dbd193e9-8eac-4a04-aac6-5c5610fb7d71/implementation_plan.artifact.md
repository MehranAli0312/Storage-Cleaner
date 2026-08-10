# Color Theme Update: Green to Blue

The goal is to update the application's theme colors from the current green palette to a new blue palette.

## Proposed Changes

### [Theme Configuration]

#### [MODIFY] [Color.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/theme/Color.kt)
- Update `AppMainColor` and `AppSecondaryColor` to the new blue values.
- Update related "SoftAccent" and container colors to blue-tinted equivalents to ensure theme consistency across light and dark modes.

| Color Variable | Current (Green) | New (Blue) |
| :--- | :--- | :--- |
| `AppMainColor` | `0xFF059669` | `0xFF001CB9` |
| `AppSecondaryColor` | `0xFF6EE7B7` | `0xFF358CFD` |
| `SoftAccentLight` | `0xFFECFDF5` | `0xFFE0EFFF` |
| `OnSoftAccentLight` | `0xFF065F46` | `0xFF00308F` |
| `OnSoftAccentMutedLight` | `0xFF54756A` | `0xFF4A6699` |
| `SoftAccentDark` | `0xFF064E3B` | `0xFF001A75` |
| `OnSoftAccentDark` | `0xFFD1FAE5` | `0xFFD0E1FF` |
| `OnSoftAccentMutedDark` | `0xFF6EE7B7` | `0xFF358CFD` |
| `PrimaryContainerDark` | `0xFF064E3B` | `0xFF001A75` |
| `OnPrimaryContainerDark` | `0xFF6EE7B7` | `0xFF358CFD` |

#### [MODIFY] [colors.xml](file:///D:/WithSadam/Cleaner-Compose/app/src/main/res/values/colors.xml)
- Update `app_main`, `app_secondary`, and `app_main_dark` to match the new blue theme.

| Resource Name | Current (Green) | New (Blue) |
| :--- | :--- | :--- |
| `app_main` | `#FF059669` | `#FF001CB9` |
| `app_secondary` | `#FF6EE7B7` | `#FF358CFD` |
| `app_main_dark` | `#FF047857` | `#FF0018A0` |

#### [MODIFY] [Various Drawables](file:///D:/WithSadam/Cleaner-Compose/app/src/main/res/drawable/)
- Replace hardcoded green hex code `#059669` with the new blue `#001CB9` in all vector drawable files.
  - `app_version.xml`
  - `audio_place.xml`
  - `bottom_setting_fill.xml`
  - `ic_add_widget.xml`
  - `ic_apk_cache.xml`
  - `ic_cache_files.xml`
  - `ic_delete.xml`
  - `ic_exit.xml`
  - `ic_files.xml`
  - `ic_files_sample.xml`
  - `ic_language.xml`
  - `ic_privacy_policy.xml`
  - `ic_rate_us.xml`
  - `ic_share_app.xml`
  - `ic_speed_download.xml`
  - `ic_speed_upload.xml`

## Verification Plan

### Manual Verification
- Deploy the app to a device or emulator.
- Verify that the primary UI elements (buttons, sliders, backgrounds) have changed from green to blue.
- Check both Light and Dark themes to ensure legibility and consistency.
- Verify that the app icon (if dynamically tinted or referenced) and splash screen (if any) reflect the new colors.
