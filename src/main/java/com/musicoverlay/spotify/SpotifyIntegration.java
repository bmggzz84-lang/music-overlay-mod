package com.musicoverlay.spotify;

import com.musicoverlay.MusicOverlayMod;
import com.musicoverlay.api.MusicProvider;
import com.musicoverlay.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;

import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Spotify Integration using Web API
 * Register your app at: https://developer.spotify.com/dashboard
 */
public class SpotifyIntegration implements MusicProvider {

    // TODO: Replace with your actual credentials from Spotify Developer Dashboard
    private static final String CLIENT_ID = "YOUR_SPOTIFY_CLIENT_ID";
    private static final String CLIENT_SECRET = "YOUR_SPOTIFY_CLIENT_SECRET";
    private static final String REDIRECT_URI = "http://localhost:8888/callback";
    private static final String AUTH_URL = "https://accounts.spotify.com/authorize";
    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final String API_URL = "https://api.spotify.com/v1";

    private boolean connected = false;
    private PlaybackInfo lastPlaybackInfo;
    private ScheduledExecutorService updateScheduler;
    private String accessToken;
    private String refreshToken;

    public SpotifyIntegration() {
        loadSavedTokens();
    }

    private void loadSavedTokens() {
        ModConfig config = ModConfig.get();
        if (config.spotifyAccessToken != null && !config.spotifyAccessToken.isEmpty()) {
            this.accessToken = config.spotifyAccessToken;
            this.refreshToken = config.spotifyRefreshToken;

            if (System.currentTimeMillis() > config.spotifyTokenExpiry) {
                refreshAccessToken();
            } else {
                connected = true;
                startUpdateLoop();
            }
        }
    }

