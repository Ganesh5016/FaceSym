# TensorFlow Lite
-keep class org.tensorflow.lite.** { *; }
-keep class org.tensorflow.lite.gpu.** { *; }

# MediaPipe
-keep class com.google.mediapipe.** { *; }
-keep class com.google.mediapipe.tasks.** { *; }

# iText PDF
-keep class com.itextpdf.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Hilt
-keep class dagger.hilt.** { *; }

# Keep data models
-keep class com.facesym.ai.data.model.** { *; }

# Kotlin serialization
-keepattributes *Annotation*
-keepattributes Signature

# General Android
-keepattributes SourceFile,LineNumberTable
