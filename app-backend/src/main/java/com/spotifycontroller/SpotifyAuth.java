package com.spotifycontroller;

import com.sun.net.httpserver.HttpServer;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeUriRequest;

import java.awt.Desktop;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

public class SpotifyAuth {

    private static final String CLIENT_ID = "4a53ebe6747e4aafa9ffbf786add1fa5";
    private static final String CLIENT_SECRET = "80064263ad3e4ce4b0993d7714cb9a10";
    private static final String REDIRECT_URI = "http://127.0.0.1:8080/callback";

    private final SpotifyApi spotifyApi;
    private final CountDownLatch latch = new CountDownLatch(1);
    private String authorizationCode = "";

    public SpotifyAuth() {
        // Inițializare API Spotify
        this.spotifyApi = new SpotifyApi.Builder()
                .setClientId(CLIENT_ID)
                .setClientSecret(CLIENT_SECRET)
                .setRedirectUri(URI.create(REDIRECT_URI))
                .build();
    }

    public SpotifyApi authorize() throws Exception {
        // 1. Pornim un mini-server HTTP local pe portul 8080 pentru a recepționa codul de la Spotify
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/callback", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.contains("code=")) {
                // Extragem codul de autorizare din URL
                authorizationCode = query.split("code=")[1].split("&")[0];

                String response = "<h1>Autentificare Reusita!</h1><p>Poti inchide aceasta pagina si sa revii in IntelliJ.</p>";
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();

                // Îi spunem programului principal că am primit codul
                latch.countDown();
            }
        });
        server.start();

        // 2. Generăm URL-ul de logare de la Spotify cu permisiunile necesare pentru player
        AuthorizationCodeUriRequest uriRequest = spotifyApi.authorizationCodeUri()
                .scope("user-read-currently-playing,user-modify-playback-state")
                .show_dialog(true)
                .build();

        URI authUri = uriRequest.execute();
        System.out.println("Se deschide browserul pentru autentificare...");
        System.out.println("Daca nu se deschide automat, acceseaza: " + authUri);

        // 3. Deschidem automat browserul nativ al sistemului
        if (Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(authUri);
            } catch (Exception e) {
                System.out.println("Nu s-a putut deschide browserul automat. Va rugam sa dati click pe link-ul de mai sus.");
            }
        } else {
            System.out.println("Interfata Desktop nu este suportata. Copiati link-ul in browser manual.");
        }

        // 4. Așteptăm ca utilizatorul să se logheze în browser
        latch.await();
        server.stop(0); // Oprim serverul local, nu mai avem nevoie de el

        // 5. Schimbăm codul primit pe un Access Token și un Refresh Token active
        AuthorizationCodeCredentials credentials = spotifyApi.authorizationCode(authorizationCode).build().execute();

        spotifyApi.setAccessToken(credentials.getAccessToken());
        spotifyApi.setRefreshToken(credentials.getRefreshToken());

        System.out.println("Autentificare realizata cu succes!");
        System.out.println("Access Token generat. Putem controla Spotify!");

        return spotifyApi;
    }
}