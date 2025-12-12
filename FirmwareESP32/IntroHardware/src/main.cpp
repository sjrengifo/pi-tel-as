#include <Arduino.h>
//CONECTAR WIFI
#include <WiFi.h>
//MANDARJSON
#include <Arduino_JSON.h>
//PODER HACER GET,POST
#include <HTTPClient.h>
#include <Adafruit_MPU6050.h>
#include <Adafruit_Sensor.h>
#include <Wire.h>
#include <PubSubClient.h>

Adafruit_MPU6050 mpu;

// char* Arrgelo de char
const char* ssid = "IASLAB";
const char* password = "Sys-2019";
String url = "http://192.168.131.141:8080/sensors";

// Configuración del servidor MQTT
const char* mqttServer = "broker.emqx.io";
const int mqttPort = 1883;
const char* clientName = "ESP32Rengifo";
// Configuración del topic
const char* topic = "icesi/telematica";

// Objeto WiFiClient
WiFiClient wifiClient;
// Objeto PubSubClient
PubSubClient mqttClient(wifiClient);


// TODO Crear metodo para recibir char* o STRING

void keepAlive(){
  if (!mqttClient.connected()) {
    Serial.println("Reconectando");
    // Intenta conectarse al servidor MQTT
    while (!mqttClient.connected()) {
      Serial.println("Intentando conectar al servidor MQTT...");
      if (mqttClient.connect(clientName)) {
        Serial.println("Conectado al servidor MQTT!");
      } else {
        Serial.print("Error al conectar: ");
        Serial.println(mqttClient.state());
        delay(5000);
      }
    }
    mqttClient.subscribe(topic);
  }
}

 bool wifiConection;


void setup() {
  Serial.begin(115200);
  delay(3000);

  WiFi.mode(WIFI_STA);

    if (!mpu.begin()) {
    Serial.println("Failed to find MPU6050 chip");
    while (1) {
      delay(10);
    }
  }
  Serial.println("MPU6050 Found!");

  mpu.setAccelerometerRange(MPU6050_RANGE_4_G);
  Serial.print("Accelerometer range set to: ");
  switch (mpu.getAccelerometerRange()) {
  case MPU6050_RANGE_4_G:
    Serial.println("+-4G");
    break;
  }

  mpu.setGyroRange(MPU6050_RANGE_500_DEG);
  Serial.print("Gyro range set to: ");
  switch (mpu.getGyroRange()) {
  case MPU6050_RANGE_500_DEG:
    Serial.println("+- 500 deg/s");
    break;
  }

  mpu.setFilterBandwidth(MPU6050_BAND_260_HZ);
  Serial.print("Filter bandwidth set to: ");
  switch (mpu.getFilterBandwidth()) {
  case MPU6050_BAND_260_HZ:
    Serial.println("260 Hz");
    break;
  }

}

void loop() {
  // Procesa los mensajes del servidor MQTT
  if (wifiConection) {
  mqttClient.loop();
  keepAlive();
  }
  
}

void initWifi() {
  Serial.println("Conectandome a wifi...");
  WiFi.begin(ssid, password);
    while (WiFi.status() != WL_CONNECTED) {
    Serial.print('.');
    delay(1000); //Cada un segundo
  }
  Serial.println("Conectado");
  wifiConection=true;
  Serial.println(WiFi.localIP());

}

void sensorSample() {
  JSONVar array;
  Serial.println("Inicio de la muestra...");

  sensors_event_t a, g, temp;
  mpu.getEvent(&a, &g, &temp);

  for(int i=0 ; i<40 ; i++){ //Duracion
    unsigned long tiempoA = millis();

    JSONVar rawdata;
    rawdata["ax"] = a.acceleration.x;
    rawdata["ay"] = a.acceleration.y;
    rawdata["az"] = a.acceleration.z;

    rawdata["gx"] = g.gyro.x;
    rawdata["gy"] = g.gyro.y;
    rawdata["gz"] = g.gyro.z;

    array[i] = rawdata;
    unsigned long tiempoB = millis();
    unsigned long diff = tiempoB - tiempoA;
    Serial.println(diff);
    delay(50-diff); // Muestreo

  }
  Serial.println("Fin de la muestra");
  Serial.println(JSON.stringify(array));

  //ENVIO POST
  HTTPClient http;
  http.begin(url.c_str());
  http.addHeader("Content-Type","application/json");
  int httpResponseCode = http.POST(JSON.stringify(array));
  Serial.println(httpResponseCode);
  if (httpResponseCode == 200) {
    Serial.println("Envio exitoso");
  }
  http.end();
}

