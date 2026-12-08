package ru.vsu.mobilelabs.room;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "note_links", primaryKeys = {"noteId", "relatedId"}, indices = @Index("relatedId"),
        foreignKeys = {
            @ForeignKey(entity = Note.class, parentColumns = "id", childColumns = "noteId", onDelete = ForeignKey.CASCADE),
            @ForeignKey(entity = Note.class, parentColumns = "id", childColumns = "relatedId", onDelete = ForeignKey.CASCADE)
        })
public class NoteLink {
    public long noteId;
    public long relatedId;
    public NoteLink(long noteId, long relatedId) { this.noteId = noteId; this.relatedId = relatedId; }
}
