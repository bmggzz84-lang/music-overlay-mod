#!/bin/bash

# Setup script to help configure Spotify and Tidal credentials

echo "=========================================="
echo "Music Overlay - Credential Setup"
echo "=========================================="
echo ""

SPOTIFY_CONFIG="src/main/java/com/musicoverlay/spotify/SpotifyIntegration.java"
TIDAL_CONFIG="src/main/java/com/musicoverlay/tidal/TidalIntegration.java"

echo "This script will help you configure your API credentials."
echo ""

# Spotify setup
echo "--- SPOTIFY SETUP ---"
echo "1. Go to: https://developer.spotify.com/dashboard"
echo "2. Log in with your Spotify account"
echo "3. Click 'Create App'"
echo "4. Set Redirect URI to: http://localhost:8888/callback"
echo "5. Copy your Client ID and Client Secret"
echo ""

read -p "Do you want to configure Spotify now? (y/n): " configure_spotify

if [[ $configure_spotify =~ ^[Yy]$ ]]; then
    read -p "Enter your Spotify Client ID: " spotify_client_id
    read -p "Enter your Spotify Client Secret: " spotify_client_secret

    if [ -n "$spotify_client_id" ] && [ -n "$spotify_client_secret" ]; then
        sed -i "s/YOUR_SPOTIFY_CLIENT_ID/$spotify_client_id/g" $SPOTIFY_CONFIG
        sed -i "s/YOUR_SPOTIFY_CLIENT_SECRET/$spotify_client_secret/g" $SPOTIFY_CONFIG
        echo "Spotify credentials configured!"
    else
        echo "Skipping Spotify configuration (empty values provided)"
    fi
else
    echo "Skipping Spotify configuration"
fi

echo ""

# Tidal setup
echo "--- TIDAL SETUP ---"
echo "1. Go to: https://developer.tidal.com/"
echo "2. Create a developer account"
echo "3. Create a new app"
echo "4. Set Redirect URI to: http://localhost:8889/callback"
echo "5. Copy your Client ID and Client Secret"
echo ""

read -p "Do you want to configure Tidal now? (y/n): " configure_tidal

if [[ $configure_tidal =~ ^[Yy]$ ]]; then
    read -p "Enter your Tidal Client ID: " tidal_client_id
    read -p "Enter your Tidal Client Secret: " tidal_client_secret

    if [ -n "$tidal_client_id" ] && [ -n "$tidal_client_secret" ]; then
        sed -i "s/YOUR_TIDAL_CLIENT_ID/$tidal_client_id/g" $TIDAL_CONFIG
        sed -i "s/YOUR_TIDAL_CLIENT_SECRET/$tidal_client_secret/g" $TIDAL_CONFIG
        echo "Tidal credentials configured!"
    else
        echo "Skipping Tidal configuration (empty values provided)"
    fi
else
    echo "Skipping Tidal configuration"
fi

echo ""
echo "=========================================="
echo "Setup complete!"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Run ./build.sh to compile the mod"
echo "2. Install the mod in your Minecraft mods folder"
echo "3. Launch Minecraft and press M to toggle the overlay"
echo ""
