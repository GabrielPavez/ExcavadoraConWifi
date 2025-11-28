package com.devst.app;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Actividad para controlar las luces LED con botones predefinidos.
 */
public class LedControlActivity extends AppCompatActivity implements View.OnClickListener {

    // Constantes para la comunicación con el ESP32-CAM (Maestro)
    private static final String MASTER_IP = "172.20.10.6";
    private static final int MASTER_PORT = 81;

    private NetworkClient networkClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_led_control);

        networkClient = new NetworkClient();

        // Asigna un único listener a todos los botones para simplificar el código
        findViewById(R.id.btnLedRojo).setOnClickListener(this);
        findViewById(R.id.btnLedVerde).setOnClickListener(this);
        findViewById(R.id.btnLedAzul).setOnClickListener(this);
        findViewById(R.id.btnLedBlanco).setOnClickListener(this);
        findViewById(R.id.btnLedApagar).setOnClickListener(this);
        findViewById(R.id.btnVolverHomeLed).setOnClickListener(this);
    }

    /**
     * Se llama cuando se hace clic en cualquiera de los botones.
     * Determina qué botón fue presionado y envía el comando de color correspondiente.
     */
    @Override
    public void onClick(View v) {
        String comando = "";
        int viewId = v.getId();

        // Construye el comando de color en formato "LED1,R,G,B"
        if (viewId == R.id.btnLedRojo) {
            comando = "LED1,255,0,0";
        } else if (viewId == R.id.btnLedVerde) {
            comando = "LED1,0,255,0";
        } else if (viewId == R.id.btnLedAzul) {
            comando = "LED1,0,0,255";
        } else if (viewId == R.id.btnLedBlanco) {
            comando = "LED1,255,255,255";
        } else if (viewId == R.id.btnLedApagar) {
            comando = "LED1,0,0,0";
        } else if (viewId == R.id.btnVolverHomeLed) {
            finish(); // Cierra esta actividad y vuelve a la anterior
            return;   // Salir para no enviar un comando vacío
        }

        // Envía el comando solo si se ha asignado uno
        if (!comando.isEmpty()) {
            networkClient.enviarComando(MASTER_IP, MASTER_PORT, comando);
        }
    }
}