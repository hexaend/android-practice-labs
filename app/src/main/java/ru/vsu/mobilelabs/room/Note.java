package ru.vsu.mobilelabs.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes", indices = @Index("folderId"),
        foreignKeys = @ForeignKey(entity = Folder.class, parentColumns = "id",
                childColumns = "folderId", onDelete = ForeignKey.CASCADE))
public class Note {
    @PrimaryKey(autoGenerate = true) public long id;
    public long folderId;
    @NonNull public String title;
    public Note(long folderId, @NonNull String title) {
        this.folderId = folderId;
        this.title = title;
    }
}
