package com.spotifycontroller;

import purejavacomm.CommPortIdentifier;
import purejavacomm.SerialPort;
import se.michaelthelin.spotify.SpotifyApi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.Enumeration;

public class SerialManager {
    private SerialPort serialPort;
    private OutputStream outputStream;
    private BufferedReader inputStream;
    private final SpotifyApi spotifyApi;

    public SerialManager(SpotifyApi spotifyApi) {
        this.spotifyApi = spotifyApi;
    }

    public void start(String targetPortName) {
        try {
            CommPortIdentifier portId = null;
            Enumeration<?> portEnum = CommPortIdentifier.getPortIdentifiers();

            while (portEnum.hasMoreElements()) {
                CommPortIdentifier currPortId = (CommPortIdentifier) portEnum.nextElement();
                if (currPortId.getName().equals(targetPortName)) {
                    portId = currPortId;
                    break;
                }
            }

            if (portId == null) {
                System.out.println("⚠️ Portul " + targetPortName + " nu a fost găsit.");
                return;
            }

            serialPort = (SerialPort) portId.open("SpotifyController", 2000);
            serialPort.setSerialPortParams(115200, SerialPort.DATABITS_8, SerialPort.STOPBITS_1, SerialPort.PARITY_NONE);

            serialPort.setSerialPortParams(115200,
                    SerialPort.DATABITS_8,
                    SerialPort.STOPBITS_1,
                    SerialPort.PARITY_NONE);

            outputStream = serialPort.getOutputStream();
            inputStream = new BufferedReader(new InputStreamReader(serialPort.getInputStream()));

            System.out.println(" Successfully connected to ESP32 on port " + targetPortName);

            // Thread separat pentru a asculta butoanele fizice de pe placă
            Thread listenThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = inputStream.readLine()) != null) {
                        handleHardwareCommand(line.trim());
                    }
                } catch (Exception e) {
                    System.err.println("⚠️ Conexiunea serială a fost întreruptă.");
                }
            });
            listenThread.start();

        } catch (Exception e) {
            System.err.println("❌ Eroare la inițializarea portului serial: " + e.getMessage());
        }
    }

    public void sendData(String payload) {
        try {
            if (outputStream != null) {
                // Trimitem textul urmat de \n (caracterul de linie nouă pe care îl așteaptă ESP32)
                outputStream.write((payload + "\n").getBytes());
                outputStream.flush();
            }
        } catch (Exception e) {
            System.err.println("⚠️ Nu s-au putut trimite datele pe serială: " + e.getMessage());
        }
    }

    private void handleHardwareCommand(String command) {
        System.out.println("📥 Buton fizic apăsat! Comandă primită de la ESP32: " + command);
        try {
            if (command.equals("CMD:NEXT")) {
                spotifyApi.skipUsersPlaybackToNextTrack().build().execute();
                System.out.println("⏭️ Am dat skip la piesa următoare pe Spotify.");
            } else if (command.equals("CMD:PREV")) {
                spotifyApi.skipUsersPlaybackToPreviousTrack().build().execute();
                System.out.println("⏮️ Am dat înapoi la piesa anterioară pe Spotify.");
            }
        } catch (Exception e) {
            System.err.println("❌ Nu s-a putut executa comanda Spotify: " + e.getMessage());
        }
    }
}