#!/bin/bash

echo "Building Branch Messaging Android App..."

# Clean previous builds
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Check if build was successful
if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo "📱 APK location: app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "To install on device/emulator:"
    echo "adb install app/build/outputs/apk/debug/app-debug.apk"
else
    echo "❌ Build failed!"
    exit 1
fi