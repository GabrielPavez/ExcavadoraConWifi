package com.devst.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

// Actividad principal, maneja el inicio de sesión del usuario.
public class LoginActivity extends AppCompatActivity {

    // Vistas (campos de texto y botón)
    private EditText edtEmail, edtPass;
    private Button btnLogin;

    // Helpers para la base de datos y misiones
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private MissionManager missionManager;

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializa las vistas y helpers.
        edtEmail = findViewById(R.id.edtEmail);
        edtPass  = findViewById(R.id.edtPass);
        btnLogin = findViewById(R.id.btnLogin);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        missionManager = new MissionManager(this); // Inicializar

        // Configura los clics de los botones (Login, Crear Cuenta, etc).
        btnLogin.setOnClickListener(v -> intentoInicioSesion());
        findViewById(R.id.tvRecuperarpass).setOnClickListener(v ->
                Toast.makeText(this, "Función pendiente: recuperar contraseña", Toast.LENGTH_SHORT).show());

        findViewById(R.id.tvCrear).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    // Valida los datos y verifica al usuario.
    private void intentoInicioSesion() {
        String email = edtEmail.getText().toString().trim();
        String pass  = edtPass.getText().toString();

        // Validaciones básicas de los campos.
        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Ingresa tu correo");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Correo inválido");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            edtPass.setError("Ingresa tu contraseña");
            return;
        }

        // Verifica las credenciales en Firebase.
        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();

                        // Obtener el rol del usuario desde Firestore
                        db.collection("usuarios").document(userId).get()
                                .addOnCompleteListener(userTask -> {
                                    if (userTask.isSuccessful()) {
                                        DocumentSnapshot userDoc = userTask.getResult();
                                        String userRole = "usuario"; // Rol por defecto
                                        if (userDoc.exists() && userDoc.contains("rol")) {
                                            userRole = userDoc.getString("rol");
                                        }

                                        // Crear un nuevo documento de sesión
                                        Map<String, Object> sessionData = new HashMap<>();
                                        sessionData.put("userId", userId);
                                        sessionData.put("email", email);
                                        sessionData.put("hora_inicio", new Date());

                                        final String finalUserRole = userRole;
                                        db.collection("sesiones").add(sessionData)
                                                .addOnSuccessListener(documentReference -> {
                                                    String sessionId = documentReference.getId();
                                                    Toast.makeText(LoginActivity.this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();

                                                    // Actualiza las misiones de Login y Días Consecutivos.
                                                    missionManager.handleLogin();

                                                    // Inicia la siguiente actividad (Home).
                                                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                                    intent.putExtra("email_usuario", email);
                                                    intent.putExtra("sessionId", sessionId);
                                                    intent.putExtra("userRole", finalUserRole); // <-- Pasamos el rol
                                                    startActivity(intent);
                                                    finish();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(LoginActivity.this, "Error al crear la sesión", Toast.LENGTH_SHORT).show();
                                                });
                                    } else {
                                        Toast.makeText(LoginActivity.this, "Error al obtener datos del usuario", Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
