package ru.vsu.mobilelabs.room;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Folder.class, Note.class, NoteLink.class}, version = 1)
public abstract class LabDatabase extends RoomDatabase {
    private static LabDatabase instance;
    static final ExecutorService IO = Executors.newSingleThreadExecutor();
    public abstract LabDao dao();

    public static synchronized LabDatabase get(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), LabDatabase.class, "practice.db").build();
        }
        return instance;
    }
}
