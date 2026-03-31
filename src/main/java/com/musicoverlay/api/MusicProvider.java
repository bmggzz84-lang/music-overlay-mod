package com.musicoverlay.api;

import java.awt.image.BufferedImage;

public interface MusicProvider {
    /**
     * Connect to the music service
     */
    void connect();

    /**
     * Disconnect from the music service
     */
    void disconnect();

    /**
     * Check if connected and authenticated
     */
    boolean isConnected();

    /**
     * Get current playback information
     */
    PlaybackInfo getCurrentPlayback();

    /**
     * Skip to next track
     */
    void nextTrack();

    /**
     * Go to previous track
     */
    void previousTrack();

    /**
     * Toggle play/pause
     */
    void togglePlayPause();

    /**
     * Get the service name
     */
    String getServiceName();

    /**
     * Authenticate with OAuth
     */
    void authenticate(String authCode);

    /**
     * Check if authentication is needed
     */
    boolean needsAuthentication();

    class PlaybackInfo {
        private final String trackName;
        private final String artistName;
        private final String albumName;
        private final boolean isPlaying;
        private final int progressMs;
        private final int durationMs;
        private final String albumArtUrl;
        private final boolean isLiked;

        public PlaybackInfo(String trackName, String artistName, String albumName,
                           boolean isPlaying, int progressMs, int durationMs,
                           String albumArtUrl, boolean isLiked) {
            this.trackName = trackName;
            this.artistName = artistName;
            this.albumName = albumName;
            this.isPlaying = isPlaying;
            this.progressMs = progressMs;
            this.durationMs = durationMs;
            this.albumArtUrl = albumArtUrl;
            this.isLiked = isLiked;
        }

        public String getTrackName() { return trackName; }
        public String getArtistName() { return artistName; }
        public String getAlbumName() { return albumName; }
        public boolean isPlaying() { return isPlaying; }
        public int getProgressMs() { return progressMs; }
        public int getDurationMs() { return durationMs; }
        public String getAlbumArtUrl() { return albumArtUrl; }
        public boolean isLiked() { return isLiked; }

        public int getProgressPercent() {
            if (durationMs == 0) return 0;
            return (progressMs * 100) / durationMs;
        }

        public String getFormattedProgress() {
            return formatTime(progressMs);
        }

        public String getFormattedDuration() {
            return formatTime(durationMs);
        }

        private String formatTime(int ms) {
            int seconds = ms / 1000;
            int minutes = seconds / 60;
            seconds = seconds % 60;
            return String.format("%d:%02d", minutes, seconds);
        }
    }
}
