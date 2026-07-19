# Implementation Plan - Simple Video Player

Implement a generic video player screen accessible from any video thumbnail in the app.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///D:/WithSadam/Cleaner-Compose/gradle/libs.versions.toml)
- Add `media3` version and libraries: `androidx.media3:media3-exoplayer` and `androidx.media3:media3-ui`.

#### [MODIFY] [build.gradle.kts](file:///D:/WithSadam/Cleaner-Compose/app/build.gradle.kts)
- Add `media3` dependencies.

### Navigation

#### [MODIFY] [NavRoute.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/graph/NavRoute.kt)
- Add `VIDEO_PLAYER_SCREEN` route with a path argument.
- Add `VideoPlayerScreenRoute` data object with `createRoute(videoPath: String)`.

#### [MODIFY] [AppNavGraph.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/graph/AppNavGraph.kt)
- Add the `VideoPlayerScreen` to the navigation graph.

### UI Components

#### [NEW] [VideoPlayerScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/video/VideoPlayerScreen.kt)
- Implement a simple screen with `ExoPlayer`.
- Features: Play/Pause button, Top Back button, Full-screen video display.

#### [MODIFY] [MediaGridItem.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/common/MediaGridItem.kt)
- Update `MediaGridItem` and `MediaGrid` to handle video thumbnail clicks for playing.
- Add `onPlay: (String) -> Unit` parameter.

#### [MODIFY] [DuplicateVideoScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/duplicate/DuplicateVideoScreen.kt)
- Update `DuplicateVideoThumbnail` to trigger video playback when the play icon is clicked.

### Other Screens
- I will check other screens like `AiCleanerScreen.kt`, `WASeeAllScreen.kt`, etc., to ensure they also navigate to the video player.

## Verification Plan

### Automated Tests
- I will verify the build after adding dependencies.

### Manual Verification
- Deploy the app.
- Go to "Duplicate Videos" or any screen with video thumbnails.
- Click a video thumbnail/play icon.
- Verify the video player opens and plays the video.
- Test play/pause and back button.
