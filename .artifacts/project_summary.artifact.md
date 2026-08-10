# Project Summary: Cleaner-Compose

Cleaner-Compose is a comprehensive, feature-rich Android utility application built using modern Android development practices. It focuses on device optimization, storage cleaning, and media management.

## 🚀 Key Features

### 1. **Cleaner & Optimizer**
- **Junk Cleaner**: Scans and removes cache files, temporary files, empty folders, and residual junk.
- **AI Cleaner**: Leverages AI to categorize and clean large files, duplicate media, and obsolete APKs.
- **App Cleaner**: Manage and uninstall applications to free up space.

### 2. **Media Management**
- **Duplicate Finder**: Identifies duplicate photos, videos, audio, and documents.
- **Photo & Video Compressor**: Reduces file size without significant quality loss.
- **Similar Photo Detection**: Groups similar photos for easy review and deletion.
- **Media Organization**: Categorized views for all documents, videos, and AI-sorted media.

### 3. **Specialized Tools**
- **WhatsApp Cleaner**: Dedicated tools to manage WhatsApp-specific media (Audio, Video, Documents, etc.).
- **Battery Manager**: Provides real-time battery information and optimization steps.
- **Internet Speed Test**: Integrated tool to check network performance.
- **Contact Manager**: A robust contact hub for backups, restores, and cleaning duplicate or incomplete contacts.

### 4. **User Experience**
- **Modern UI**: Built entirely with Jetpack Compose and Material 3.
- **Multilingual Support**: Support for multiple languages.
- **Theme Support**: Light and Dark mode options.
- **Onboarding & Splash**: Smooth user entry experience.
- **Pro Features**: Subscription-based model (Google Play Billing) for premium features.
- **App Widgets**: Quick access via Android Glance widgets.

## 🛠️ Technology Stack

| Category | Technology Used |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose (Material 3) |
| **Architecture** | Clean Architecture + MVVM |
| **Dependency Injection** | Koin |
| **Navigation** | Jetpack Compose Navigation |
| **Storage** | Jetpack DataStore |
| **Networking** | OkHttp |
| **Image/Video Loading**| Coil (Compose & Video support) |
| **Media Playback/Editing**| Media3 (ExoPlayer, Transformer, Effect) |
| **Artificial Intelligence**| ML Kit (Image Labeling, AI Sorting) |
| **Cloud Services** | Firebase (Crashlytics, Analytics, Remote Config) |
| **Monetization** | Google Play Billing (PBL) |
| **Animations** | Lottie, Shimmer, Compose BeforeAfter |

## 📊 Project Progress

The project is in an **advanced stage of development**, with most core features implemented and integrated.

- **Structure**: Well-defined `:app` and `:common` modules with a clear separation of concerns (DI, Domain, Data, UI).
- **Complexity**: High, managing various system permissions (Storage, Contacts, Notifications) and complex media processing tasks.
- **Integration**: Fully integrated with Firebase for monitoring and Google Play for monetization.

This summary serves as a context baseline for future development, refactoring, or feature additions.
