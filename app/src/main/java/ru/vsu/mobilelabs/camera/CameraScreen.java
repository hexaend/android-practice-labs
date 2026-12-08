package ru.vsu.mobilelabs.camera;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import ru.vsu.mobilelabs.Ui;

public final class CameraScreen {
    private final ComponentActivity host;
    private final PreviewView view;
    private final TextView status;
    private final Button shoot;
    private final Button permission;
    private final ImageView photo;
    private ProcessCameraProvider provider;
    private Preview preview;
    private ImageCapture capture;
    private boolean closed;

    public CameraScreen(ComponentActivity host, LinearLayout root, ActivityResultLauncher<String> requestPermission) {
        this.host = host;
        Ui.title(root, "Камера", "Сделайте снимок. JPEG сохраняется внутри приложения.");
        status = Ui.text(host, "", 15);
        permission = Ui.button(host, "Разрешить доступ к камере", () -> requestPermission.launch(Manifest.permission.CAMERA));
        Ui.add(root, permission, 8);
        Ui.add(root, status, 8);
        view = new PreviewView(host);
        view.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        view.setScaleType(PreviewView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams frame = new LinearLayout.LayoutParams(-1, Ui.dp(host, 290));
        frame.topMargin = Ui.dp(host, 10);
        root.addView(view, frame);
        shoot = Ui.button(host, "Сделать снимок", this::takePhoto);
        shoot.setEnabled(false);
        Ui.add(root, shoot, 6);
        photo = new ImageView(host);
        photo.setAdjustViewBounds(true);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        photo.setMaxHeight(Ui.dp(host, 340));
        photo.setContentDescription("Последний снимок");
        Ui.add(root, photo, 6);
        File existing = latest(host);
        if (existing != null) display(existing);
        onPermissionResult(ContextCompat.checkSelfPermission(host, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED);
    }

    public void onPermissionResult(boolean allowed) {
        if (closed) return;
        permission.setVisibility(allowed ? android.view.View.GONE : android.view.View.VISIBLE);
        view.setVisibility(allowed ? android.view.View.VISIBLE : android.view.View.GONE);
        if (allowed) startCamera();
        else status.setText("Для предпросмотра нужен доступ к камере. При повторном отказе разрешите его в настройках Android.");
    }

    private void startCamera() {
        status.setText("Открываю камеру…");
        var future = ProcessCameraProvider.getInstance(host);
        future.addListener(() -> {
            if (closed) return;
            try {
                provider = future.get();
                CameraSelector selector = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                        ? CameraSelector.DEFAULT_BACK_CAMERA : CameraSelector.DEFAULT_FRONT_CAMERA;
                preview = new Preview.Builder().build();
                preview.setSurfaceProvider(view.getSurfaceProvider());
                capture = new ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build();
                provider.bindToLifecycle(host, selector, preview, capture);
                shoot.setEnabled(true);
                status.setText("Камера готова.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                status.setText("Открытие камеры прервано.");
            } catch (ExecutionException | androidx.camera.core.CameraInfoUnavailableException | RuntimeException e) {
                android.util.Log.e("CameraScreen", "Camera initialization failed", e);
                status.setText("Камера недоступна на этом устройстве.");
            }
        }, ContextCompat.getMainExecutor(host));
    }

    private void takePhoto() {
        if (capture == null || closed) return;
        File directory = new File(host.getFilesDir(), "photos");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            status.setText("Не удалось создать папку для фото.");
            return;
        }
        File target;
        try { target = File.createTempFile("shot-", ".jpg", directory); }
        catch (IOException e) { status.setText("Не удалось открыть файл для записи."); return; }
        if (view.getDisplay() != null) capture.setTargetRotation(view.getDisplay().getRotation());
        shoot.setEnabled(false);
        status.setText("Сохраняю снимок…");
        var options = new ImageCapture.OutputFileOptions.Builder(target).build();
        capture.takePicture(options, ContextCompat.getMainExecutor(host), new ImageCapture.OnImageSavedCallback() {
            @Override public void onImageSaved(ImageCapture.OutputFileResults result) {
                if (closed) return;
                display(target);
                status.setText("Снимок сохранён · " + (target.length() / 1024) + " КБ");
                shoot.setEnabled(true);
            }
            @Override public void onError(ImageCaptureException e) {
                if (!target.delete()) android.util.Log.w("CameraScreen", "Could not remove incomplete JPEG");
                if (closed) return;
                status.setText("Не удалось сделать снимок.");
                shoot.setEnabled(true);
            }
        });
    }

    private static File latest(Context c) {
        File[] files = new File(c.getFilesDir(), "photos").listFiles(f -> f.getName().endsWith(".jpg") && f.length() > 0);
        if (files == null || files.length == 0) return null;
        File last = files[0];
        for (File f : files) if (f.lastModified() > last.lastModified()) last = f;
        return last;
    }

    private void display(File file) {
        var size = new BitmapFactory.Options();
        size.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), size);
        var options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.max(size.outWidth, size.outHeight) / options.inSampleSize > 1440) options.inSampleSize *= 2;
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), options);
        if (bitmap == null) return;
        try {
            ExifInterface exif = new ExifInterface(file.getPath());
            int degrees = switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_ROTATE_90 -> 90;
                case ExifInterface.ORIENTATION_ROTATE_180 -> 180;
                case ExifInterface.ORIENTATION_ROTATE_270 -> 270;
                default -> 0;
            };
            if (degrees != 0) {
                Matrix rotation = new Matrix();
                rotation.postRotate(degrees);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), rotation, true);
            }
        } catch (IOException ignored) { /* Preview remains usable even without EXIF. */ }
        photo.setImageBitmap(bitmap);
    }

    public void close() {
        closed = true;
        if (provider != null && preview != null && capture != null) provider.unbind(preview, capture);
    }
}
