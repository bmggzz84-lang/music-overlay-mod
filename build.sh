#!/bin/bash

# Build script for Music Overlay Mod
# This script compiles the mod and prepares it for distribution

set -e

echo "=========================================="
echo "Music Overlay Mod - Build Script"
echo "=========================================="
echo ""

# Check Java version
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" != "17" ] && [ "$JAVA_VERSION" != "21" ]; then
    echo "WARNING: Java $JAVA_VERSION detected. Java 17 or 21 is recommended."
    read -p "Continue anyway? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Make gradlew executable
chmod +x gradlew

echo "Cleaning previous builds..."
./gradlew clean

echo ""
echo "Building mod..."
./gradlew build

echo ""
echo "=========================================="
echo "Build completed successfully!"
echo "=========================================="
echo ""
echo "Your mod file is located at:"
echo "  build/libs/music-overlay-1.0.0.jar"
echo ""
echo "Installation instructions:"
echo "1. Install Fabric Loader for Minecraft 1.20.1"
echo "2. Install Fabric API"
echo "3. Install Cloth Config API"
echo "4. Install Mod Menu (optional)"
echo "5. Copy the mod file to your mods folder"
echo ""
echo "Don't forget to configure your Spotify/Tidal credentials!"
echo "See README.md for instructions."
