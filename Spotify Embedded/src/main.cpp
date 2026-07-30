#include <Arduino.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <Wire.h>

#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
#define OLED_RESET -1
#define OLED_ADDRESS 0x3C

#define DEBOUNCE_DELAY 50

Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, OLED_RESET);

const int BUFFER_SIZE = 256;
char buffer[BUFFER_SIZE];

String songTitle = "";
String artistName = "";
int progressProcent = 0;

String lastTitle = "";
String lastArtist = "";
int lastProgress = -1;

int titleX = 0;
unsigned long titleTime = 0;

int artistX = 0;
unsigned long artistTime = 0;

int changed = 0;

int nextButtonPin = 4;
int previousButtonPin = 16;

int nextPrevState = HIGH;
int previousPrevState = HIGH;

long unsigned nextTime = 0;
long unsigned previousTime = 0;

void setup() 
{
    pinMode(nextButtonPin, INPUT_PULLUP);
    pinMode(previousButtonPin, INPUT_PULLUP);
    Serial.begin(115200);
    Serial.setTimeout(10);
    if(!display.begin(SSD1306_SWITCHCAPVCC, OLED_ADDRESS))
        {Serial.println("No bueno");}
    
    display.setTextColor(WHITE);
    display.setTextWrap(false);

    display.display();
    delay(2000);
    display.clearDisplay();
    
}  


bool show(String text, int textSize, int yPos, int zoneHeight, bool isNew, int &xCurr, unsigned long &timpCurr)
{
    bool change = false;
    int textWidth = text.length() * (textSize * 6);

    if(isNew)
    {
        display.fillRect(0, yPos, 128, zoneHeight, SSD1306_BLACK);

        if(textWidth <= SCREEN_WIDTH)
        {
            int mid = (SCREEN_WIDTH - textWidth)/2;
            display.setTextSize(textSize);
            display.setCursor(mid, yPos);
            display.print(text);
        }
        xCurr = 0;
        timpCurr = millis();
        change = true;
    }

    if(textWidth > SCREEN_WIDTH)
    {
        if(millis() - timpCurr >= 50)
        {
            xCurr++;
            if(xCurr >= (textWidth + 30))
                xCurr = 0;
            timpCurr = millis();
        

            display.fillRect(0, yPos, 128, zoneHeight, SSD1306_BLACK);

            display.setTextSize(textSize);
            display.setCursor(xCurr, yPos);
            display.print(text);
            display.setCursor(xCurr - (textWidth + 30), yPos);
            display.print(text);

            change = true;
        }
    }
    return change;
}

void loop() 
{
    if(Serial.available() > 0)
    {
        int bytesRead = Serial.readBytesUntil('\n', buffer, BUFFER_SIZE-1);
        buffer[bytesRead] = '\0';

        char *trackTitle = strtok(buffer, "|");
        char *artist = strtok(NULL, "|");
        char *progress = strtok(NULL, "|");
        
        if(trackTitle != NULL && artist != NULL && progress != NULL)
        {
            songTitle = String(trackTitle);
            songTitle.trim();
            
            artistName = String(artist);
            artistName.trim();

            progressProcent = atoi(progress);
        }   
    }
    int nowNextState = digitalRead(nextButtonPin);
    if(nextPrevState == HIGH && nowNextState == LOW)
    {
        if(millis() - nextTime >= DEBOUNCE_DELAY * 3)
        {
            Serial.println("NEXT");
            nextTime = millis();
        }
    }
    nextPrevState = nowNextState;

    int nowPreviousState = digitalRead(previousButtonPin);
    if(previousPrevState == HIGH && nowPreviousState == LOW)
    {
        if(millis() - previousTime >= DEBOUNCE_DELAY)
        {
            Serial.println("PREVIOUS");
            previousTime = millis();
        }
    }
    previousPrevState = nowPreviousState;

    bool isNew = (songTitle != lastTitle || artistName != lastArtist);

    if(show(songTitle, 2, 0, 16, isNew, titleX, titleTime))
        changed = 1;

    if(show(artistName, 1, 18, 8, isNew, artistX, artistTime))
        changed = 1;
    
    if(isNew)
    {
        lastTitle = songTitle;
        lastArtist = artistName;
    }

    if(progressProcent != lastProgress)
    {
        display.fillRect(0, 50, 128, 10, SSD1306_BLACK);
        display.drawRect(0, 50, 128, 10, SSD1306_WHITE);

        int fill = map(progressProcent, 0, 100, 0, 124);
        if(fill > 0)
        {
            display.fillRect(2, 52, fill, 6, SSD1306_WHITE);
        }
        lastProgress = progressProcent;
        changed = 1;

    }
    if(changed)
    {
        display.display();
        changed = 0;
    }

}

