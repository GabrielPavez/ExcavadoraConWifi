/**
 * CÓDIGO FINAL Y ESTABLE PARA EL ESP32-CAM (MAESTRO)
 * NO inicia el streaming de video para liberar recursos.
 * Solo sirve fotos bajo demanda y reenvía comandos por HTTP.
 */

#include "esp_camera.h"
#include <WiFi.h>
#include "esp_http_server.h"
#include <HTTPClient.h>
#include "soc/soc.h"
#include "soc/rtc_cntl_reg.h"

// --- Configuración de Red ---
const char* ssid = "iPhone de Gabriel";
const char* password = "Mish0119";

// --- IPs de los ESP Esclavos ---
String ip_movimiento = "172.20.10.7";
String ip_luces      = "172.20.10.8";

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

httpd_handle_t server_httpd = NULL;

// Prototipos de funciones
static esp_err_t command_handler(httpd_req_t *req);
static esp_err_t capture_handler(httpd_req_t *req);

/**
 * Envía un comando a un esclavo específico usando HTTP GET.
 */
void enviarComando(String ip, String comando) {
  HTTPClient http;
  String url = "http://" + ip + "/cmd?c=" + comando;
  if (http.begin(url)) {
    http.setTimeout(250);
    http.GET();
    http.end();
  }
}

/**
 * Manejador para la ruta /cmd. Reenvía los comandos.
 */
static esp_err_t command_handler(httpd_req_t *req) {
    char buf[128];
    if (httpd_req_get_url_query_str(req, buf, sizeof(buf)) == ESP_OK) {
        char param[64];
        if (httpd_query_key_value(buf, "c", param, sizeof(param)) == ESP_OK) {
            String command = String(param);
            if (command.startsWith("LED")) {
                enviarComando(ip_luces, command);
            } else {
                enviarComando(ip_movimiento, command);
            }
        }
    }
    httpd_resp_send(req, "OK", HTTPD_RESP_USE_STRLEN);
    return ESP_OK;
}

/**
 * Manejador para la ruta /capture. Captura y sirve una foto.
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
    
    // Usa directamente el buffer si ya es JPEG, si no, lo convierte.
    // NOTA: La conversión de RGB a JPEG consume muchos recursos.
    if(fb->format != PIXFORMAT_JPEG){
        size_t out_len;
        uint8_t * out_buf;
        bool s = fmt2jpg(fb->buf, fb->len, fb->width, fb->height, fb->format, 80, &out_buf, &out_len);
        esp_camera_fb_return(fb);
        if(!s){
            httpd_resp_send_500(req);
            return ESP_FAIL;
        }
        res = httpd_resp_send(req, (const char *)out_buf, out_len);
        free(out_buf);
    } else {
        res = httpd_resp_send(req, (const char *)fb->buf, fb->len);
        esp_camera_fb_return(fb);
    }
    return res;
}

/**
 * Inicia el servidor web y registra las rutas /capture y /cmd.
 */
void startWebServer(){
    httpd_config_t config = HTTPD_DEFAULT_CONFIG();
    config.server_port = 81;

    httpd_uri_t cmd_uri = { .uri = "/cmd", .method = HTTP_GET, .handler = command_handler, .user_ctx = NULL };
    httpd_uri_t capture_uri = { .uri = "/capture", .method = HTTP_GET, .handler = capture_handler, .user_ctx = NULL };

    if (httpd_start(&server_httpd, &config) == ESP_OK) {
        httpd_register_uri_handler(server_httpd, &cmd_uri);
        httpd_register_uri_handler(server_httpd, &capture_uri);
    }
}

void setup() {
  WRITE_PERI_REG(RTC_CNTL_BROWN_OUT_REG, 0);
  Serial.begin(115200);

  pinMode(FLASH_GPIO_NUM, OUTPUT);
  digitalWrite(FLASH_GPIO_NUM, LOW);

  camera_config_t config;
  // ... (Toda la configuración de la cámara va aquí, es igual que antes)
  config.ledc_channel = LEDC_CHANNEL_0;
  config.ledc_timer = LEDC_TIMER_0;
  config.pin_d0 = Y2_GPIO_NUM; config.pin_d1 = Y3_GPIO_NUM; config.pin_d2 = Y4_GPIO_NUM;
  config.pin_d3 = Y5_GPIO_NUM; config.pin_d4 = Y6_GPIO_NUM; config.pin_d5 = Y7_GPIO_NUM;
  config.pin_d6 = Y8_GPIO_NUM; config.pin_d7 = Y9_GPIO_NUM; config.pin_xclk = XCLK_GPIO_NUM;
  config.pin_pclk = PCLK_GPIO_NUM; config.pin_vsync = VSYNC_GPIO_NUM; config.pin_href = HREF_GPIO_NUM;
  config.pin_sscb_sda = SIOD_GPIO_NUM; config.pin_sscb_scl = SIOC_GPIO_NUM;
  config.pin_pwdn = PWDN_GPIO_NUM; config.pin_reset = RESET_GPIO_NUM;
  config.xclk_freq_hz = 20000000;
  config.pixel_format = PIXFORMAT_RGB565; // Importante para tu cámara
  config.frame_size = FRAMESIZE_QVGA;
  config.fb_count = 1;
  
  esp_err_t err = esp_camera_init(&config);
  if (err != ESP_OK) {
    return; // Fallo en la cámara
  }

  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }
  
  startWebServer();
}

void loop() {
  delay(2000); // El ESP32 ahora está casi inactivo, esperando peticiones.
}
