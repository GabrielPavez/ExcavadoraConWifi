package com.devst.app;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

// Actividad que muestra el progreso de las misiones.
public class MisionesActivity extends AppCompatActivity {

    // Referencias a todas las barras de progreso y textos.
    private ProgressBar progressBarGeneral;
    private ProgressBar progressBarMision1, progressBarMision2, progressBarMision3;
    private ProgressBar progressBarMision4, progressBarMision5, progressBarMision6;

    private TextView tvProgresoGeneral, tvMisionesCompletadas;
    private TextView tvProgresoMision1, tvProgresoMision2, tvProgresoMision3;
    private TextView tvProgresoMision4, tvProgresoMision5, tvProgresoMision6;
    private TextView tvProgresoTextoMision1, tvProgresoTextoMision2, tvProgresoTextoMision3;
    private TextView tvProgresoTextoMision4, tvProgresoTextoMision5, tvProgresoTextoMision6;

    // Manager de misiones y array para los datos.
    private MissionManager missionManager;
    private Mision[] misiones;

    // Clase interna simple para guardar el estado de una misión.
    private static class Mision {
        int progreso;
        int maximo;
        boolean completada;

        Mision(int progreso, int maximo) {
            this.progreso = progreso;
            this.maximo = maximo;
            this.completada = progreso >= maximo;
        }

