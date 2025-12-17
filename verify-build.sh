#!/bin/bash

echo "🔍 Verifying Branch Messaging Android Project..."
echo ""

# Check if required files exist
echo "📁 Checking project structure..."

required_files=(
    "app/build.gradle.kts"
    "app/src/main/AndroidManifest.xml"
    "app/src/main/java/com/branch/messaging/MainActivity.kt"
    "app/src/main/java/com/branch/messaging/BranchMessagingApplication.kt"
    "settings.gradle.kts"
    "build.gradle.kts"
)

for file in "${required_files[@]}"; do
    if [ -f "$file" ]; then
        echo "✅ $file"
    else
        echo "❌ $file (missing)"
    fi
done

echo ""
echo "🏗️ Project structure verification complete!"
echo ""
echo "📱 To build the APK:"
echo "   ./gradlew assembleDebug"
echo ""
echo "🧪 To run tests:"
echo "   ./gradlew test"
echo ""
echo "📦 APK will be generated at:"
echo "   app/build/outputs/apk/debug/app-debug.apk"