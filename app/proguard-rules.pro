# MediaPipe ships no consumer rules; its native code calls back into Java
# by name and its protos are read through reflection.
-keep class com.google.mediapipe.** { *; }
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.mediapipe.**
-dontwarn com.google.protobuf.**
