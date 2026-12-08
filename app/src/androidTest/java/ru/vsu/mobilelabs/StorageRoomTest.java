package ru.vsu.mobilelabs;

import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import androidx.room.Room;
import java.io.File;
import ru.vsu.mobilelabs.files.FileStore;
import ru.vsu.mobilelabs.room.Folder;
import ru.vsu.mobilelabs.room.LabDatabase;
import ru.vsu.mobilelabs.room.Note;

public class StorageRoomTest {
    @Test public void testPersistsFileAcrossStoreInstances() throws Exception {
        var context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String name = "проверка-" + System.nanoTime() + ".txt";
        File output = new File(new File(context.getFilesDir(), "documents"), name);
        try {
            new FileStore(context).write(name, "Первая строка\nSecond line");
            assertTrue(output.isFile());
            assertEquals("Первая строка\nSecond line", new FileStore(context).read(name));
        } finally { output.delete(); }
    }

    @Test public void testRoomRelationshipsSurviveReopening() {
        var context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String name = "test-" + System.nanoTime() + ".db";
        try {
            LabDatabase db = Room.databaseBuilder(context, LabDatabase.class, name).build();
            try {
                var dao = db.dao();
                long folder = dao.insertFolder(new Folder("Учёба"));
                long other = dao.insertFolder(new Folder("Личное"));
                long first = dao.insertNote(new Note(folder, "Файлы"));
                long second = dao.insertNote(new Note(folder, "Room"));
                long third = dao.insertNote(new Note(other, "Камера"));
                dao.linkNotes(first, second);
                dao.linkNotes(first, third);
                dao.linkNotes(second, third);
                dao.linkNotes(first, second); // duplicate does not create another link
            } finally { db.close(); }
            db = Room.databaseBuilder(context, LabDatabase.class, name).build();
            try {
                var dao = db.dao();
                var folders = dao.folders();
                assertEquals(2, folders.size());
                assertEquals(2, folders.get(0).notes.size());
                assertEquals(1, folders.get(1).notes.size());
                var notes = dao.notesWithLinks();
                assertEquals(3, notes.size());
                for (var note : notes) assertEquals(2, note.related.size());
            } finally { db.close(); }
        } finally { context.deleteDatabase(name); }
    }
}
