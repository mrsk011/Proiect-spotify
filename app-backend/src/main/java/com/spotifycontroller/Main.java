package com.spotifycontroller;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.miscellaneous.CurrentlyPlaying;
import se.michaelthelin.spotify.model_objects.specification.Track;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    private static SpotifyApi spotifyApi;
    private static SerialManager serialManager;
    private static String lastPayload = "";

    public static void main(String[] args) {
        System.out.println("=== Starting Backend Spotify-ESP32 ===");

        try {
            // Authentication
            SpotifyAuth auth = new SpotifyAuth();
            spotifyApi = auth.authorize();

            // Initialize serial manager
            String portName = "COM7";
            serialManager = new SerialManager(spotifyApi);
            serialManager.start(portName);

            // Start polling
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(Main::checkSpotifyPlayback, 0, 1, TimeUnit.SECONDS);

            System.out.println("Synchronization active...");

        } catch (Exception e) {
            System.err.println(" Error when starting app:");
            e.printStackTrace();
        }
    }

    private static void checkSpotifyPlayback() {
        try {
            CurrentlyPlaying currentlyPlaying = spotifyApi.getUsersCurrentlyPlayingTrack().build().execute();

            if (currentlyPlaying != null && currentlyPlaying.getIs_playing()) {
                if (currentlyPlaying.getItem() instanceof Track) {
                    Track track = (Track) currentlyPlaying.getItem();

                    String trackName = track.getName();
                    String artistName = track.getArtists()[0].getName();
                    long progressMs = currentlyPlaying.getProgress_ms();
                    long durationMs = track.getDurationMs();
                    int progressPercent = (int) (((double) progressMs / durationMs) * 100);

                    String payload = trackName + "|" + artistName + "|" + progressPercent + "\n";

                    // Send on serial only if progress or song have changed
                    if (!payload.equals(lastPayload)) {
                        System.out.println("Send to ESP32 -> " + payload);
                        serialManager.sendData(payload);
                        lastPayload = payload;
                    }
                }
            } else {
                if (!lastPayload.equals("Pauza| - |0\n")) {
                    System.out.println("Trimitem la ESP32 -> Pauza| - |0");
                    serialManager.sendData("Pauza| - |0\n");
                    lastPayload = "Pauza| - |0\n";
                }
            }
        } catch (Exception e) {
            System.err.println(" Error Spotify API: " + e.getMessage());
        }
    }
}