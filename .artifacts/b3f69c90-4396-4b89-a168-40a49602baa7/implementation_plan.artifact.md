# Implementation Plan - Refactor Photo Compress Preview Screen

Simplify the `PhotoCompressPreviewScreen` by removing the multi-image navigation and the result comparison UI, as the app now only handles one image at a time and results will be shown on a new screen in the future.

## User Review Required

> [!IMPORTANT]
> The "Before and After" comparison and the result display will be removed. The screen will now only focus on previewing the selected image and choosing the compression level.

## Proposed Changes

### Photo Compression

#### [MODIFY] [PhotoCompressPreviewScreen.kt](file:///D:/WithSadam/Cleaner-Compose/app/src/main/java/com/example/alldoccompose/ui/screens/compress/PhotoCompressPreviewScreen.kt)
- Remove `PreviewThumbnailStrip` and `PagerDotIndicator` components.
- Remove `HorizontalPager` and replace it with a single `PreviewImage`.
- Remove the `if (hasResults)` blocks for result summary, comparison text, and slider.
- Remove `CompressedPage` and associated bitmap decoding functions (`rememberMatchedImageBitmaps`, `decodeMatchedBitmaps`).
- Simplify `AnimatedButton` to only trigger compression.
- Update `LaunchedEffect(uiState)` to navigate to `MoreFeatureSuccessScreenRoute` when compression is done (`PhotoCompressUiState.Ready`), as a placeholder for the future result screen.
- Remove unused variables like `results`, `hasResults`, `pageCount`, `pagerState`, and `thumbnailListState`.

## Verification Plan

### Automated Tests
- Build the project to ensure no compilation errors after removing components and functions.

### Manual Verification
- Navigate to the Photo Compressor.
- Select an image.
- Verify the preview screen shows only the selected image and the compression level slider.
- Verify the "Compress" button triggers the process and navigates to the success screen once finished.
