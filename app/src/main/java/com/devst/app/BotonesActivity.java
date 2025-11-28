package com.devst.app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Actividad principal para el control de la retroexcavadora.
 * Asigna comandos de "presionar" y "soltar" a cada botón de la interfaz.
 */
public class BotonesActivity extends AppCompatActivity {

    // Constantes para la comunicación con el ESP32-CAM (Maestro)
    private static final String MASTER_IP = "172.20.10.6";
    private static final int MASTER_PORT = 81;

    // Cliente de red para enviar los comandos
    private NetworkClient networkClient;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_botones);

        networkClient = new NetworkClient();

        // --- Configuración de Botones ---
        // El botón de volver simplemente cierra esta actividad
        findViewById(R.id.btnVolverHomeBotones).setOnClickListener(v -> finish());

        // --- Lógica de la Cruceta ---
        // Arriba/Abajo: Controlan el avance y retroceso de los motores
        configurarBoton(R.id.btnAdelante, "MOTOR_FWD", "MOTOR_STOP");
        configurarBoton(R.id.btnAtras, "MOTOR_REV", "MOTOR_STOP");

        // Izquierda/Derecha: Controlan el giro del servo de la base
        configurarBoton(R.id.btnIzquierda, "BASE_LEFT", "BASE_CENTER");
        configurarBoton(R.id.btnDerecha, "BASE_RIGHT", "BASE_CENTER");

        // --- Botones de Servos (Brazo y Pala) ---
        configurarBoton(R.id.btnBrazoArriba, "BRAZO_UP", "BRAZO_STOP");
        configurarBoton(R.id.btnBrazoAbajo, "BRAZO_DOWN", "BRAZO_STOP");
        configurarBoton(R.id.btnPalaAbrir, "PALA_OPEN", "ART_STOP");
        configurarBoton(R.id.btnPalaCerrar, "PALA_CLOSE", "ART_STOP");
    }

    /**
     * Configura un listener que envía un comando al PRESIONAR un botón
     * y otro comando diferente al SOLTARLO.
     * @param buttonId El ID del botón en el layout.
     * @param comandoPresionar El comando a enviar cuando se presiona.
     * @param comandoSoltar El comando a enviar cuando se suelta.
     */
    @SuppressLint("ClickableViewAccessibility")
    private void configurarBoton(int buttonId, String comandoPresionar, String comandoSoltar) {
        Button boton = findViewById(buttonId);
        boton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    enviarComando(comandoPresionar);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: // Se activa si el dedo se desliza fuera del botón
                    enviarComando(comandoSoltar);
                    break;
            }
            return false; // Permite que el sistema maneje otros eventos del botón
        });
    }

    /**
     * Envía un comando al ESP32-CAM a través del NetworkClient.
     * @param comando El texto del comando a enviar (ej. "MOTOR_FWD").
     */
    private void enviarComando(String comando) {
        networkClient.enviarComando(MASTER_IP, MASTER_PORT, comando);
    }
}