void sensorPatientSample(int id) {
  JSONVar array;
  Serial.println("Inicio de la muestra...");

  //sensors_event_t a, g, temp;
  //mpu.getEvent(&a, &g, &temp);

  for(int i=0 ; i<40 ; i++){ //Duracion
    unsigned long tiempoA = millis();

    // LEER SENSORES EN CADA ITERACIÓN
    sensors_event_t a, g, temp;
    mpu.getEvent(&a, &g, &temp);

    JSONVar rawdata;
    rawdata["ax"] = a.acceleration.x;
    rawdata["ay"] = a.acceleration.y;
    rawdata["az"] = a.acceleration.z;

    rawdata["gx"] = g.gyro.x;
    rawdata["gy"] = g.gyro.y;
    rawdata["gz"] = g.gyro.z;

    array[i] = rawdata;
    unsigned long tiempoB = millis();
    unsigned long diff = tiempoB - tiempoA;
    Serial.println(diff);
    delay(50-diff); // Muestreo

  }
  Serial.println("Fin de la muestra");
  Serial.println(JSON.stringify(array));

  //ENVIO POST
  HTTPClient http;
  String urlToBack = url + '/' + String(id);
  Serial.println(urlToBack);

  http.begin(urlToBack);
  http.addHeader("Content-Type","application/json");
  int httpResponseCode = http.POST(JSON.stringify(array));
  Serial.println(httpResponseCode);
  if (httpResponseCode == 200) {
    Serial.println("Envio exitoso");
  }
  http.end();
}

// Función para procesar comandos recibidos
void processCommand(String command) {
  if (command.startsWith("comenzarPrueba:")) {
    // Extraemos el ID que está después del ':'
    String idStr = command.substring(command.indexOf(':') + 1);

    // Convertimos el ID a un número (int)
    int id = idStr.toInt();

    sensorPatientSample(id);
  } else if (command == "comenzarPrueba") {
    Serial.println("Ejecutando sensorSample() por comando MQTT");
    sensorSample();
  } else {
    Serial.println("Comando no reconocido");
  }
}

// Modifica el callback MQTT
void callback(char* topic, byte* payload, unsigned int length) {
  // Convertir payload a String
  String message = "";
  for (int i = 0; i < length; i++) {
    message += (char)payload[i];
  }
  
  Serial.print("Mensaje recibido en el topic ");
  Serial.print(topic);
  Serial.print(": ");
  Serial.println(message);

  // Procesar el comando recibido
  processCommand(message);
}

void serialEvent() {
  if (Serial.available() > 0) {
    String data = Serial.readStringUntil('\n');
    mqttClient.publish("icesi/telematica", data.c_str(), 1);

    if(data == "wifi"){
      initWifi();

      // Inicializa el cliente MQTT
      mqttClient.setServer(mqttServer, mqttPort);
      mqttClient.setCallback(callback);
      // Intenta conectarse al servidor MQTT
      while (!mqttClient.connected()) {
        Serial.println("Intentando conectar al servidor MQTT...");
        if (mqttClient.connect(clientName)) {
          Serial.println("Conectado al servidor MQTT!");
        } else {
          Serial.print("Error al conectar: ");
          Serial.println(mqttClient.state());
          delay(5000);
        }
      }
      // Suscríbete al topic
      mqttClient.subscribe(topic);

    } else if(data == "samp"){
      sensorSample();
    }
    
    Serial.println(data);
  }
}

/*
RECOLECTAR MUESTRA CON METODO Y FOR
void sample() {
  JSONVar array;
  Serial.println("Inicio de la muestra...");
  for(int i=0 ; i<400 ; i++){ //Duracion
    JSONVar rawdata;
    rawdata["amp"] = readSensor()1; // se llama metodo
    rawdata["volt"] = readSensor()2; // se llama metodo
    array[i] = rawdata;
    delay(5); //Ts Periodo de muestreo en ms, para s => Xmseg/1000=Yseg
    // (Frec.Muestr) fs= 1/ Ts (ZeitSekunden) = x Hz
    // jeden sek (x Hz) Veranstaltungen, totalSekuden * Veranstaltungen = totalData (pointsDeDonnesACeMomentLa)
  }
  Serial.println("Fin de la muestra");
  Serial.println(JSON.stringify(array));


  //ENVIO POST
  HTTPClient http;
  http.begin(url.c_str());
  http.addHeader("Content-Type","application/json");
  int httpResponseCode = http.POST(JSON.stringify(array));
  Serial.println(httpResponseCode);
  if (httpResponseCode == 200) {
    Serial.println("Envio exitoso");
  }
  http.end();
}
 */

 /*
 RECOLECTAR UNICA MUESTRA Y MANDARLA
 void measure(){
// Construir el objeto de raw data
JSONVar rawData;
//rawData["gx"] = readSensor();
//rawData["gy"] = readSensor();
//rawData["gz"] = readSensor();
String jsonString = JSON.stringify(rawData);
Serial.println(jsonString);

HTTPClient http;
http.begin(url.c_str());
http.addHeader("Content-Type","application/json");

int httpResponseCode = http.POST(jsonString);
Serial.println(httpResponseCode);
if (httpResponseCode == 200) {
  Serial.println("Envio exitoso");
}
http.end();
}
 */