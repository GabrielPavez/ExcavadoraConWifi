package com.devst.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Actividad para tomar una foto bajo demanda.
 * Ya NO muestra el streaming de video para liberar recursos.
 */
public class CameraActivity extends AppCompatActivity {

    // Constantes para la comunicación con el ESP32-CAM (Maestro)
    private static final String MASTER_IP = "172.20.10.6";
    private static final int MASTER_PORT = 81;
    private static final String CAPTURE_URL = "http://" + MASTER_IP + ":" + MASTER_PORT + "/capture";

    private View flashView; // Vista para simular el efecto de flash

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        flashView = findViewById(R.id.flashView);
        Button btnVolver = findViewById(R.id.btnVolverCamera);
        ImageButton btnTomarFoto = findViewById(R.id.btnTomarFoto);

        // --- Configuración de Botones ---
        btnVolver.setOnClickListener(v -> finish());
        btnTomarFoto.setOnClickListener(v -> tomarFoto());
    }

    /**
     * Inicia el proceso de captura de foto.
     */
    private void tomarFoto() {
        simularFlash();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(CameraActivity.this, PhotoPreviewActivity.class);
            intent.putExtra("photo_url", CAPTURE_URL);
            startActivity(intent);
        }, 150);
    }

    /**
     * Anima la vista 'flashView' para simular el flash de una cámara.
     */
    private void simularFlash() {
        flashView.setVisibility(View.VISIBLE);
        flashView.animate()
            .alpha(1f)
            .setDuration(80)
            .setListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    flashView.animate().alpha(0f).setDuration(120)
                        .setListener(new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                flashView.setVisibility(View.GONE);
                            }
                        });
                }
            });
    }
}