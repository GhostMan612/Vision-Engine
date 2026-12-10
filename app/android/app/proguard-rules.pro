# ============================================================
# As Above, So Below. As Within, So Without.
# The Future Dictates the Past and the Past is Always Present.
# ============================================================
# Genesis: new file, 10 Dec 2026 - release-gate R8 rules.
# Flutter's embedding and the plugins ship their own consumer rules;
# only JNI/native-callback entry points need explicit keeps here.

# FFmpegKit is driven from Dart, but its JNI callbacks re-enter these
# classes by name, so they must survive R8.
-keep class com.antonkarpenko.ffmpegkit.** { *; }