        int getPorcentaje() {
            if (maximo == 0) return 0;
            return (int) ((progreso * 100.0) / maximo);
        }
    }

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_misiones);

        // Configura la barra de herramientas (Toolbar).
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        missionManager = new MissionManager(this);
        inicializarVistas();
    }

    // Se ejecuta cada vez que se muestra la actividad.
    @Override
    protected void onResume() {
        super.onResume();
        // Recarga los datos y actualiza la UI.
        cargarDatosMisiones();
        actualizarProgreso();
    }

    // Lee los datos guardados (SharedPreferences) y crea la lista de misiones.
    private void cargarDatosMisiones() {
        int pLogin = missionManager.getLoginCount();
        int pCamera = missionManager.getCameraCount();
        int pExcavator = missionManager.getExcavatorCount();
        int pDays = missionManager.getConsecutiveDays();
        int pLed = missionManager.getLedCount();
        int pProfile = missionManager.getProfileCount();

        // Crea el array de misiones con los datos reales.
        misiones = new Mision[]{
                new Mision(pLogin, 1),      // Misión 1: Iniciar sesión
                new Mision(pCamera, 5),     // Misión 2: Ver cámara 5 veces
                new Mision(pExcavator, 10), // Misión 3: Controlar excavadora 10 veces
                new Mision(pDays, 7),       // Misión 4: Días consecutivos 7
                new Mision(pLed, 20),       // Misión 5: Control LED 20 veces
                new Mision(pProfile, 1)     // Misión 6: Completar perfil (0/1)
        };
    }

    // Conecta todas las variables con sus IDs del layout.
    private void inicializarVistas() {
        progressBarGeneral = findViewById(R.id.progressBarGeneral);
        tvProgresoGeneral = findViewById(R.id.tvProgresoGeneral);
        tvMisionesCompletadas = findViewById(R.id.tvMisionesCompletadas);

        progressBarMision1 = findViewById(R.id.progressBarMision1);
        progressBarMision2 = findViewById(R.id.progressBarMision2);
        progressBarMision3 = findViewById(R.id.progressBarMision3);
        progressBarMision4 = findViewById(R.id.progressBarMision4);
        progressBarMision5 = findViewById(R.id.progressBarMision5);
        progressBarMision6 = findViewById(R.id.progressBarMision6);

        tvProgresoMision1 = findViewById(R.id.tvProgresoMision1);
        tvProgresoMision2 = findViewById(R.id.tvProgresoMision2);
        tvProgresoMision3 = findViewById(R.id.tvProgresoMision3);
        tvProgresoMision4 = findViewById(R.id.tvProgresoMision4);
        tvProgresoMision5 = findViewById(R.id.tvProgresoMision5);
        tvProgresoMision6 = findViewById(R.id.tvProgresoMision6);

        tvProgresoTextoMision1 = findViewById(R.id.tvProgresoTextoMision1);
        tvProgresoTextoMision2 = findViewById(R.id.tvProgresoTextoMision2);
        tvProgresoTextoMision3 = findViewById(R.id.tvProgresoTextoMision3);
        tvProgresoTextoMision4 = findViewById(R.id.tvProgresoTextoMision4);
        tvProgresoTextoMision5 = findViewById(R.id.tvProgresoTextoMision5);
        tvProgresoTextoMision6 = findViewById(R.id.tvProgresoTextoMision6);
    }

    // Calcula el progreso general y llama a actualizar cada misión individual.
    private void actualizarProgreso() {
        if (misiones == null) {
            cargarDatosMisiones();
        }

        // Actualiza cada fila de misión.
        actualizarMision(0, progressBarMision1, tvProgresoMision1, tvProgresoTextoMision1);
        actualizarMision(1, progressBarMision2, tvProgresoMision2, tvProgresoTextoMision2);
        actualizarMision(2, progressBarMision3, tvProgresoMision3, tvProgresoTextoMision3);
        actualizarMision(3, progressBarMision4, tvProgresoMision4, tvProgresoTextoMision4);
        actualizarMision(4, progressBarMision5, tvProgresoMision5, tvProgresoTextoMision5);
        actualizarMision(5, progressBarMision6, tvProgresoMision6, tvProgresoTextoMision6);

        // Lógica para la barra de progreso general.
        int totalCompletadas = 0;
        int totalMisiones = misiones.length;
        int sumaPorcentajes = 0;

        for (Mision mision : misiones) {
            if (mision.completada) {
                totalCompletadas++;
            }
            sumaPorcentajes += mision.getPorcentaje();
        }

        int porcentajeGeneral = (totalMisiones > 0) ? (sumaPorcentajes / totalMisiones) : 0;
        progressBarGeneral.setProgress(porcentajeGeneral);
        tvProgresoGeneral.setText(porcentajeGeneral + "%");
        tvMisionesCompletadas.setText(totalCompletadas + " de " + totalMisiones + " misiones completadas");
    }

    // Actualiza una fila de misión (barra, porcentaje y texto de conteo).
    private void actualizarMision(int indice, ProgressBar progressBar, TextView tvProgresoPorcentaje, TextView tvProgresoTexto) {
        Mision mision = misiones[indice];
        int porcentaje = mision.getPorcentaje();

        progressBar.setProgress(porcentaje);
        tvProgresoPorcentaje.setText(porcentaje + "%");

        // Lógica para poner el texto de conteo (ej. "3 de 5 veces").
        String textoProgreso = "";
        switch (indice) {
            case 0: textoProgreso = mision.completada ? "Completado" : "Pendiente"; break;
            case 1: textoProgreso = mision.progreso + " de 5 veces"; break;
            case 2: textoProgreso = mision.progreso + " de 10 usos"; break;
            case 3: textoProgreso = mision.progreso + " de 7 días"; break;
            case 4: textoProgreso = mision.progreso + " de 20 usos"; break;
            case 5: textoProgreso = mision.completada ? "Completado" : "Pendiente"; break;
        }
        tvProgresoTexto.setText(textoProgreso);

        // Cambia el color del texto del porcentaje.
        if (mision.completada) {
            tvProgresoPorcentaje.setTextColor(getResources().getColor(R.color.tile_green, getTheme()));
        } else if (porcentaje > 0) {
            tvProgresoPorcentaje.setTextColor(getResources().getColor(R.color.brand_primary, getTheme()));
        } else {
            tvProgresoPorcentaje.setTextColor(getResources().getColor(R.color.text_dim, getTheme()));
        }
    }
}