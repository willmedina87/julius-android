# ProGuard / R8 rules for Julius (Google Play Release)

# Keep readable line numbers and source file names for Play Console crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations used by R8/Room/Serialization/Firestore
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep @Keep annotated classes and members (Firestore DTOs)
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <fields>;
}
-keepclasseswithmembers class * {
    @androidx.annotation.Keep <methods>;
}

# Firestore models & reflection serialization (toObjects)
-keep class com.willmedina.julius.data.cloud.** { *; }
-keepclassmembers class com.willmedina.julius.data.cloud.** { *; }

# Navigation Compose routes & kotlinx.serialization (@Serializable)
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
    static ** serializer();
}
-keep,includedescriptorclasses class com.willmedina.julius.**$$serializer { *; }
-keepclassmembers class com.willmedina.julius.** {
    *** Companion;
}
-keepclasseswithmembers class com.willmedina.julius.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.willmedina.julius.ui.DashboardRoute { *; }
-keep class com.willmedina.julius.ui.TransactionsRoute { *; }
-keep class com.willmedina.julius.ui.PlanningRoute { *; }
-keep class com.willmedina.julius.ui.ReportsRoute { *; }
-keep class com.willmedina.julius.ui.MoreRoute { *; }

# Backup JSON, AI context models & Room entities/enums
-keep class com.willmedina.julius.data.model.** { *; }
-keep class com.willmedina.julius.ai.** { *; }
-keep class com.willmedina.julius.util.BackupPayload** { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Jetpack Credential Manager & Google ID Sign-In
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Firebase Auth / Firestore
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
