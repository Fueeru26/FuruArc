# empty

# JNI: the names of the native methods are looked up by the Rust library
-keepclasseswithmembernames class * { native <methods>; }
-keep class com.furuarc.core.nativecore.NativeCore { *; }
