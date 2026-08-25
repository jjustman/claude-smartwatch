# --- Anthropic Java SDK / Jackson -------------------------------------------
# The SDK models API objects with Jackson databind, which reflects over the
# generated model classes. Keep them and their annotations intact.
-keep class com.anthropic.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

-keep class com.fasterxml.jackson.** { *; }
-keepnames class com.fasterxml.jackson.** { *; }

# Jackson (and OkHttp) reference JDK/JVM-only classes that never exist on
# Android. They are unreachable at runtime; silence the R8 warnings.
-dontwarn java.beans.**
-dontwarn com.fasterxml.jackson.databind.ext.**
-dontwarn org.w3c.dom.bootstrap.**
-dontwarn org.slf4j.**
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**

# The SDK's structured-outputs helper (and the JSON-schema generator behind it)
# reflect over java.lang.reflect.AnnotatedType, which Android's runtime does not
# have. This app never asks for structured outputs, so those paths are dead code.
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn java.lang.reflect.AnnotatedParameterizedType
-dontwarn java.lang.reflect.AnnotatedArrayType
-dontwarn java.lang.reflect.AnnotatedTypeVariable
-dontwarn java.lang.reflect.AnnotatedWildcardType
-dontwarn com.github.victools.**
