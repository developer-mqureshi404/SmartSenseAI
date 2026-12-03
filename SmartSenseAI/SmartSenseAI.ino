#include <DHT.h>

// Pin Definitions
#define DHTPIN 4          // DHT11 DATA -> GPIO4
#define DHTTYPE DHT11
#define MQ2_PIN 32        // MQ-2 AO -> GPIO32
#define RELAY_PIN 23      // Relay IN -> GPIO23

DHT dht(DHTPIN, DHTTYPE);

void setup() {
  Serial.begin(115200);

  dht.begin();

  pinMode(RELAY_PIN, OUTPUT);
  digitalWrite(RELAY_PIN, LOW);

  Serial.println("==================================");
  Serial.println(" SmartSense AI Started");
  Serial.println("==================================");
}

void loop() {

  // Read DHT11
  float temperature = dht.readTemperature();
  float humidity = dht.readHumidity();

  // Read MQ-2
  int gasValue = analogRead(MQ2_PIN);

  // Check DHT
  if (isnan(temperature) || isnan(humidity)) {
    Serial.println("Failed to read DHT11!");
  } else {
    Serial.print("Temperature : ");
    Serial.print(temperature);
    Serial.println(" °C");

    Serial.print("Humidity    : ");
    Serial.print(humidity);
    Serial.println(" %");
  }

  // Print Gas Value
  Serial.print("Gas Value   : ");
  Serial.println(gasValue);

  // Relay Control
  if (gasValue > 2000) {
    digitalWrite(RELAY_PIN, HIGH);
    Serial.println("Gas Detected! Relay ON");
  } else {
    digitalWrite(RELAY_PIN, LOW);
    Serial.println("Air Normal. Relay OFF");
  }

  Serial.println("----------------------------------");

  delay(2000);
}