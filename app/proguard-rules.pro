# R8 / ProGuard rules for QR OFICIAL
# Keep line numbers & source file names so Play Console crash stacktraces can be deobfuscated via mapping.txt
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Room: Room.databaseBuilder resolves <Database>_Impl via Class.forName at runtime
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}
-keep class com.example.data.AppDatabase_Impl {
    public <init>();
}

# Lifecycle ViewModel constructors (defensive keep for factory instantiation)
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModelProvider$Factory {
    <init>(...);
}

-keep class com.example.ui.screens.ScanScreenKt* { *; }
-keep class androidx.camera.** { *; }
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_** { *; }
