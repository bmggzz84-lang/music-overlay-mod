package com.musicoverlay.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import me.shedaniel.autoconfig.AutoConfig;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

@Config(name = "musicoverlay")
public class ModConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public boolean enabled = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
    public int posX = 5;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
    public int posY = 5;

    @ConfigEntry.Gui.Tooltip
    public AnchorPosition anchor = AnchorPosition.TOP_LEFT;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 50, max = 200)
    public int scale = 100;

    @ConfigEntry.Gui.Tooltip
    public boolean showAlbumArt = true;

    @ConfigEntry.Gui.Tooltip
    public boolean showProgressBar = true;

    @ConfigEntry.Gui.Tooltip
    public boolean showControls = true;

    @ConfigEntry.Gui.Tooltip
    public boolean compactMode = false;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker
    public int backgroundColor = 0x88000000;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker
    public int textColor = 0xFFFFFFFF;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.ColorPicker
    public int accentColor = 0xFF1DB954;

    @ConfigEntry.Gui.Tooltip
    public boolean hideWhenPaused = false;

    @ConfigEntry.Gui.Tooltip
    public int updateInterval = 1000;

    // Spotify OAuth tokens
    @ConfigEntry.Gui.Excluded
    public String spotifyRefreshToken = "";

    @ConfigEntry.Gui.Excluded
    public String spotifyAccessToken = "";

    @ConfigEntry.Gui.Excluded
    public long spotifyTokenExpiry = 0;

    // Tidal auth
    @ConfigEntry.Gui.Excluded
    public String tidalAuthToken = "";

    @ConfigEntry.Gui.Excluded
    public String tidalRefreshToken = "";

    @ConfigEntry.Gui.Excluded
    public long tidalTokenExpiry = 0;

    public enum AnchorPosition {
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT,
        CENTER
    }

    private static ModConfig INSTANCE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config", "musicoverlay.json");

    public static void load() {
        AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
        INSTANCE = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        // Also load from file directly for manual edits
        File configFile = CONFIG_PATH.toFile();
        if (configFile.exists()) {
            try (FileReader reader = new FileReader(configFile)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void save() {
        AutoConfig.getConfigHolder(ModConfig.class).save();

        // Also save to file
        try {
            CONFIG_PATH.getParent().toFile().mkdirs();
            try (FileWriter writer = new FileWriter(CONFIG_PATH.toFile())) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ModConfig get() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }
}
