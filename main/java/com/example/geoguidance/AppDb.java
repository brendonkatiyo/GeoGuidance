package com.example.geoguidance;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Location.class}, version = 2)
public abstract class AppDb extends RoomDatabase {

    public abstract LocationD locationDao();

    private static AppDb instance;

    public static AppDb getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDb.class,
                            "geo_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}