    @Override
    public void connect() {
        if (needsAuthentication()) {
            try {
                String scope = URLEncoder.encode("user-read-currently-playing user-read-playback-state user-modify-playback-state", StandardCharsets.UTF_8);
                String authUrl = AUTH_URL + "?"
                        + "client_id=" + CLIENT_ID
                        + "&response_type=code"
                        + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8)
                        + "&scope=" + scope;

                Util.getOperatingSystem().open(URI.create(authUrl));
                MusicOverlayMod.LOGGER.info("Opened browser for Spotify authorization");

                // In a real implementation, you'd need a local HTTP server to receive the callback
                // For now, the user would need to manually input the auth code
            } catch (Exception e) {
                MusicOverlayMod.LOGGER.error("Failed to open browser", e);
            }
        }
    }

    @Override
    public void disconnect() {
        connected = false;
        if (updateScheduler != null) {
            updateScheduler.shutdown();
        }

        ModConfig config = ModConfig.get();
        config.spotifyAccessToken = "";
        config.spotifyRefreshToken = "";
        config.spotifyTokenExpiry = 0;
        ModConfig.save();
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public PlaybackInfo getCurrentPlayback() {
        return lastPlaybackInfo;
    }

    @Override
    public void nextTrack() {
        if (!connected) return;
        makeApiRequest("POST", "/me/player/next", null);
    }

    @Override
    public void previousTrack() {
        if (!connected) return;
        makeApiRequest("POST", "/me/player/previous", null);
    }

    @Override
    public void togglePlayPause() {
        if (!connected) return;

        PlaybackInfo current = getCurrentPlayback();
        if (current != null && current.isPlaying()) {
            makeApiRequest("PUT", "/me/player/pause", null);
        } else {
            makeApiRequest("PUT", "/me/player/play", null);
        }
    }

    @Override
    public String getServiceName() {
        return "Spotify";
    }

    @Override
    public void authenticate(String authCode) {
        try {
            String credentials = java.util.Base64.getEncoder()
                    .encodeToString((CLIENT_ID + ":" + CLIENT_SECRET).getBytes(StandardCharsets.UTF_8));

            String body = "grant_type=authorization_code"
                    + "&code=" + URLEncoder.encode(authCode, StandardCharsets.UTF_8)
                    + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8);

            HttpURLConnection conn = (HttpURLConnection) new URL(TOKEN_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + credentials);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            if (conn.getResponseCode() == 200) {
                String response = readResponse(conn);
                parseAndSaveTokens(response);
                connected = true;
                startUpdateLoop();
                MusicOverlayMod.LOGGER.info("Successfully authenticated with Spotify");
            } else {
                MusicOverlayMod.LOGGER.error("Failed to authenticate: " + conn.getResponseCode());
            }
        } catch (Exception e) {
            MusicOverlayMod.LOGGER.error("Authentication failed", e);
        }
    }

    @Override
    public boolean needsAuthentication() {
        return !connected || accessToken == null || accessToken.isEmpty();
    }

    private void refreshAccessToken() {
        if (refreshToken == null || refreshToken.isEmpty()) {
            connected = false;
            return;
        }

        try {
            String credentials = java.util.Base64.getEncoder()
                    .encodeToString((CLIENT_ID + ":" + CLIENT_SECRET).getBytes(StandardCharsets.UTF_8));

            String body = "grant_type=refresh_token&refresh_token=" + refreshToken;

            HttpURLConnection conn = (HttpURLConnection) new URL(TOKEN_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + credentials);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            if (conn.getResponseCode() == 200) {
                String response = readResponse(conn);
                parseAndSaveTokens(response);
                connected = true;
            } else {
                connected = false;
            }
        } catch (Exception e) {
            MusicOverlayMod.LOGGER.error("Failed to refresh token", e);
            connected = false;
        }
    }

    private void startUpdateLoop() {
        if (updateScheduler != null) {
            updateScheduler.shutdown();
        }

        updateScheduler = Executors.newSingleThreadScheduledExecutor();
        updateScheduler.scheduleAtFixedRate(
                this::updatePlaybackInfo,
                0,
                ModConfig.get().updateInterval,
                TimeUnit.MILLISECONDS
        );
    }

    private void updatePlaybackInfo() {
        if (!connected) return;

        try {
            if (System.currentTimeMillis() > ModConfig.get().spotifyTokenExpiry) {
                refreshAccessToken();
            }

            String response = makeApiRequest("GET", "/me/player/currently-playing", null);
            if (response != null && !response.isEmpty()) {
                parsePlaybackInfo(response);
            }
        } catch (Exception e) {
            MusicOverlayMod.LOGGER.debug("Failed to update playback", e);
        }
    }

    private void parsePlaybackInfo(String json) {
        try {
            // Simple JSON parsing without external libraries
            boolean isPlaying = json.contains("\"is_playing\":true");

            String trackName = extractJsonValue(json, "\"name\":");
            String artistName = extractJsonValue(json, "\"name\":", json.indexOf("\"artists\":"));
            String albumName = extractJsonValue(json, "\"name\":", json.indexOf("\"album\":"));

            int progressMs = extractIntValue(json, "\"progress_ms\":");
            int durationMs = extractIntValue(json, "\"duration_ms\":");

            String albumArtUrl = "";
            int imagesIndex = json.indexOf("\"images\":");
            if (imagesIndex > 0) {
                albumArtUrl = extractJsonValue(json, "\"url\":", imagesIndex);
            }

            lastPlaybackInfo = new PlaybackInfo(
                    trackName, artistName, albumName,
                    isPlaying, progressMs, durationMs,
                    albumArtUrl, false
            );
        } catch (Exception e) {
            MusicOverlayMod.LOGGER.error("Failed to parse playback info", e);
        }
    }

    private String makeApiRequest(String method, String endpoint, String body) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(API_URL + endpoint).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);

            if (body != null && !body.isEmpty()) {
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 204) {
                return responseCode == 200 ? readResponse(conn) : "";
            } else if (responseCode == 401) {
                refreshAccessToken();
            }
        } catch (Exception e) {
            MusicOverlayMod.LOGGER.debug("API request failed", e);
        }
        return null;
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    private void parseAndSaveTokens(String json) {
        String accessToken = extractJsonValue(json, "\"access_token\":");
        String refreshToken = extractJsonValue(json, "\"refresh_token\":");
        int expiresIn = extractIntValue(json, "\"expires_in\":");

        this.accessToken = accessToken;
        if (!refreshToken.isEmpty()) {
            this.refreshToken = refreshToken;
        }

        ModConfig config = ModConfig.get();
        config.spotifyAccessToken = accessToken;
        config.spotifyRefreshToken = this.refreshToken;
        config.spotifyTokenExpiry = System.currentTimeMillis() + (expiresIn * 1000);
        ModConfig.save();
    }

    // Simple JSON value extraction
    private String extractJsonValue(String json, String key) {
        return extractJsonValue(json, key, 0);
    }

    private String extractJsonValue(String json, String key, int startIndex) {
        int index = json.indexOf(key, startIndex);
        if (index < 0) return "";

        index = json.indexOf("\"", index + key.length());
        if (index < 0) return "";

        int endIndex = json.indexOf("\"", index + 1);
        if (endIndex < 0) return "";

        return json.substring(index + 1, endIndex).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private int extractIntValue(String json, String key) {
        int index = json.indexOf(key);
        if (index < 0) return 0;

        index += key.length();
        int endIndex = json.indexOf(",", index);
        if (endIndex < 0) endIndex = json.indexOf("}", index);
        if (endIndex < 0) endIndex = json.length();

        try {
            return Integer.parseInt(json.substring(index, endIndex).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
