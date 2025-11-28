/**
 * Código para el ESP8266 encargado del control de luces LED.
 * Esta versión está corregida para LEDs de ÁNODO COMÚN.
 */

#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>

// --- Configuración de Red ---
const char* ssid = "iPhone de Gabriel";
const char* password = "Mish0119";

ESP8266WebServer server(80);

// --- Configuración de Pines ---
const int L1_R_PIN = 5;   // D1
const int L1_G_PIN = 4;   // D2
const int L1_B_PIN = 14;  // D5 

const int L2_R_PIN = 12;  // D6
const int L2_G_PIN = 13;  // D7
const int L2_B_PIN = 15;  // D8

const int T_1_PIN = 3;    // RX
const int T_2_PIN = 1;    // TX

/**
 * Parsea un string separado por comas (ej. "LED1,255,0,0")
 * y devuelve el valor numérico en la posición deseada.
 */
int getValue(String data, char separator, int index) {
  int found = 0;
  int strIndex[] = {0, -1};
  int maxIndex = data.length() - 1;
  for (int i = 0; i <= maxIndex && found <= index; i++) {
    if (data.charAt(i) == separator || i == maxIndex) {
      found++;
      strIndex[0] = strIndex[1] + 1;
      strIndex[1] = (i == maxIndex) ? i + 1 : i;
    }
  }
  return found > index ? data.substring(strIndex[0], strIndex[1]).toInt() : 0;
}

/**
 * Establece el color de los LEDs con la lógica correcta para ÁNODO COMÚN.
 */
void encenderColor(int r, int g, int b) {
  // Para Ánodo Común, el valor de PWM se invierte: 255 es apagado, 0 es máxima intensidad.
  analogWrite(L1_R_PIN, 255 - r);
  analogWrite(L1_G_PIN, 255 - g);
  analogWrite(L1_B_PIN, 255 - b);

  // Lógica digital invertida para el segundo LED
  digitalWrite(L2_R_PIN, r > 128 ? LOW : HIGH);
  digitalWrite(L2_G_PIN, g > 128 ? LOW : HIGH);
  digitalWrite(L2_B_PIN, b > 128 ? LOW : HIGH);
}

/**
 * Manejador de comandos HTTP.
 */
void handleCommand() {
  String cmd = server.arg("c");

  if (cmd.startsWith("LED1")) {
    int r = getValue(cmd, ',', 1);
    int g = getValue(cmd, ',', 2);
    int b = getValue(cmd, ',', 3);
    encenderColor(r, g, b);
  } 
  else if (cmd == "LUZ_ATRAS_ON") {
    digitalWrite(T_1_PIN, LOW); 
    digitalWrite(T_2_PIN, LOW);
  } 
  else if (cmd == "LUZ_ATRAS_OFF") {
    digitalWrite(T_1_PIN, HIGH);
    digitalWrite(T_2_PIN, HIGH);
  }

  server.send(200, "text/plain", "OK");
}

/**
 * Función de configuración inicial.
 */
void setup() {
  pinMode(L1_R_PIN, OUTPUT); pinMode(L1_G_PIN, OUTPUT); pinMode(L1_B_PIN, OUTPUT);
  pinMode(L2_R_PIN, OUTPUT); pinMode(L2_G_PIN, OUTPUT); pinMode(L2_B_PIN, OUTPUT);
  pinMode(T_1_PIN, OUTPUT);   pinMode(T_2_PIN, OUTPUT);
  
  // Apagar todo al inicio (enviar 0 a todos los colores, que se traduce a 255 para Ánodo Común)
  encenderColor(0, 0, 0);
  digitalWrite(T_1_PIN, HIGH);
  digitalWrite(T_2_PIN, HIGH);

  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }
  
  server.on("/cmd", handleCommand);
  server.begin();
}

/**
 * Bucle principal.
 */
void loop() {
  server.handleClient();
}
