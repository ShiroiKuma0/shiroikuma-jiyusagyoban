-keep class com.sysadmindoc.ruledeck.core.model.** { *; }
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * { @kotlinx.serialization.Serializable <fields>; }

# Keep manifest-declared entry points
-keep class com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
-keep class com.opentasker.app.MainActivity

# Room generated code
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Dao class *
-keep @androidx.room.Entity class *

# Shizuku AIDL stubs, binder hand-off and IPC reflection
-keep class moe.shizuku.** { *; }
-keep class rikka.shizuku.** { *; }
-keep class rikka.sui.** { *; }
-keep class com.sysadmindoc.ruledeck.core.power.ShizukuCommandUserService { *; }
-keep interface com.sysadmindoc.ruledeck.core.power.IShizukuCommandService { *; }

# Native key grabber (Shizuku UserService). The JNI symbols are derived from the class + method names,
# and the service is instantiated by name inside the privileged process — so it must NOT be renamed or
# stripped. onNativeKey is called from JNI by name.
-keep class com.sysadmindoc.ruledeck.core.input.KeyGrabberService {
    <init>(...);
    native <methods>;
    void onNativeKey(int, int);
}
-keep class com.sysadmindoc.ruledeck.core.input.IKeyGrabber* { *; }

# Wallpaper bridge (Shizuku UserService) — same reason again. Missing this rule cost a debugging
# round: bindUserService simply never connected, the bind timed out after 8s, and wallpaper.live fell
# back to the picker while still reporting success. There is no error to read; the class is just gone.
-keep class com.sysadmindoc.ruledeck.core.wallpaper.WallpaperBridgeService {
    <init>();
    *;
}
-keep class com.sysadmindoc.ruledeck.core.wallpaper.IWallpaperBridge { *; }
-keep class com.sysadmindoc.ruledeck.core.wallpaper.IWallpaperBridge$* { *; }

# Telephony bridge (Shizuku UserService) — same reason: Shizuku instantiates it BY NAME inside the
# privileged process, so R8 renaming or stripping it makes bindUserService fail with nothing but a
# null binder. The AIDL stub must survive intact too.
-keep class com.sysadmindoc.ruledeck.core.telephony.TelephonyBridgeService {
    <init>(...);
    *;
}
-keep class com.sysadmindoc.ruledeck.core.telephony.ITelephonyBridge* { *; }

# Connection bridge (Shizuku UserService) — the same again: instantiated BY NAME in the privileged
# process, and its AIDL stub must survive intact.
-keep class com.sysadmindoc.ruledeck.core.connection.ConnectionBridgeService {
    <init>(...);
    *;
}
-keep class com.sysadmindoc.ruledeck.core.connection.IConnectionBridge* { *; }

# RE2J internals (uses sun.misc.Unsafe fallback)
-dontwarn com.google.re2j.**
-keep class com.google.re2j.** { *; }

# apksig (on-device signing of generated share-relay APKs). It reflects over signature-algorithm and
# signing-block helpers internally; R8 minification broke block encoding at runtime ("Failed to encode
# signature block"), so keep the whole library and silence its optional-dependency warnings.
-keep class com.android.apksig.** { *; }
-dontwarn com.android.apksig.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**

# The ssh client of the reverse tunnel (core/tunnel). It picks every algorithm class by NAME from a
# table of strings, so nothing in it may be renamed or removed; what it can use but we do not ship
# (unix sockets, the Pageant and ssh-agent bridges, Kerberos, log frameworks) is only warned about.
-keep class com.jcraft.jsch.** { *; }
-dontwarn com.jcraft.jsch.**
-dontwarn com.sun.jna.**
-dontwarn org.newsclub.net.unix.**
-dontwarn org.apache.logging.log4j.**
-dontwarn org.slf4j.**
-dontwarn org.ietf.jgss.**

# kotlinx-serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# ONNX Runtime (文字認識 / OCR).
# Its native layer looks Java classes, fields and constructors up BY NAME through JNI — TensorInfo,
# OnnxTensor, the value types it instantiates when converting a result back. R8 renaming them does not
# fail at build or link time: the session is created fine and the process aborts inside
# convertToTensorInfo on the first run() with a SIGABRT, which reads like a native bug rather than a
# minification one. Keep the whole package.
-keep class ai.onnxruntime.** { *; }
-keepclassmembers class ai.onnxruntime.** { *; }
-dontwarn ai.onnxruntime.**

# 常時表示 (the always-on clock layer): the Shizuku user service that switches the panel and the
# fingerprint reader. Shizuku instantiates it by name in its own process, and the binder interface is
# matched by method ids — neither may be renamed or stripped.
-keep class com.sysadmindoc.ruledeck.standby.StandbyBridgeService {
    <init>();
    <init>(android.content.Context);
}
-keep class com.sysadmindoc.ruledeck.standby.IStandbyBridge { *; }
-keep class com.sysadmindoc.ruledeck.standby.IStandbyBridge$* { *; }
