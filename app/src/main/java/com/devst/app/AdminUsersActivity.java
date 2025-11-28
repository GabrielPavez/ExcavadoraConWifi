package com.devst.app;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminUsersActivity extends AppCompatActivity {

    private static final String TAG = "AdminUsersActivity";
    private ListView lvUsuarios;
    private FirebaseFirestore db;
    private ArrayAdapter<String> adapter;
    private List<String> userEmailList;
    private List<String> userIdList;
    private List<String> userRoleList; // Para guardar los roles
    private String currentUserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        Toolbar toolbar = findViewById(R.id.toolbar_admin);
        lvUsuarios = findViewById(R.id.lvUsuarios);

        db = FirebaseFirestore.getInstance();
        currentUserRole = getIntent().getStringExtra("userRole");

        toolbar.setNavigationOnClickListener(v -> finish());

        lvUsuarios.setOnItemClickListener((parent, view, position, id) -> {
            if ("admin".equals(currentUserRole)) {
                String emailSeleccionado = userEmailList.get(position);
                String userIdSeleccionado = userIdList.get(position);
                String roleSeleccionado = userRoleList.get(position);
                mostrarDialogoDeOpciones(emailSeleccionado, userIdSeleccionado, roleSeleccionado);
            } else {
                Toast.makeText(this, "No tienes permisos para realizar esta acción", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarListaDeUsuarios();
    }

    private void cargarListaDeUsuarios() {
        userEmailList = new ArrayList<>();
        userIdList = new ArrayList<>();
        userRoleList = new ArrayList<>();

        db.collection("usuarios").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            userEmailList.add(document.getString("email"));
                            userIdList.add(document.getId());

                            String role = "usuario"; // Rol por defecto
                            if (document.contains("rol")) {
                                role = document.getString("rol");
                            }
                            userRoleList.add(role);
                        }
                        adapter = new ArrayAdapter<>(this, R.layout.list_item_user, userEmailList);
                        lvUsuarios.setAdapter(adapter);
                    } else {
                        Log.e(TAG, "Error al obtener usuarios: ", task.getException());
                        Toast.makeText(AdminUsersActivity.this, "Error al cargar usuarios.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarDialogoDeOpciones(String email, String userId, String userRole) {
        List<String> opciones = new ArrayList<>();

        if ("admin".equals(userRole)) {
            opciones.add("Quitar Permiso de Administrador");
        } else {
            opciones.add("Hacer Administrador");
        }
        opciones.add("Eliminar Cuenta");
        opciones.add("Cancelar");

        final CharSequence[] items = opciones.toArray(new CharSequence[0]);

        new AlertDialog.Builder(this)
                .setTitle("Acciones para: " + email)
                .setItems(items, (dialog, item) -> {
                    if (items[item].equals("Hacer Administrador")) {
                        mostrarDialogoHacerAdmin(email, userId);
                    } else if (items[item].equals("Quitar Permiso de Administrador")) {
                        mostrarDialogoQuitarAdmin(email, userId);
                    } else if (items[item].equals("Eliminar Cuenta")) {
                        mostrarDialogoEliminar(email, userId);
                    } else if (items[item].equals("Cancelar")) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void mostrarDialogoHacerAdmin(String email, String userId) {
        new AlertDialog.Builder(this)
                .setTitle("Hacer Administrador")
                .setMessage("¿Seguro que deseas hacer administrador a " + email + "?")
                .setPositiveButton("ACEPTAR", (dialog, which) -> {
                    db.collection("usuarios").document(userId).update("rol", "admin")
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, email + " ahora es administrador", Toast.LENGTH_SHORT).show();
                                cargarListaDeUsuarios(); // Recarga la lista para reflejar el cambio
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al actualizar el rol", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error al hacer admin", e);
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoQuitarAdmin(String email, String userId) {
        new AlertDialog.Builder(this)
                .setTitle("Quitar Permiso de Administrador")
                .setMessage("¿Seguro que deseas quitarle los permisos de administrador a " + email + "?")
                .setPositiveButton("ACEPTAR", (dialog, which) -> {
                    // Actualiza el rol a "usuario"
                    db.collection("usuarios").document(userId).update("rol", "usuario")
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, email + " ahora es un usuario estándar", Toast.LENGTH_SHORT).show();
                                cargarListaDeUsuarios(); // Recarga la lista
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al actualizar el rol", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error al quitar admin", e);
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }


    private void mostrarDialogoEliminar(String email, String userId) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Cuenta")
                .setMessage("¿Seguro que deseas eliminar a " + email + " de la base de datos de Firestore?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("ELIMINAR", (dialog, which) -> {
                    // Elimina el documento del usuario en Firestore
                    db.collection("usuarios").document(userId).delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Usuario eliminado de Firestore", Toast.LENGTH_SHORT).show();
                                cargarListaDeUsuarios(); // Recarga la lista
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al eliminar usuario", Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error al eliminar de Firestore", e);
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
