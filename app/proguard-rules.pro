# Keep Kotlinx Serialization models & generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.telfazi.smarttv.data.**$$serializer { *; }
-keepclassmembers class com.telfazi.smarttv.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.telfazi.smarttv.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
