package com.musicoverlay.auth;

import com.musicoverlay.MusicOverlayMod;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Simple HTTP server to handle OAuth callbacks from Spotify and Tidal
 */
public class AuthServer {
    private HttpServer server;
    private Consumer<String> spotifyCallback;
    private Consumer<String> tidalCallback;

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(8888), 0);

        // Spotify callback endpoint
        server.createContext("/callback", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String query = exchange.getRequestURI().getQuery();
                Map<String, String> params = parseQuery(query);

                String response = "<!DOCTYPE html>"
                        + "<html><head><style>"
                        + "body{font-family:Arial,sans-serif;text-align:center;padding:50px;background:#1a1a1a;color:#fff}"
                        + ".success{color:#1db954;font-size:24px;margin:20px}"
                        + ".error{color:#ff4444;font-size:24px;margin:20px}"
                        + "</style></head><body>";

                if (params.containsKey("code")) {
                    String code = params.get("code");

                    // Determine which service based on state or referrer
                    if (spotifyCallback != null) {
                        spotifyCallback.accept(code);
                        response += "<div class='success'>Spotify authorization successful!</div>"
                                + "<p>You can close this window and return to Minecraft.</p>";
                    } else {
                        response += "<div class='error'>No callback handler registered.</div>";
                    }
                } else if (params.containsKey("error")) {
                    response += "<div class='error'>Authorization failed: " + params.get("error") + "</div>";
                } else {
                    response += "<div class='error'>Invalid request.</div>";
                }

                response += "</body></html>";

                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        // Tidal callback endpoint (different port)
        server.createContext("/tidal", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String query = exchange.getRequestURI().getQuery();
                Map<String, String> params = parseQuery(query);

                String response = "<!DOCTYPE html>"
                        + "<html><head><style>"
                        + "body{font-family:Arial,sans-serif;text-align:center;padding:50px;background:#1a1a1a;color:#fff}"
                        + ".success{color:#00ffff;font-size:24px;margin:20px}"
                        + ".error{color:#ff4444;font-size:24px;margin:20px}"
                        + "</style></head><body>";

                if (params.containsKey("code")) {
                    String code = params.get("code");

                    if (tidalCallback != null) {
                        tidalCallback.accept(code);
                        response += "<div class='success'>TIDAL authorization successful!</div>"
                                + "<p>You can close this window and return to Minecraft.</p>";
                    } else {
                        response += "<div class='error'>No callback handler registered.</div>";
                    }
                } else if (params.containsKey("error")) {
                    response += "<div class='error'>Authorization failed: " + params.get("error") + "</div>";
                } else {
                    response += "<div class='error'>Invalid request.</div>";
                }

                response += "</body></html>";

                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        server.setExecutor(null);
        server.start();
        MusicOverlayMod.LOGGER.info("Auth server started on port 8888");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    public void setSpotifyCallback(Consumer<String> callback) {
        this.spotifyCallback = callback;
    }

    public void setTidalCallback(Consumer<String> callback) {
        this.tidalCallback = callback;
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0) {
                    params.put(pair.substring(0, idx), pair.substring(idx + 1));
                }
            }
        }
        return params;
    }
}
