#include <Arduino.h>

// put function declarations here:

int buttonPin = 23;
int ledPin = 21;
int sensorValue;

void setup() {
  // put your setup code here, to run once:
  Serial.begin(115200);
  pinMode(ledPin, OUTPUT);
  pinMode(buttonPin, INPUT_PULLUP);
}

void loop() {
  // put your main code here, to run repeatedly:
  sensorValue = digitalRead(buttonPin);

  if(sensorValue == LOW)
    digitalWrite(ledPin, HIGH);
  else
    digitalWrite(ledPin, LOW);
}

