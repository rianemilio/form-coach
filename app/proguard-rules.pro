# MediaPipe ships no consumer rules; its native code calls back into Java
# by name and its protos are read through reflection.
-keep class com.google.mediapipe.** { *; }
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.mediapipe.**

# Flogger finds its caller by class name on the stack; renaming makes
# MediaPipe's Graph fail to initialize with "no caller found on the stack".
-keep class com.google.common.flogger.** { *; }
-dontwarn com.google.common.flogger.**
-dontwarn com.google.protobuf.**
