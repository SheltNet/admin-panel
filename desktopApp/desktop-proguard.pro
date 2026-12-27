-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.graalvm.**
-dontwarn com.oracle.svm.**

-dontwarn io.ktor.utils.io.jvm.javaio.**

-dontwarn com.sun.jna.**
-dontwarn org.slf4j.impl.**

-keep class ** implements io.ktor.serialization.kotlinx.KotlinxSerializationExtensionProvider { *; }
-keep class io.ktor.serialization.kotlinx.json.KotlinxSerializationJsonExtensionProvider { *; }

-keep class **$$serializer { *; }
-keep class kotlinx.serialization.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable *;
}

-keep class com.sun.jna.** { *; }
-keep class com.sun.jna.platform.** { *; }
-dontwarn com.sun.jna.**

-keep class ** implements io.ktor.serialization.kotlinx.KotlinxSerializationExtensionProvider { *; }
-keep class io.ktor.serialization.kotlinx.json.KotlinxSerializationJsonExtensionProvider { *; }
-keep class **$$serializer { *; }
-keep class kotlinx.serialization.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class ** { @kotlinx.serialization.Serializable *; }

-keep,includedescriptorclasses class okio.** { *; }
-keep class okhttp3.** { *; }
-dontwarn okio.**
-dontwarn okhttp3.**

-dontoptimize

-keep class com.sun.jna.** { *; }
-keep class com.sun.jna.platform.** { *; }
-dontwarn com.sun.jna.**

-keep class ** implements io.ktor.serialization.kotlinx.KotlinxSerializationExtensionProvider { *; }
-keep class io.ktor.serialization.kotlinx.json.KotlinxSerializationJsonExtensionProvider { *; }
-keep class **$$serializer { *; }
-keep class kotlinx.serialization.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.graalvm.**
-dontwarn com.oracle.svm.**
