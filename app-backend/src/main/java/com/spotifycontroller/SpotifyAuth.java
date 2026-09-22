package com.spotifycontroller;

import com.sun.net.httpserver.HttpServer;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeUriRequest;
import io.github.cdimascio.dotenv.Dotenv;

import java.awt.Desktop;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

public class SpotifyAuth {

    private final SpotifyApi spotifyApi;
    private final CountDownLatch latch = new CountDownLatch(1);
    private String authorizationCode = "";

    public SpotifyAuth() {
        Dotenv dotenv = Dotenv.load();
        String CLIENT_ID = dotenv.get("SPOTIFY_CLIENT_ID");
        String CLIENT_SECRET = dotenv.get("SPOTIFY_CLIENT_SECRET");
        String REDIRECT_URI = dotenv.get("SPOTIFY_REDIRECT_URI");
        // Inițialization API Spotify
        this.spotifyApi = new SpotifyApi.Builder()
                .setClientId(CLIENT_ID)
                .setClientSecret(CLIENT_SECRET)
                .setRedirectUri(URI.create(REDIRECT_URI))
                .build();
    }

    public SpotifyApi authorize() throws Exception {
        // 1. Start a HTTP local mini-server  on localhost to receive code from Spotify
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/callback", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.contains("code=")) {
                // Extract authorization code from URL
                authorizationCode = query.split("code=")[1].split("&")[0];

                String response = "<h1>Authentification Successful!</h1><p>You can close this tab.</p>";
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();

                latch.countDown();
            }
        });
        server.start();

        // 2. Login URL from Spotify with player permissions
        AuthorizationCodeUriRequest uriRequest = spotifyApi.authorizationCodeUri()
                .scope("user-read-currently-playing,user-modify-playback-state")
                .show_dialog(true)
                .build();

        URI authUri = uriRequest.execute();
        System.out.println("Opening browser for authentification...");
        System.out.println("If this doesn't work, open: " + authUri);

        // 3. Automatically opening the system's native browser
        if (Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(authUri);
            } catch (Exception e) {
                System.out.println("Couldn't access browser. Please click the  link above.");
            }
        } else {
            System.out.println("Desktop Interface not supported. Copy link in browser manually.");
        }

        // 4. Waiting for user to login
        latch.await();
        server.stop(0); // Oprim serverul local

        // 5. Change received code for an  active Access Token and Refresh Token
        AuthorizationCodeCredentials credentials = spotifyApi.authorizationCode(authorizationCode).build().execute();

        spotifyApi.setAccessToken(credentials.getAccessToken());
        spotifyApi.setRefreshToken(credentials.getRefreshToken());

        System.out.println("Authentification successfu;");
        System.out.println("Access Token generated.");

        return spotifyApi;
    }
}