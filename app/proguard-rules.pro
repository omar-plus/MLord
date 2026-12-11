# Kotlinx serialization
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-dontnote kotlinx.serialization.**

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mlord.**$$serializer {
    *;
}
-keepclassmembers class com.mlord.** {
    *** Companion;
}
-keepclasseswithmembers class com.mlord.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Hilt / Dagger
-dontwarn com.google.errorprone.annotations.**

# Keep the app entry points
-keep class com.mlord.app.MLordApp { *; }
-keep class com.mlord.app.MainActivity { *; }
