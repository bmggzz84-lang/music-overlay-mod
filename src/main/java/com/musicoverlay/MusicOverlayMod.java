package com.musicoverlay;

import com.musicoverlay.api.MusicProvider;
import com.musicoverlay.auth.AuthServer;
import com.musicoverlay.config.ModConfig;
import com.musicoverlay.gui.AuthScreen;
import com.musicoverlay.hud.MusicOverlayRenderer;
import com.musicoverlay.spotify.SpotifyIntegration;
import com.musicoverlay.tidal.TidalIntegration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MusicOverlayMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("musicoverlay");
    public static final String MOD_ID = "musicoverlay";

    private static MusicOverlayMod instance;
    private SpotifyIntegration spotifyIntegration;
    private TidalIntegration tidalIntegration;
    private MusicProvider currentProvider;
    private MusicOverlayRenderer renderer;
    private AuthServer authServer;

    public static KeyBinding toggleOverlayKey;
    public static KeyBinding openConfigKey;
    public static KeyBinding nextTrackKey;
    public static KeyBinding previousTrackKey;
    public static KeyBinding playPauseKey;

    @Override
    public void onInitializeClient() {
        instance = this;

        LOGGER.info("Initializing Music Overlay Mod");

        // Load config
        ModConfig.load();

        // Initialize auth server
        try {
            authServer = new AuthServer();
            authServer.start();
        } catch (Exception e) {
            LOGGER.error("Failed to start auth server", e);
        }

        // Initialize integrations
        spotifyIntegration = new SpotifyIntegration();
        tidalIntegration = new TidalIntegration();

        // Set up callbacks for OAuth
        if (authServer != null) {
            authServer.setSpotifyCallback(code -> {
                MinecraftClient.getInstance().execute(() -> {
                    spotifyIntegration.authenticate(code);
                });
            });

            authServer.setTidalCallback(code -> {
                MinecraftClient.getInstance().execute(() -> {
                    tidalIntegration.authenticate(code);
                });
            });
        }

        // Set default provider
        currentProvider = spotifyIntegration;

        // Initialize renderer
        renderer = new MusicOverlayRenderer(this);

        // Register keybindings
        registerKeybindings();

        // Register HUD renderer
        HudRenderCallback.EVENT.register(renderer::render);

        // Register tick event for key handling
        ClientTickEvents.END_CLIENT_TICK.register(client -> handleKeys());

        LOGGER.info("Music Overlay Mod initialized");
    }

    private void registerKeybindings() {
        toggleOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.musicoverlay.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.musicoverlay.general"
        ));

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.musicoverlay.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.musicoverlay.general"
        ));

        nextTrackKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.musicoverlay.next",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_BRACKET,
                "category.musicoverlay.general"
        ));

        previousTrackKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.musicoverlay.previous",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_BRACKET,
                "category.musicoverlay.general"
        ));

        playPauseKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.musicoverlay.playpause",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "category.musicoverlay.general"
        ));
    }

    private void handleKeys() {
        if (toggleOverlayKey.wasPressed()) {
            ModConfig.get().enabled = !ModConfig.get().enabled;
            ModConfig.save();
        }

        if (openConfigKey.wasPressed()) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                client.setScreen(new AuthScreen(client.currentScreen, this));
            });
        }

        if (nextTrackKey.wasPressed()) {
            if (currentProvider != null && currentProvider.isConnected()) {
                currentProvider.nextTrack();
            }
        }

        if (previousTrackKey.wasPressed()) {
            if (currentProvider != null && currentProvider.isConnected()) {
                currentProvider.previousTrack();
            }
        }

        if (playPauseKey.wasPressed()) {
            if (currentProvider != null && currentProvider.isConnected()) {
                currentProvider.togglePlayPause();
            }
        }
    }

    public void setProvider(ProviderType type) {
        switch (type) {
            case SPOTIFY:
                currentProvider = spotifyIntegration;
                break;
            case TIDAL:
                currentProvider = tidalIntegration;
                break;
        }
    }

    public MusicProvider getCurrentProvider() {
        return currentProvider;
    }

    public SpotifyIntegration getSpotifyIntegration() {
        return spotifyIntegration;
    }

    public TidalIntegration getTidalIntegration() {
        return tidalIntegration;
    }

    public static MusicOverlayMod getInstance() {
        return instance;
    }

    public enum ProviderType {
        SPOTIFY,
        TIDAL
    }
}
