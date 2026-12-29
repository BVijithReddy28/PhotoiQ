-keepattributes *Annotation*
-keepclassmembers class * {
    @javax.inject.* <fields>;
    @javax.inject.* <init>(...);
}
-keep class com.photoiq.ai.data.remote.dto.** { *; }
-dontwarn kotlinx.serialization.**
