# 🎵 ESP32 Spotify Hardware Controller (Backend)

A lightweight Java backend service that bridges an **ESP32 microcontroller** with the **Spotify Web API**. It polls real-time playback state from Spotify, sends metadata over serial communication to drive an external display (e.g. OLED), and listens for incoming hardware commands (physical push-buttons) to control playback. 

## Features
* OAuth 2.0 PKCE / Authorization Code Flow: Automatically launches your local browser to authenticate securely with Spotify.
* Real-Time Polling Engine: Interrogates playback status at 1-second intervals for track title, artist name, and playback progress percentage.
* Bidirectional Serial Interface: Powered by PureJavaComm to transmit formatted metadata and listen for hardware button triggers.
* Dynamic OLED GUI with Text Marquee: Features an SSD1306 (128x64) I2C display interface with a visual playback progress bar and auto-scrolling (marquee) text rendering for long track and artist names.
* Hardware Playback Navigation: Integrated physical pushbuttons with software debounce handling for seamless previous/next track control directly from the microcontroller.
* Credential Isolation: Keeps sensitive credentials safe using local .env configuration files ignored by Git.
* Unit Tested: Includes unit and mock tests with JUnit 5 and Mockito.
