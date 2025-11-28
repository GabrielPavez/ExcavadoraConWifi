package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

// Actividad para que el usuario reporte un error por correo.
public class ReportErrorActivity extends AppCompatActivity {

    // Correo del admin y vistas (campos de texto).
    private static final String ADMIN_EMAIL = "gabrielpavez278@gmail.com";
    private Toolbar toolbar;
    private EditText etUserEmail;
    private EditText etErrorDescription;
    private Button btnSendError;

    private String emailUsuarioLogueado = "";

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_error);

        toolbar = findViewById(R.id.toolbar_report);
        etUserEmail = findViewById(R.id.etUserEmail);
        etErrorDescription = findViewById(R.id.etErrorDescription);
        btnSendError = findViewById(R.id.btnSendError);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Pre-llena el correo del usuario si lo recibió del Home.
        emailUsuarioLogueado = getIntent().getStringExtra("email_usuario");
        if (emailUsuarioLogueado != null && !emailUsuarioLogueado.isEmpty()) {
            etUserEmail.setText(emailUsuarioLogueado);
        }

        // Configura el botón de enviar.
        btnSendError.setOnClickListener(v -> {
            enviarReportePorEmail();
        });
    }

    // Valida los campos y crea un Intent de correo.
    private void enviarReportePorEmail() {
        String userEmail = etUserEmail.getText().toString().trim();
        String description = etErrorDescription.getText().toString().trim();

        if (TextUtils.isEmpty(description)) {
            etErrorDescription.setError("Debes describir el error");
            return;
        }

        // Crea el cuerpo del correo.
        String body = "Reporte de Error:\n" +
                "--------------------------\n" +
                "Usuario que reporta: " + userEmail + "\n" +
                "--------------------------\n\n" +
                "Descripción del problema:\n" +
                description;

        // Abre la app de email (Gmail, etc.) con los datos listos.
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{ADMIN_EMAIL});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Reporte de Error - App Excavadora");
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Enviar correo usando..."));
            finish();
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No hay ninguna aplicación de correo instalada.", Toast.LENGTH_SHORT).show();
        }
    }
}