package ru.vsu.mobilelabs.files;

import android.content.Context;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.FileNotFoundException;
import java.io.IOException;
import ru.vsu.mobilelabs.Ui;

public final class FileScreen {
    private FileScreen() {}

    public static void show(LinearLayout root, Context c) {
        FileStore storage = new FileStore(c);
        Ui.title(root, "Внутренние файлы", "Запишите UTF-8 текст и прочитайте его из закрытой папки приложения.");
        LinearLayout form = Ui.card(root);
        EditText name = Ui.input(c, "Имя файла", true);
        name.setText("notes.txt");
        EditText body = Ui.input(c, "Содержимое файла", false);
        body.setFilters(new InputFilter[] { new InputFilter.LengthFilter(8000) });
        Ui.add(form, name, 0);
        Ui.add(form, body, 6);
        TextView status = Ui.text(c, "Выберите действие", 15);
        Ui.add(form, Ui.button(c, "Записать в файл", () -> {
            try {
                storage.write(name.getText().toString(), body.getText().toString());
                status.setText("Файл сохранён во внутреннем хранилище.");
            } catch (IllegalArgumentException e) {
                status.setText(e.getMessage());
            } catch (IOException e) {
                status.setText("Не удалось записать файл.");
            }
        }), 8);
        Ui.add(form, Ui.button(c, "Прочитать файл", () -> {
            try {
                body.setText(storage.read(name.getText().toString()));
                status.setText("Содержимое прочитано из файла.");
            } catch (IllegalArgumentException e) {
                status.setText(e.getMessage());
            } catch (FileNotFoundException e) {
                status.setText("Файл с таким именем не найден.");
            } catch (IOException e) {
                status.setText("Не удалось прочитать файл.");
            }
        }), 0);
        Ui.add(root, status, 12);
    }
}
