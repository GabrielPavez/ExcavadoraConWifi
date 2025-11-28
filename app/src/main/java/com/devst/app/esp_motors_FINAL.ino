/**
 * CÓDIGO FINAL Y ESTABLE para el ESP8266 #1 (Motores y Servos)
 * Se conecta al WiFi y espera comandos HTTP del ESP32-CAM.
 */

#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <Servo.h>

// --- Configuración de Red ---
const char* ssid = "iPhone de Gabriel";
const char* password = "Mish0119";

ESP8266WebServer server(80);

// --- Configuración de Pines ---
const int M1_A = 5; // D1
const int M1_B = 4; // D2
const int M2_A = 0; // D3
const int M2_B = 2; // D4

const int PIN_BASE = 14;  // D5
const int PIN_BRAZO = 12; // D6
const int PIN_ART = 13;   // D7

Servo sBase, sBrazo, sArticulacion;

// --- Constantes de Movimiento de Servos ---
const int LIMITE_SUPERIOR = 135; // 90 (centro) + 45
const int LIMITE_INFERIOR = 45;  // 90 (centro) - 45
const int POSICION_CENTRO = 90;

void posicionInicial() {
  sBase.write(POSICION_CENTRO);
  delay(200);
  sBrazo.write(POSICION_CENTRO);
  delay(200);
  sArticulacion.write(POSICION_CENTRO);
}

void handleCommand() {
  String cmd = server.arg("c");

  // Lógica de Motores
  if (cmd == "MOTOR_FWD") {
    digitalWrite(M1_A, HIGH); digitalWrite(M1_B, LOW);
    digitalWrite(M2_A, LOW);  digitalWrite(M2_B, HIGH);
  } else if (cmd == "MOTOR_REV") {
    digitalWrite(M1_A, LOW);  digitalWrite(M1_B, HIGH);
    digitalWrite(M2_A, HIGH); digitalWrite(M2_B, LOW);
  } else if (cmd == "MOTOR_LEFT") {
    digitalWrite(M1_A, LOW);  digitalWrite(M1_B, HIGH);
    digitalWrite(M2_A, LOW);  digitalWrite(M2_B, HIGH);
  } else if (cmd == "MOTOR_RIGHT") {
    digitalWrite(M1_A, HIGH); digitalWrite(M1_B, LOW);
    digitalWrite(M2_A, HIGH); digitalWrite(M2_B, LOW);
  } else if (cmd == "MOTOR_STOP") {
    digitalWrite(M1_A, LOW); digitalWrite(M1_B, LOW);
    digitalWrite(M2_A, LOW); digitalWrite(M2_B, LOW);
  }
  
  // Lógica de Servos
  else if (cmd == "BRAZO_UP")   sBrazo.write(LIMITE_SUPERIOR);
  else if (cmd == "BRAZO_DOWN") sBrazo.write(LIMITE_INFERIOR);
  
  else if (cmd == "PALA_OPEN")  sArticulacion.write(LIMITE_SUPERIOR);
  else if (cmd == "PALA_CLOSE") sArticulacion.write(LIMITE_INFERIOR);
  
  else if (cmd == "BASE_LEFT")  sBase.write(180);
  else if (cmd == "BASE_RIGHT") sBase.write(0);
  else if (cmd == "BASE_CENTER") sBase.write(POSICION_CENTRO);

  else if (cmd == "BRAZO_STOP" || cmd == "ART_STOP") {
    // No hacer nada, mantener posición
  }

  server.send(200, "text/plain", "OK");
}

void setup() {
  pinMode(M1_A, OUTPUT); pinMode(M1_B, OUTPUT);
  pinMode(M2_A, OUTPUT); pinMode(M2_B, OUTPUT);
  
  sBase.attach(PIN_BASE);
  sBrazo.attach(PIN_BRAZO);
  sArticulacion.attach(PIN_ART);
  
  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }
  
  posicionInicial();
  
  server.on("/cmd", handleCommand);
  server.begin();
}

void loop() {
  server.handleClient();
}
