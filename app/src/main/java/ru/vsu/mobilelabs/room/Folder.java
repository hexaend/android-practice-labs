package ru.vsu.mobilelabs.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "folders")
public class Folder {
    @PrimaryKey(autoGenerate = true) public long id;
    @NonNull public String name;
    public Folder(@NonNull String name) { this.name = name; }
    @NonNull @Override public String toString() { return name; }
}
