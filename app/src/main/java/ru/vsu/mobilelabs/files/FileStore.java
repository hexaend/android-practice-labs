package ru.vsu.mobilelabs.files;

import android.content.Context;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class FileStore {
    private final File directory;

    public FileStore(Context context) {
        directory = new File(context.getFilesDir(), "documents");
    }

    private File path(String name) {
        String safe = name.trim();
        if (safe.isEmpty() || safe.equals(".") || safe.equals("..")
                || !safe.matches("[\\p{L}\\p{N}_. -]{1,60}")) {
            throw new IllegalArgumentException("Укажите имя до 60 символов без символов пути.");
        }
        return new File(directory, safe);
    }

    public void write(String name, String content) throws IOException {
        File file = path(name);
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Каталог недоступен");
        AtomicFile atomic = new AtomicFile(file);
        FileOutputStream out = atomic.startWrite();
        try {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            atomic.finishWrite(out);
        } catch (IOException | RuntimeException e) {
            atomic.failWrite(out);
            throw e;
        }
    }

    public String read(String name) throws IOException {
        AtomicFile atomic = new AtomicFile(path(name));
        try (InputStreamReader reader = new InputStreamReader(atomic.openRead(), StandardCharsets.UTF_8)) {
            StringBuilder result = new StringBuilder();
            char[] buffer = new char[2048];
            int count;
            while ((count = reader.read(buffer)) != -1) result.append(buffer, 0, count);
            return result.toString();
        }
    }
}
