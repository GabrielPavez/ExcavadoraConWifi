package com.devst.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvEmailPerfil;
    private EditText etCurrentPassword, etNewPassword;
    private Button btnChangePassword, btnEliminarCuenta, btnVolverPerfil;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private MissionManager missionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // Inicializar Vistas
        tvEmailPerfil = findViewById(R.id.tvEmailPerfil);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnEliminarCuenta = findViewById(R.id.btnEliminarCuenta);
        btnVolverPerfil = findViewById(R.id.btnVolverPerfil);

        // Inicializar Firebase y MissionManager
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        missionManager = new MissionManager(this);

        if (currentUser != null) {
            tvEmailPerfil.setText(currentUser.getEmail());
        } else {
            tvEmailPerfil.setText("Email no disponible");
            btnChangePassword.setEnabled(false);
            btnEliminarCuenta.setEnabled(false);
        }

        // Configura los botones
        btnVolverPerfil.setOnClickListener(v -> finish());
        btnChangePassword.setOnClickListener(v -> cambiarContraseña());
        btnEliminarCuenta.setOnClickListener(v -> mostrarDialogoDeConfirmacion());
    }

    private void cambiarContraseña() {
        String currentPass = etCurrentPassword.getText().toString().trim();
        String newPass = etNewPassword.getText().toString().trim();

        if (TextUtils.isEmpty(currentPass)) {
            etCurrentPassword.setError("Ingresa tu contraseña actual");
            return;
        }

        if (TextUtils.isEmpty(newPass) || newPass.length() < 6) {
            etNewPassword.setError("La nueva contraseña debe tener al menos 6 caracteres");
            return;
        }

        // Re-autenticar al usuario para seguridad
        AuthCredential credential = EmailAuthProvider.getCredential(currentUser.getEmail(), currentPass);

        currentUser.reauthenticate(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Si la re-autenticación es exitosa, actualiza la contraseña
                        currentUser.updatePassword(newPass)
                                .addOnCompleteListener(updateTask -> {
                                    if (updateTask.isSuccessful()) {
                                        missionManager.completeProfileMission();
                                        Toast.makeText(PerfilActivity.this, "Contraseña actualizada. ¡Misión completada!", Toast.LENGTH_SHORT).show();
                                        etCurrentPassword.setText("");
                                        etNewPassword.setText("");
                                    } else {
                                        Toast.makeText(PerfilActivity.this, "Error al actualizar la contraseña.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        etCurrentPassword.setError("Contraseña actual incorrecta");
                    }
                });
    }

    private void mostrarDialogoDeConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Cuenta")
                .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("ELIMINAR", (dialog, which) -> eliminarLaCuenta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarLaCuenta() {
        if (currentUser != null) {
            currentUser.delete()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(PerfilActivity.this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();
                            Intent i = new Intent(PerfilActivity.this, LoginActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        } else {
                            Toast.makeText(PerfilActivity.this, "Error al eliminar la cuenta", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}
