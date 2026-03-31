package com.musicoverlay.gui;

import com.musicoverlay.MusicOverlayMod;
import com.musicoverlay.api.MusicProvider;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Screen for authenticating with music services
 */
public class AuthScreen extends Screen {
    private final Screen parent;
    private final MusicOverlayMod mod;

    private ButtonWidget spotifyButton;
    private ButtonWidget tidalButton;
    private TextFieldWidget codeField;

    public AuthScreen(Screen parent, MusicOverlayMod mod) {
        super(Text.literal("Music Overlay - Authentication"));
        this.parent = parent;
        this.mod = mod;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Spotify section
        addDrawableChild(ButtonWidget.builder(
                Text.literal(getSpotifyButtonText()),
                button -> toggleSpotify()
        ).dimensions(centerX - 100, centerY - 60, 200, 20).build());

        // Tidal section
        addDrawableChild(ButtonWidget.builder(
                Text.literal(getTidalButtonText()),
                button -> toggleTidal()
        ).dimensions(centerX - 100, centerY - 20, 200, 20).build());

        // Auth code input
        codeField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100, centerY + 30, 200, 20,
                Text.literal("Paste auth code here")
        );
        codeField.setPlaceholder("Paste auth code here");
        this.addSelectableChild(codeField);

        // Submit button
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Submit Code"),
                button -> submitCode()
        ).dimensions(centerX - 50, centerY + 60, 100, 20).build());

        // Back button
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> close()
        ).dimensions(centerX - 50, centerY + 100, 100, 20).build());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        // Title
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                centerX, 30, 0xFFFFFF
        );

        // Instructions
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Click a service to open browser authorization"),
                centerX, 60, 0xAAAAAA
        );

        codeField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return codeField.charTyped(chr, modifiers) || super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return codeField.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    private String getSpotifyButtonText() {
        if (mod.getSpotifyIntegration().isConnected()) {
            return "Spotify: Connected ✓";
        }
        return "Connect Spotify";
    }

    private String getTidalButtonText() {
        if (mod.getTidalIntegration().isConnected()) {
            return "TIDAL: Connected ✓";
        }
        return "Connect TIDAL";
    }

    private void toggleSpotify() {
        if (mod.getSpotifyIntegration().isConnected()) {
            mod.getSpotifyIntegration().disconnect();
        } else {
            mod.getSpotifyIntegration().connect();
        }
        this.init(); // Refresh buttons
    }

    private void toggleTidal() {
        if (mod.getTidalIntegration().isConnected()) {
            mod.getTidalIntegration().disconnect();
        } else {
            mod.getTidalIntegration().connect();
        }
        this.init();
    }

    private void submitCode() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) return;

        // Try Spotify first
        if (mod.getSpotifyIntegration().needsAuthentication()) {
            mod.getSpotifyIntegration().authenticate(code);
            codeField.setText("");
            this.init();
            return;
        }

        // Then Tidal
        if (mod.getTidalIntegration().needsAuthentication()) {
            mod.getTidalIntegration().authenticate(code);
            codeField.setText("");
            this.init();
        }
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }
}
