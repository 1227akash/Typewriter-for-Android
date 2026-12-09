# Play Store R8 / ProGuard rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**
