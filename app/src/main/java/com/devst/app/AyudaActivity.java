package com.devst.app;

import android.os.Bundle;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

// Actividad simple que muestra una pantalla de ayuda.
public class AyudaActivity extends AppCompatActivity {

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ayuda);

        Button btnVolverHome = findViewById(R.id.btnVolverHome);
        Toolbar toolbar = findViewById(R.id.toolbar_ayuda);

        // Configura la barra de herramientas (Toolbar) y el botón de volver.
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        btnVolverHome.setOnClickListener(v -> {
            finish();
        });
    }

    // Maneja el clic en la flecha de "atrás" de la Toolbar.
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}