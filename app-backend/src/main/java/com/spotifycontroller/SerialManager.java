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
                System.out.println(" Port " + targetPortName + " was not found.");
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

            // Separated Thread for listening to the physical buttons
            Thread listenThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = inputStream.readLine()) != null) {
                        handleHardwareCommand(line.trim());
                    }
                } catch (Exception e) {
                    System.err.println("Serial connection was interrupted");
                }
            });
            listenThread.start();

        } catch (Exception e) {
            System.err.println("Error initializing serial port: " + e.getMessage());
        }
    }

    public void sendData(String payload) {
        try {
            if (outputStream != null) {
                //Send text with\n (new line char that ESP32 is waiting for)
                outputStream.write((payload).getBytes());
                outputStream.flush();
            }
        } catch (Exception e) {
            System.err.println("Couldn't send data: " + e.getMessage());
        }
    }

    private void handleHardwareCommand(String command) {
        System.out.println("Physical button pressed! Commandă recieved from ESP32: " + command);
        try {
            if (command.equals("NEXT")) {
                spotifyApi.skipUsersPlaybackToNextTrack().build().execute();
                System.out.println("⏭️ Skip to next song");
            } else if (command.equals("PREVIOUS")) {
                spotifyApi.skipUsersPlaybackToPreviousTrack().build().execute();
                System.out.println("⏮️ Back to previous song");
            }
        } catch (Exception e) {
            System.err.println("❌ Could execute command: " + e.getMessage());
        }
    }
}