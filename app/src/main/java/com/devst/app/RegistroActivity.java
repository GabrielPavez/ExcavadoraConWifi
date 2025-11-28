package com.devst.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

// Actividad para registrar nuevos usuarios.
public class RegistroActivity extends AppCompatActivity {

    // Vistas y cliente de Firebase
    private EditText etEmailRegistro, etPasswordRegistro;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private static final String TAG = "RegistroActivity";

    // Se ejecuta al crear la actividad e inicializa las vistas.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etEmailRegistro = findViewById(R.id.etEmailRegistro);
        etPasswordRegistro = findViewById(R.id.etPasswordRegistro);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        TextView tvVolverLogin = findViewById(R.id.tvVolverLogin);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Configura los botones de registrar y volver.
        btnRegistrar.setOnClickListener(v -> registrarUsuario());

        tvVolverLogin.setOnClickListener(v -> {
            finish(); // Cierra esta actividad y vuelve al Login
        });
    }

    // Valida los datos y los inserta en la base de datos.
    private void registrarUsuario() {
        String email = etEmailRegistro.getText().toString().trim();
        String password = etPasswordRegistro.getText().toString().trim();

        // Validaciones de los campos.
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailRegistro.setError("Correo inválido");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPasswordRegistro.setError("Mínimo 6 caracteres");
            return;
        }

        // Intenta registrar al usuario en Firebase.
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // El usuario se ha registrado correctamente en Firebase Authentication.
                        // Ahora, guardamos la información adicional en Cloud Firestore.
                        String userId = mAuth.getCurrentUser().getUid();

                        Map<String, Object> userInfo = new HashMap<>();
                        userInfo.put("email", email);

                        db.collection("usuarios").document(userId).set(userInfo)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(RegistroActivity.this, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show();
                                    finish(); // Vuelve al Login
                                })
                                .addOnFailureListener(e -> {
                                    // Si falla el guardado en la base de datos, lo registramos en Logcat.
                                    Log.e(TAG, "Error al guardar datos en Firestore", e);
                                    Toast.makeText(RegistroActivity.this, "Error al guardar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });

                    } else {
                        // Si el registro falla, muestra un mensaje al usuario.
                        Toast.makeText(RegistroActivity.this, "Error al registrar: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}