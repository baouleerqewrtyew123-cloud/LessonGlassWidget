# GlassSchool release: R8 minification + resource shrinking (same approach as GlassTavern).
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature, Exceptions

# Optional/transitive TLS and networking backends.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
