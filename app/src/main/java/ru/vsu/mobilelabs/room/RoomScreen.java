package ru.vsu.mobilelabs.room;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.function.Consumer;
import ru.vsu.mobilelabs.Ui;

public final class RoomScreen {
    private final Activity host;
    private final LinearLayout root;
    private final LabDatabase db;
    private final TextView status;
    private final LinearLayout list;

    public RoomScreen(Activity host, LinearLayout root) {
        this.host = host;
        this.root = root;
        db = LabDatabase.get(host);
        status = Ui.text(host, "Загрузка…", 15);
        list = Ui.column(host);
    }

    public void show() {
        Ui.title(root, "Заметки и связи", "Папка содержит несколько заметок. Заметки можно связывать между собой.");
        Ui.add(root, Ui.button(host, "Новая папка", () -> prompt("Новая папка", "Название папки",
                name -> update(() -> db.dao().insertFolder(new Folder(name))))), 12);
        Ui.add(root, status, 8);
        Ui.add(root, list, 2);
        update(() -> {});
    }

    private void update(Runnable change) {
        LabDatabase.IO.execute(() -> {
            try {
                change.run();
                db.runInTransaction(() -> {
                    var folders = db.dao().folders();
                    var notes = db.dao().notesWithLinks();
                    host.runOnUiThread(() -> {
                        if (root.isAttachedToWindow()) render(folders, notes);
                    });
                });
            } catch (RuntimeException e) {
                android.util.Log.e("RoomScreen", "Room operation failed", e);
                host.runOnUiThread(() -> status.setText("Не удалось обновить базу данных."));
            }
        });
    }

    private void render(List<LabDao.FolderWithNotes> folders, List<LabDao.NoteWithLinks> all) {
        list.removeAllViews();
        status.setText(folders.isEmpty() ? "Создайте папку для первой заметки."
                : "Папок: " + folders.size() + " · Заметок: " + all.size());
        for (var entry : folders) {
            LinearLayout card = Ui.card(list);
            Ui.add(card, Ui.text(host, entry.folder.name + " · " + entry.notes.size(), 20), 0);
            Ui.add(card, Ui.button(host, "Добавить заметку", () -> prompt("Новая заметка", "Название заметки",
                    title -> update(() -> db.dao().insertNote(new Note(entry.folder.id, title))))), 6);
            for (var row : all) {
                if (row.note.folderId != entry.folder.id) continue;
                Ui.add(card, Ui.text(host, row.note.title, 18), 10);
                String links = String.join(", ", row.related.stream().map(n -> n.title).collect(java.util.stream.Collectors.toList()));
                Ui.add(card, Ui.text(host, links.isEmpty() ? "Связей нет" : "Связано: " + links, 14), 2);
                Ui.add(card, Ui.button(host, "Связать заметку", () -> chooseLink(row, all, folders)), 2);
            }
        }
    }

    private void chooseLink(LabDao.NoteWithLinks source, List<LabDao.NoteWithLinks> all,
                            List<LabDao.FolderWithNotes> folders) {
        var candidates = all.stream().map(row -> row.note)
                .filter(n -> n.id != source.note.id && source.related.stream().noneMatch(r -> r.id == n.id))
                .collect(java.util.stream.Collectors.toList());
        if (candidates.isEmpty()) {
            new AlertDialog.Builder(host).setTitle("Нет доступных заметок")
                    .setMessage("Создайте ещё одну заметку, чтобы добавить связь.")
                    .setPositiveButton("Понятно", null).show();
            return;
        }
        String[] names = candidates.stream().map(n -> n.title + " · " + folders.stream()
                .filter(f -> f.folder.id == n.folderId).findFirst().map(f -> f.folder.name).orElse(""))
                .toArray(String[]::new);
        new AlertDialog.Builder(host).setTitle("Связать с «" + source.note.title + "»")
                .setItems(names, (dialog, i) -> update(() -> db.dao().linkNotes(source.note.id, candidates.get(i).id)))
                .setNegativeButton("Отмена", null).show();
    }

    private void prompt(String title, String hint, Consumer<String> save) {
        EditText input = Ui.input(host, hint, true);
        input.setFilters(new android.text.InputFilter[] { new android.text.InputFilter.LengthFilter(80) });
        LinearLayout form = Ui.column(host);
        int p = Ui.dp(host, 20);
        form.setPadding(p, 0, p, 0);
        Ui.add(form, input, 10);
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(title).setView(form)
                .setNegativeButton("Отмена", null).setPositiveButton("Сохранить", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) { input.setError("Введите название"); return; }
            save.accept(value);
            dialog.dismiss();
        });
    }
}
