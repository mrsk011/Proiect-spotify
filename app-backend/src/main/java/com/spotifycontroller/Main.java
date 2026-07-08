package com.spotifycontroller;

import purejavacomm.CommPortIdentifier;
import java.util.Enumeration;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Pornire Backend Spotify-ESP32 (PureJavaComm) ===");

        // Obținem lista de porturi COM disponibile pe PC-ul tău
        Enumeration<?> portEnum = CommPortIdentifier.getPortIdentifiers();
        int portCount = 0;

        while (portEnum.hasMoreElements()) {
            CommPortIdentifier portId = (CommPortIdentifier) portEnum.nextElement();
            if (portId.getPortType() == CommPortIdentifier.PORT_SERIAL) {
                System.out.println("Port detectat: " + portId.getName());
                portCount++;
            }
        }

        if (portCount == 0) {
            System.out.println("\n⚠️ Niciun dispozitiv serial (COM) nu a fost detectat.");
            System.out.println("Sfat: Conectează ESP32-ul prin cablul USB la calculator și rulează din nou!");
        } else {
            System.out.println("\n✅ Scanare completă! Am găsit " + portCount + " port(uri) disponibil(e).");
        }
    }
}