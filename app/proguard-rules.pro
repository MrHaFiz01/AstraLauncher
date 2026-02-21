# AstraLauncher ProGuard Rules
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keep class com.astra.launcher.native.** { *; }
-keep class com.astra.launcher.renderer.** { *; }
-keep class com.astra.launcher.plugins.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-dontwarn org.lwjgl.**
