package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private String emailUsuario = "";
    private String sessionId = "";
    private String userRole = "";
    private MissionManager missionManager;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = FirebaseFirestore.getInstance();
        missionManager = new MissionManager(this);

        View btnPerfil = findViewById(R.id.btnPerfil);
        View btnBotones = findViewById(R.id.btnBotones);
        View btnControlWifi = findViewById(R.id.btnControlWifi);
        View btnLed = findViewById(R.id.btnLed);
        View btnCamara = findViewById(R.id.btnCamara);
        View btnMisiones = findViewById(R.id.btnMisiones);
        View btnAdminUsers = findViewById(R.id.btnAdminUsers);
        View btnReportError = findViewById(R.id.btnReportError);

        emailUsuario = getIntent().getStringExtra("email_usuario");
        sessionId = getIntent().getStringExtra("sessionId");
        userRole = getIntent().getStringExtra("userRole");
        if (emailUsuario == null) {
            emailUsuario = "";
        }

        // --- Listeners ---

        btnPerfil.setOnClickListener(v -> {
            registrarAccion("click_perfil");
            Intent i = new Intent(HomeActivity.this, PerfilActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
        });

        btnBotones.setOnClickListener(v -> {
            registrarAccion("click_botones");
            missionManager.incrementExcavatorUse();
            Intent i = new Intent(HomeActivity.this, BotonesActivity.class);
            startActivity(i);
        });

        btnControlWifi.setOnClickListener(v -> {
            registrarAccion("click_control_wifi");
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        });

        btnLed.setOnClickListener(v -> {
            registrarAccion("click_led");
            missionManager.incrementLedControlUse();
            Intent i = new Intent(HomeActivity.this, LedControlActivity.class);
            startActivity(i);
        });

        btnCamara.setOnClickListener(v -> {
            registrarAccion("click_camara");
            missionManager.incrementCameraView();
            Intent i = new Intent(HomeActivity.this, CameraActivity.class);
            startActivity(i);
        });

        btnMisiones.setOnClickListener(v -> {
            registrarAccion("click_misiones");
            Intent i = new Intent(HomeActivity.this, MisionesActivity.class);
            startActivity(i);
        });

        btnAdminUsers.setOnClickListener(v -> {
            registrarAccion("click_admin_users");
            Intent i = new Intent(HomeActivity.this, AdminUsersActivity.class);
            i.putExtra("userRole", userRole); // <-- Pasamos el rol
            startActivity(i);
        });

        btnReportError.setOnClickListener(v -> {
            registrarAccion("click_report_error");
            Intent i = new Intent(HomeActivity.this, ReportErrorActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
        });
    }

    private void registrarAccion(String nombreAccion) {
        if (sessionId != null && !sessionId.isEmpty()) {
            Map<String, Object> accion = new HashMap<>();
            accion.put("nombre", nombreAccion);
            accion.put("timestamp", new Date());
            db.collection("sesiones").document(sessionId).collection("acciones").add(accion);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_perfil) {
            registrarAccion("click_perfil_menu");
            Intent i = new Intent(this, PerfilActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
            return true;
        } else if (id == R.id.action_web) {
            registrarAccion("click_web_menu");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com")));
            return true;
        } else if (id == R.id.action_salir) {
            cerrarSesion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cerrarSesion() {
        if (sessionId != null && !sessionId.isEmpty()) {
            db.collection("sesiones").document(sessionId).update("hora_fin", new Date());
        }
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
    }
}
