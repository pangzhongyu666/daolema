# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ============ 项目自定义混淆规则 ============

# SQLCipher 通过 JNI 按“精确类名+方法名”注册原生方法，
# 混淆会重命名这些符号导致 UnsatisfiedLinkError（启动即闪退）。
-keep class net.sqlcipher.** { *; }
-dontwarn net.sqlcipher.**

# EncryptedSharedPreferences 底层依赖 Tink，Tink 通过反射注册密钥类型，
# 混淆后会导致密钥解析失败（启动即闪退）。
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# 导出/导入使用 Gson 反射序列化，字段名被混淆会导致备份 JSON 损坏。
-keep class com.daolema.app.data.export.** { *; }
-keepattributes Signature
-keepattributes *Annotation*