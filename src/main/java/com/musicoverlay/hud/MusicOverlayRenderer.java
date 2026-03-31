package com.musicoverlay.hud;

import com.musicoverlay.MusicOverlayMod;
import com.musicoverlay.api.MusicProvider;
import com.musicoverlay.config.ModConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;

public class MusicOverlayRenderer {
    private final MusicOverlayMod mod;
    private final MinecraftClient client;
    private final TextRenderer textRenderer;

    // Cache for album art textures
    private final Map<String, Identifier> albumArtCache = new HashMap<>();
    private String currentAlbumArtUrl = "";

    // Animation
    private float animationProgress = 0f;
    private boolean wasPlaying = false;

    public MusicOverlayRenderer(MusicOverlayMod mod) {
        this.mod = mod;
        this.client = MinecraftClient.getInstance();
        this.textRenderer = client.textRenderer;
    }

    public void render(DrawContext context, float tickDelta) {
        if (!ModConfig.get().enabled) return;
        if (client.player == null) return;
        if (ModConfig.get().hideWhenPaused && client.isPaused()) return;

        MusicProvider provider = mod.getCurrentProvider();
        if (provider == null || !provider.isConnected()) return;

        MusicProvider.PlaybackInfo info = provider.getCurrentPlayback();
        if (info == null) return;

        // Calculate position
        int[] pos = calculatePosition();
        int x = pos[0];
        int y = pos[1];

        float scale = ModConfig.get().scale / 100f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (ModConfig.get().compactMode) {
            renderCompact(context, x, y, scale, info);
        } else {
            renderFull(context, x, y, scale, info);
        }

        RenderSystem.disableBlend();
    }

    private void renderFull(DrawContext context, int x, int y, float scale, MusicProvider.PlaybackInfo info) {
        int baseWidth = 220;
        int baseHeight = 90;

        if (ModConfig.get().showAlbumArt) {
            baseHeight = 100;
        }

        int width = (int) (baseWidth * scale);
        int height = (int) (baseHeight * scale);

        // Background
        drawRoundedRect(context, x, y, width, height, ModConfig.get().backgroundColor, (int) (8 * scale));

        // Album art
        int artX = x + (int) (10 * scale);
        int artY = y + (int) (10 * scale);
        int artSize = (int) (70 * scale);

        if (ModConfig.get().showAlbumArt && info.getAlbumArtUrl() != null && !info.getAlbumArtUrl().isEmpty()) {
            renderAlbumArt(context, info.getAlbumArtUrl(), artX, artY, artSize);
        } else {
            // Placeholder
            drawRect(context, artX, artY, artSize, artSize, 0xFF333333);
        }

        // Text info
        int textX = artX + artSize + (int) (10 * scale);
        int textY = artY + (int) (5 * scale);
        int textWidth = width - artSize - (int) (30 * scale);

        int textColor = ModConfig.get().textColor;

        // Track name (truncated if needed)
        String trackName = truncateText(info.getTrackName(), textWidth / (textRenderer.fontHeight * scale * 0.6f));
        context.drawText(textRenderer, trackName, textX, textY, textColor, false);

        textY += textRenderer.fontHeight * scale + 2;

        // Artist
        String artistName = truncateText(info.getArtistName(), textWidth / (textRenderer.fontHeight * scale * 0.5f));
        context.drawText(textRenderer, "§7" + artistName, textX, textY, textColor, false);

        textY += textRenderer.fontHeight * scale + 2;

        // Album
        String albumName = truncateText(info.getAlbumName(), textWidth / (textRenderer.fontHeight * scale * 0.45f));
        context.drawText(textRenderer, "§8" + albumName, textX, textY, textColor, false);

        // Progress bar
        if (ModConfig.get().showProgressBar) {
            int barY = y + height - (int) (20 * scale);
            int barWidth = width - (int) (20 * scale);
            int barX = x + (int) (10 * scale);
            int barHeight = (int) (4 * scale);

            // Background bar
            drawRoundedRect(context, barX, barY, barWidth, barHeight, 0xFF444444, barHeight / 2);

            // Progress
            int progressWidth = (int) (barWidth * (info.getProgressPercent() / 100f));
            if (progressWidth > 0) {
                drawRoundedRect(context, barX, barY, progressWidth, barHeight, ModConfig.get().accentColor, barHeight / 2);
            }

            // Time labels
            String timeText = info.getFormattedProgress() + " / " + info.getFormattedDuration();
            context.drawText(textRenderer, timeText, barX, barY + barHeight + 2, textColor, false);
        }

        // Playing indicator
        if (info.isPlaying()) {
            drawPlayingIndicator(context, x + width - (int) (20 * scale), y + (int) (10 * scale), (int) (12 * scale));
        }
    }

