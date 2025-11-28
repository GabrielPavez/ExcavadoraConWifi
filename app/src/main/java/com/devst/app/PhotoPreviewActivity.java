package com.devst.app;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotoPreviewActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;
    private ImageView imageViewPreview;
    private ProgressBar progressBar;
    private Button btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_preview);

        imageViewPreview = findViewById(R.id.imageViewPreview);
        progressBar = findViewById(R.id.progressBar);
        btnGuardar = findViewById(R.id.btnGuardar);
        Button btnDescartar = findViewById(R.id.btnDescartar);

        btnDescartar.setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> checkPermissionAndSave());
        btnGuardar.setEnabled(false); // Deshabilitado hasta que la imagen cargue

        String photoUrl = getIntent().getStringExtra("photo_url");
        if (photoUrl != null) {
            loadImageFromUrl(photoUrl);
        }
    }

    private void loadImageFromUrl(String urlString) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);
                Bitmap bitmap = BitmapFactory.decodeStream(connection.getInputStream());

                if (bitmap == null) throw new Exception("El bitmap descargado es nulo");

                handler.post(() -> {
                    progressBar.setVisibility(View.GONE);
                    imageViewPreview.setImageBitmap(bitmap);
                    btnGuardar.setEnabled(true);
                });
            } catch (Exception e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(this, "Error al cargar la foto desde la cámara.", Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void checkPermissionAndSave() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            saveImageToGallery();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
        }
    }

    private void saveImageToGallery() {
        BitmapDrawable drawable = (BitmapDrawable) imageViewPreview.getDrawable();
        if (drawable == null || drawable.getBitmap() == null) {
            Toast.makeText(this, "Error: No hay imagen para guardar.", Toast.LENGTH_SHORT).show();
            return;
        }
        Bitmap bitmap = drawable.getBitmap();

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "Excavadora_" + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
        }

        Uri uri = null;
        try {
            uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new Exception("No se pudo crear el archivo en la galería.");

            try (OutputStream fos = getContentResolver().openOutputStream(uri)) {
                if (fos == null) throw new Exception("No se pudo abrir el stream para escribir el archivo.");
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                Toast.makeText(this, "¡Foto guardada en la galería!", Toast.LENGTH_LONG).show();
                finish();
            } 
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar la foto: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Si hubo un error, se intenta borrar la entrada vacía que se pudo haber creado
            if (uri != null) {
                getContentResolver().delete(uri, null, null);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveImageToGallery();
            } else {
                Toast.makeText(this, "Permiso denegado. No se puede guardar la foto.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}