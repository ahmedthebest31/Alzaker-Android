# =====================================================================
# R8 / ProGuard rules for Al-Zaker (release builds, full mode).
# =====================================================================

# ---- WorkManager + Room (WorkManager's internal WorkDatabase) ----
# R8 full mode strips the no-arg constructor of Room-generated
# `*_Impl` classes, which Room instantiates via reflection. Keep them.
-keep class androidx.work.** { *; }
-keep class androidx.room.** { *; }

# Keep every RoomDatabase subclass (including WorkDatabase_Impl) and its
# constructors so Room can instantiate them reflectively.
-keep class * extends androidx.room.RoomDatabase { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keepclassmembers class androidx.work.impl.WorkDatabase_Impl {
    <init>(...);
}

# ---- Workers (instantiated by WorkManager via reflection) ----
-keep class com.ahmedsamy.alzaker.reminder.ReminderWatchdogWorker { *; }
-keep class * extends androidx.work.Worker {
    <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.CoroutineWorker {
    <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ---- androidx.startup Initializers (referenced from the manifest) ----
-keep class * implements androidx.startup.Initializer { *; }
-keep class androidx.startup.Initializer { *; }

# ---- Keep generic signatures / inner classes needed by Room/WorkManager ----
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault

# ---- Gson-style safety (org.json is platform; no extra rules needed) ----

# ---- Google Play In-App Review (Play Core) ----
# Play Core resolves parts of its review flow reflectively and passes
# Parcelable review state across the Play Store process boundary. Keep the
# review surface intact under R8 full mode.
-keep class com.google.android.play.core.review.** { *; }
-keep class com.google.android.play.core.ktx.** { *; }
-dontwarn com.google.android.play.core.**

# ---- Do not warn about optional dependencies ----
-dontwarn androidx.work.**
-dontwarn androidx.room.**