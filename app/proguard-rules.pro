# ProGuard / R8 rules for NDA Discipline Tracker (com.ndadiscipline.tracker)

# Keep Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep BroadcastReceivers declared in AndroidManifest.xml
-keep class com.ndadiscipline.tracker.notifications.ReminderReceiver { *; }
-keep class com.ndadiscipline.tracker.notifications.BootCompletedReceiver { *; }

# Keep enum values used by Room TypeConverters
-keepclassmembers enum com.ndadiscipline.tracker.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve line numbers for stack traces
-keepattributes SourceFile,LineNumberTable
