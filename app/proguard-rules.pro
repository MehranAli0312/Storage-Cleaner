# Crashlytics stack traces stay readable while class names are still obfuscated.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Generic signatures and annotations are read at runtime by Gson and the Compose tooling.
-keepattributes Signature,InnerClasses,EnclosingMethod,Exceptions
-keepattributes *Annotation*,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# @Parcelize models travel through nav args; R8 full mode drops CREATOR without this.
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Enum constant names are persisted (SignalSnapshot JSON) and passed as nav route args,
# then read back with valueOf / entries.firstOrNull { it.name == name }.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.phone.cleaner.junk.remover.storage.boost.** { *; }

-keep class com.phone.cleaner.junk.remover.storage.boost.domain.models.** { *; }
-keep class com.phone.cleaner.junk.remover.storage.boost.util.states.** { *; }

# Gson builds the Remote Config models without running their constructors, so the field
# names have to survive.
-keep class com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfig { *; }
-keep class com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.SplashAdConfig { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-dontwarn sun.misc.**

# WorkManager instantiates the notification workers by class name.
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Room (2.6.1, pulled in by WorkManager) builds WorkDatabase_Impl through its no-arg
# constructor by reflection. Room's own rule keeps the class but not the constructor
# under R8 full mode, which crashed WorkManagerInitializer at startup.
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# The Glance widget and its receiver are constructed by the framework, not by app code.
-keep class com.phone.cleaner.junk.remover.storage.boost.widget.** { *; }

# Optional TLS providers OkHttp links against but this app never ships.
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**

# Fallback for the media3 LogSessionId crash on API < 31 (androidx/media#2535).
# Primary fix is disableHorizontalClassMerging in gradle.properties. If the crash
# still shows up on Android 9-11, uncomment this - keeping the classes stops R8
# merging them, at the cost of no shrinking/obfuscation for media3.
#-keep class androidx.media3.** { *; }
