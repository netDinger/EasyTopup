# SQLCipher JNI — R8 must not rename native-linked fields (e.g. mNativeHandle).
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }
-keepclassmembers class net.sqlcipher.database.SQLiteDatabase {
    native <methods>;
    long mNativeHandle;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Kotlinx Serialization (Nav routes / DTOs)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.ppk.easytopup.**$$serializer { *; }
-keepclassmembers class com.ppk.easytopup.** {
    *** Companion;
}
-keepclasseswithmembers class com.ppk.easytopup.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Koin
-keep class org.koin.** { *; }
-keep class * extends org.koin.core.module.Module
-dontwarn org.koin.**
