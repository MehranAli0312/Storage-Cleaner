-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keepattributes Signature,InnerClasses,EnclosingMethod,Exceptions
-keepattributes *Annotation*,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.phone.cleaner.junk.remover.storage.boost.** { *; }

-keep class com.phone.cleaner.junk.remover.storage.boost.domain.models.** { *; }
-keep class com.phone.cleaner.junk.remover.storage.boost.util.states.** { *; }

-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

-keep class com.phone.cleaner.junk.remover.storage.boost.widget.** { *; }


# media3 classes ko merge hone se roko (LogSessionId crash on API < 31, androidx/media#2535).
# allowshrinking/allowobfuscation: unused classes hat'ti rahen aur naam obfuscate hote rahen.
-keep,allowshrinking,allowobfuscation class androidx.media3.**