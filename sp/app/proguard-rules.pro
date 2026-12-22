# Room keeps entities/DAOs via generated code; preserve core metadata
-keep class com.ruko.focus.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.**
