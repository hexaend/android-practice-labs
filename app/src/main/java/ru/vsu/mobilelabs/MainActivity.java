package ru.vsu.mobilelabs;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import ru.vsu.mobilelabs.camera.CameraScreen;
import ru.vsu.mobilelabs.files.FileScreen;
import ru.vsu.mobilelabs.room.RoomScreen;

public final class MainActivity extends ComponentActivity {
    private final ActivityResultLauncher<String> cameraPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), allowed -> {
                if (this.camera != null) this.camera.onPermissionResult(allowed);
            });
    private final Button[] buttons = new Button[3];
    private LinearLayout content;
    private ScrollView scroll;
    private CameraScreen camera;
    private int tab;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        LinearLayout shell = Ui.column(this);
        ViewCompat.setOnApplyWindowInsetsListener(shell, (v, insets) -> {
            var bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        String[] names = {"Файлы", "Room", "Камера"};
        for (int i = 0; i < names.length; i++) {
            int index = i;
            buttons[i] = Ui.button(this, names[i], () -> open(index));
            tabs.addView(buttons[i], new LinearLayout.LayoutParams(0, -2, 1));
        }
        shell.addView(tabs, new LinearLayout.LayoutParams(-1, -2));
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(shell);
        open(state == null ? 0 : state.getInt("tab"));
    }

    private void open(int index) {
        if (content != null && tab == index) return;
        if (camera != null) { camera.close(); camera = null; }
        tab = index;
        for (int i = 0; i < buttons.length; i++) buttons[i].setEnabled(i != tab);
        scroll.removeAllViews();
        scroll.scrollTo(0, 0);
        content = Ui.column(this);
        int p = Ui.dp(this, 18);
        content.setPadding(p, p, p, p);
        scroll.addView(content, new ViewGroup.LayoutParams(-1, -2));
        switch (tab) {
            case 0 -> FileScreen.show(content, this);
            case 1 -> new RoomScreen(this, content).show();
            case 2 -> camera = new CameraScreen(this, content, cameraPermission);
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("tab", tab);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        if (camera != null) camera.close();
        super.onDestroy();
    }
}
