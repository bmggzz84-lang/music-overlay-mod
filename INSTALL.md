# Installation Guide - Music Overlay Mod

## Quick Start

### 1. Prerequisites
- Minecraft 1.20.1
- Fabric Loader (download from https://fabricmc.net/)
- Java 17 or higher

### 2. Install Dependencies
Download and install these mods:
- **Fabric API**: https://www.curseforge.com/minecraft/mc-mods/fabric-api
- **Cloth Config API**: https://www.curseforge.com/minecraft/mc-mods/cloth-config
- **Mod Menu** (optional): https://www.curseforge.com/minecraft/mc-mods/modmenu

### 3. Build the Mod

```bash
# Option 1: Automatic setup (recommended for first time)
./setup-credentials.sh
./build.sh

# Option 2: Manual setup
# Edit src/main/java/com/musicoverlay/spotify/SpotifyIntegration.java
# Edit src/main/java/com/musicoverlay/tidal/TidalIntegration.java
# Replace YOUR_SPOTIFY_CLIENT_ID, etc. with your actual credentials
./gradlew build
```

### 4. Install
Copy `build/libs/music-overlay-1.0.0.jar` to your `.minecraft/mods` folder.

## Getting API Credentials

### Spotify
1. Visit https://developer.spotify.com/dashboard
2. Log in or create an account
3. Click "Create App"
4. Fill in the details:
   - App name: "Minecraft Music Overlay"
   - Redirect URI: `http://localhost:8888/callback`
5. Save your Client ID and Client Secret

### Tidal
1. Visit https://developer.tidal.com/
2. Create a developer account
3. Create a new application
4. Set Redirect URI to: `http://localhost:8889/callback`
5. Save your credentials

## Usage

| Key | Action |
|-----|--------|
| `M` | Toggle overlay visibility |
| `[` | Previous track |
| `]` | Next track |
| `P` | Play/Pause |

## Troubleshooting

**Mod not showing up?**
- Check that all dependencies are installed
- Verify you're using Minecraft 1.20.1

**Can't connect to Spotify/Tidal?**
- Verify your credentials are correct
- Make sure the redirect URIs match exactly
- Check that the auth server started (port 8888/8889)

**Overlay not appearing?**
- Press `M` to toggle visibility
- Check Mod Config settings (Mod Menu)
- Ensure you're logged into the service

## Support

For issues or questions, check the README.md or create an issue on GitHub.
