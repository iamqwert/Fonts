# Keep kotlinx.serialization generated serializers and Navigation 3 route keys
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class dev.iamqwert.fonts.data.model.**$$serializer { *; }
-keepclassmembers class dev.iamqwert.fonts.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class dev.iamqwert.fonts.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Navigation 3 @Serializable NavKey routes
-keep,includedescriptorclasses class dev.iamqwert.fonts.**Route** { *; }
-keep,includedescriptorclasses class dev.iamqwert.fonts.**Route**$$serializer { *; }
-keepclassmembers class dev.iamqwert.fonts.**Route** {
    *** Companion;
}

# OkHttp / Okio optional platform references
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
