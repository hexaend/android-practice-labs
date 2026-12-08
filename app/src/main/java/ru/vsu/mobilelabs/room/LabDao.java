package ru.vsu.mobilelabs.room;

import androidx.room.Dao;
import androidx.room.Embedded;
import androidx.room.Insert;
import androidx.room.Junction;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Relation;
import androidx.room.Transaction;
import java.util.List;

@Dao
public interface LabDao {
    class FolderWithNotes {
        @Embedded public Folder folder;
        @Relation(parentColumn = "id", entityColumn = "folderId") public List<Note> notes;
    }

    class NoteWithLinks {
        @Embedded public Note note;
        @Relation(parentColumn = "id", entityColumn = "id",
                associateBy = @Junction(value = NoteLink.class,
                        parentColumn = "noteId", entityColumn = "relatedId"))
        public List<Note> related;
    }

    @Insert long insertFolder(Folder folder);
    @Insert long insertNote(Note note);
    @Insert(onConflict = OnConflictStrategy.IGNORE) long insertLink(NoteLink link);

    @Transaction @Query("SELECT * FROM folders ORDER BY id") List<FolderWithNotes> folders();
    @Transaction @Query("SELECT * FROM notes ORDER BY id") List<NoteWithLinks> notesWithLinks();

    @Transaction default void linkNotes(long first, long second) {
        if (first == second) throw new IllegalArgumentException("Нельзя связать заметку с собой.");
        insertLink(new NoteLink(first, second));
        insertLink(new NoteLink(second, first));
    }
}
