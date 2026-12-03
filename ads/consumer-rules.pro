-keep class com.example.ads.AdsManager { *; }
-keep class com.example.ads.di.AdsModuleKt { *; }

-keepclassmembers class com.example.ads.internal.** {
    public void onAd*(...);
}
