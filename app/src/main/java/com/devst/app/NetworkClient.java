package com.devst.app;

import android.util.Log;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Clase Helper para manejar el envío de comandos por red (HTTP).
public class NetworkClient {

    private static final String TAG = "NetworkClient";
    // Ejecuta la red en un hilo separado para no bloquear la UI.
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    /**
     * Envía un comando al servidor maestro vía HTTP GET.
     * @param ip La IP del ESP32-CAM
     * @param port El puerto del servidor HTTP (debe ser 81)
     * @param comando El comando de texto (ej. "MOTOR_FWD")
     */
    public void enviarComando(String ip, int port, String comando) {
        executorService.submit(() -> {
            HttpURLConnection urlConnection = null;
            try {
                // El comando se pasa como un parámetro 'c' en la URL.
                String encodedComando = URLEncoder.encode(comando, "UTF-8");
                URL url = new URL("http://" + ip + ":" + port + "/cmd?c=" + encodedComando);
                
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setConnectTimeout(500); // 500ms timeout
                urlConnection.setReadTimeout(500);

                int responseCode = urlConnection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Log.d(TAG, "Comando enviado: " + comando);
                } else {
                    Log.e(TAG, "Error al enviar comando. Código de respuesta: " + responseCode);
                }

            } catch (Exception e) {
                Log.e(TAG, "Error al enviar comando con HTTP: " + e.getMessage());
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        });
    }
}
