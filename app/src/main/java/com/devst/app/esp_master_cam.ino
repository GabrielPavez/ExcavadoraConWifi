/**
 * Código para el ESP32-CAM, que actúa como el cerebro (Maestro) del proyecto.
 * 1. Sirve un streaming de video en /stream.
 * 2. Sirve una foto estática en /capture.
 * 3. Recibe todos los comandos de la app en /cmd y los reenvía (enruta) al ESP esclavo correspondiente.
 */

#include "esp_camera.h"
#include <WiFi.h>
#include "esp_http_server.h"
#include <HTTPClient.h>

// --- Configuración de Red ---
const char* ssid = "iPhone de Gabriel";
const char* password = "Mish0119";

// --- IPs de los ESP Esclavos ---
String ip_movimiento = "172.20.10.7"; // IP del ESP de motores y servos
String ip_luces      = "172.20.10.8"; // IP del ESP de luces

// --- Configuración de Pines ---
#define FLASH_GPIO_NUM 4
#define PWDN_GPIO_NUM  32
#define RESET_GPIO_NUM -1
#define XCLK_GPIO_NUM  0
#define SIOD_GPIO_NUM  26
#define SIOC_GPIO_NUM  27
#define Y9_GPIO_NUM    35
#define Y8_GPIO_NUM    34
#define Y7_GPIO_NUM    39
#define Y6_GPIO_NUM    36
#define Y5_GPIO_NUM    21
#define Y4_GPIO_NUM    19
#define Y3_GPIO_NUM    18
#define Y2_GPIO_NUM    5
#define VSYNC_GPIO_NUM 25
#define HREF_GPIO_NUM  23
#define PCLK_GPIO_NUM  22

// --- Variables Globales ---
httpd_handle_t server_httpd = NULL;

// Prototipos de las funciones de manejo de peticiones
static esp_err_t command_handler(httpd_req_t *req);
static esp_err_t stream_handler(httpd_req_t *req);
static esp_err_t capture_handler(httpd_req_t *req);

/**
 * Envía un comando a una IP específica usando HTTP GET.
 */
void enviarComando(String ip, String comando) {
  HTTPClient http;
  String url = "http://" + ip + "/cmd?c=" + comando;
  if (http.begin(url)) {
    http.setTimeout(250); // Timeout corto para no bloquear
    http.GET();
    http.end();
  }
}

/**
 * Manejador para la ruta /cmd.
 * Lee el comando y lo reenvía al ESP correcto.
 */
static esp_err_t command_handler(httpd_req_t *req) {
    char buf[128];
    if (httpd_req_get_url_query_str(req, buf, sizeof(buf)) == ESP_OK) {
        char param[64];
        if (httpd_query_key_value(buf, "c", param, sizeof(param)) == ESP_OK) {
            String command = String(param);

            // Lógica de Enrutamiento
            if (command.startsWith("LED")) {
                enviarComando(ip_luces, command);
            } else { // El resto de comandos son para movimiento
                enviarComando(ip_movimiento, command);
            }
        }
    }
    httpd_resp_send(req, "OK", HTTPD_RESP_USE_STRLEN);
    return ESP_OK;
}

/**
 * Manejador para la ruta /capture.
 * Captura una sola imagen de alta calidad, la sirve como respuesta, y la libera.
 */
static esp_err_t capture_handler(httpd_req_t *req){
    camera_fb_t * fb = NULL;
    esp_err_t res = ESP_OK;
    
    digitalWrite(FLASH_GPIO_NUM, HIGH);
    delay(80);
    fb = esp_camera_fb_get();
    digitalWrite(FLASH_GPIO_NUM, LOW);
    
    if (!fb) {
        httpd_resp_send_500(req);
        return ESP_FAIL;
    }

    httpd_resp_set_type(req, "image/jpeg");
    httpd_resp_set_hdr(req, "Content-Disposition", "inline; filename=capture.jpg");
    
    size_t out_len;
    uint8_t * out_buf;
    if(fb->format == PIXFORMAT_JPEG){ // Usar directamente si ya es JPEG
        out_len = fb->len;
        out_buf = fb->buf;
    } else { // Convertir si está en otro formato (como RGB565)
        bool s = fmt2jpg(fb->buf, fb->len, fb->width, fb->height, fb->format, 80, &out_buf, &out_len);
        if(!s){
            esp_camera_fb_return(fb);
            httpd_resp_send_500(req);
            return ESP_FAIL;
        }
    }

    res = httpd_resp_send(req, (const char *)out_buf, out_len);
    
    esp_camera_fb_return(fb);
    if(fb->format != PIXFORMAT_JPEG){ // Liberar buffer solo si fue creado por fmt2jpg
        free(out_buf);
    }
    return res;
}

/**
 * Manejador para la ruta /stream.
 * Entra en un bucle infinito enviando frames de la cámara.
 */
static esp_err_t stream_handler(httpd_req_t *req){
  // Código del stream_handler (sin cambios respecto a la versión anterior)
  // ...
    return ESP_OK;
}

/**
 * Inicia el servidor web y registra todas las rutas (/stream, /capture, /cmd).
 */
void startWebServer(){
    httpd_config_t config = HTTPD_DEFAULT_CONFIG();
    config.server_port = 81;

    httpd_uri_t stream_uri = { .uri = "/stream", .method = HTTP_GET, .handler = stream_handler, .user_ctx = NULL };
    httpd_uri_t cmd_uri = { .uri = "/cmd", .method = HTTP_GET, .handler = command_handler, .user_ctx = NULL };
    httpd_uri_t capture_uri = { .uri = "/capture", .method = HTTP_GET, .handler = capture_handler, .user_ctx = NULL };

    if (httpd_start(&server_httpd, &config) == ESP_OK) {
        httpd_register_uri_handler(server_httpd, &stream_uri);
        httpd_register_uri_handler(server_httpd, &cmd_uri);
        httpd_register_uri_handler(server_httpd, &capture_uri);
    }
}

/**
 * Función de configuración inicial.
 */
void setup() {
  WRITE_PERI_REG(RTC_CNTL_BROWN_OUT_REG, 0); // Deshabilitar detector de caídas de voltaje
  Serial.begin(115200);

  pinMode(FLASH_GPIO_NUM, OUTPUT);
  digitalWrite(FLASH_GPIO_NUM, LOW);

  // Configuración de la cámara
  camera_config_t config;
  // ... (toda la configuración de la cámara aquí, sin cambios)
  config.pixel_format = PIXFORMAT_RGB565; // Importante para tu cámara
  // ... (resto de la configuración)
  
  esp_err_t err = esp_camera_init(&config);
  if (err != ESP_OK) {
    return; // Fallo en la cámara
  }

  // Conexión a la red WiFi
  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }
  
  startWebServer(); // Iniciar el servidor web
}

/**
 * Bucle principal. No hace nada porque el servidor web se ejecuta en segundo plano.
 */
void loop() {
  delay(2000);
}