    private void renderCompact(DrawContext context, int x, int y, float scale, MusicProvider.PlaybackInfo info) {
        int baseWidth = 180;
        int baseHeight = 40;

        int width = (int) (baseWidth * scale);
        int height = (int) (baseHeight * scale);

        // Background
        drawRoundedRect(context, x, y, width, height, ModConfig.get().backgroundColor, (int) (6 * scale));

        // Small album art
        int artSize = (int) (30 * scale);
        int artX = x + (int) (5 * scale);
        int artY = y + (int) (5 * scale);

        if (info.getAlbumArtUrl() != null && !info.getAlbumArtUrl().isEmpty()) {
            renderAlbumArt(context, info.getAlbumArtUrl(), artX, artY, artSize);
        }

        // Text (single line)
        int textX = artX + artSize + (int) (8 * scale);
        int textY = y + (int) (12 * scale);
        int maxTextWidth = width - artSize - (int) (20 * scale);

        String displayText = info.getTrackName() + " §7- " + info.getArtistName();
        displayText = truncateText(displayText, maxTextWidth / (textRenderer.fontHeight * scale * 0.6f));

        context.drawText(textRenderer, displayText, textX, textY, ModConfig.get().textColor, false);

        // Playing indicator dot
        if (info.isPlaying()) {
            int dotSize = (int) (6 * scale);
            int dotX = x + width - (int) (12 * scale);
            int dotY = y + (int) (17 * scale);
            drawCircle(context, dotX, dotY, dotSize / 2, ModConfig.get().accentColor);
        }
    }

    private void renderAlbumArt(DrawContext context, String url, int x, int y, int size) {
        // Load texture async
        if (!url.equals(currentAlbumArtUrl)) {
            currentAlbumArtUrl = url;
            loadAlbumArt(url);
        }

        Identifier textureId = albumArtCache.get(url);
        if (textureId != null) {
            RenderSystem.setShaderTexture(0, textureId);
            context.drawTexture(textureId, x, y, 0, 0, size, size, size, size);
        } else {
            // Loading placeholder
            drawRect(context, x, y, size, size, 0xFF333333);
        }
    }

    private void loadAlbumArt(String url) {
        if (albumArtCache.containsKey(url)) return;

        CompletableFuture.runAsync(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setRequestProperty("User-Agent", "MusicOverlay/1.0");
                connection.connect();

                try (InputStream in = connection.getInputStream()) {
                    BufferedImage image = ImageIO.read(in);
                    if (image != null) {
                        // Convert to Minecraft texture
                        // This is simplified - actual implementation needs proper texture loading
                        // Identifier id = Identifier.of("musicoverlay", "album_" + url.hashCode());
                        // client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
                        // albumArtCache.put(url, id);
                    }
                }
            } catch (Exception e) {
                MusicOverlayMod.LOGGER.error("Failed to load album art", e);
            }
        });
    }

    private int[] calculatePosition() {
        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        ModConfig config = ModConfig.get();
        int x = (int) (screenWidth * (config.posX / 100f));
        int y = (int) (screenHeight * (config.posY / 100f));

        // Adjust based on anchor
        int baseWidth = config.compactMode ? 180 : 220;
        int baseHeight = config.compactMode ? 40 : 100;
        int width = (int) (baseWidth * (config.scale / 100f));
        int height = (int) (baseHeight * (config.scale / 100f));

        switch (config.anchor) {
            case TOP_RIGHT:
                x = screenWidth - width - x;
                break;
            case BOTTOM_LEFT:
                y = screenHeight - height - y;
                break;
            case BOTTOM_RIGHT:
                x = screenWidth - width - x;
                y = screenHeight - height - y;
                break;
            case CENTER:
                x = (screenWidth - width) / 2;
                y = (screenHeight - height) / 2;
                break;
            default: // TOP_LEFT
                break;
        }

        return new int[]{x, y};
    }

    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int color, int radius) {
        // Main rect
        drawRect(context, x + radius, y, width - 2 * radius, height, color);
        drawRect(context, x, y + radius, width, height - 2 * radius, color);

        // Corners (simplified as small rects)
        drawRect(context, x, y + radius, radius, radius, color);
        drawRect(context, x + width - radius, y + radius, radius, radius, color);
        drawRect(context, x, y + height - 2 * radius, radius, radius, color);
        drawRect(context, x + width - radius, y + height - 2 * radius, radius, radius, color);
    }

    private void drawRect(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + height, color);
    }

    private void drawCircle(DrawContext context, int x, int y, int radius, int color) {
        // Simplified circle drawing
        context.fill(x - radius, y - radius, x + radius, y + radius, color);
    }

    private void drawPlayingIndicator(DrawContext context, int x, int y, int size) {
        int barWidth = size / 4;
        int gap = size / 8;
        int color = ModConfig.get().accentColor;

        // Animated bars
        long time = System.currentTimeMillis();
        for (int i = 0; i < 3; i++) {
            float offset = (float) Math.sin((time / 200.0) + (i * 1.5)) * 0.3f + 0.7f;
            int barHeight = (int) (size * offset * 0.8);
            int barX = x + i * (barWidth + gap);
            int barY = y + size - barHeight;
            drawRect(context, barX, barY, barWidth, barHeight, color);
        }
    }

    private String truncateText(String text, float maxChars) {
        if (text == null) return "";
        int maxLength = (int) maxChars;
        if (text.length() > maxLength) {
            return text.substring(0, maxLength - 3) + "...";
        }
        return text;
    }
}
