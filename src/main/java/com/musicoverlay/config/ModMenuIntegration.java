package com.musicoverlay.config;

import com.musicoverlay.MusicOverlayMod;
import com.musicoverlay.gui.AuthScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new AuthScreen(parent, MusicOverlayMod.getInstance());
    }
}
