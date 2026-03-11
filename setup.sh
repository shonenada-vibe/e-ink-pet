#!/bin/bash
set -e

echo "=== Digital Pet - Environment Setup ==="

# Check for Java (required for Android/Gradle)
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed."
    echo "Please install JDK 17+:"
    echo "  macOS: brew install openjdk@17"
    echo "  Linux: sudo apt install openjdk-17-jdk"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
echo "Found Java version: $JAVA_VERSION"

if [ "$JAVA_VERSION" -lt 17 ] 2>/dev/null; then
    echo "WARNING: Java 17+ is recommended. Current version may cause issues."
fi

# Check for ANDROID_HOME / ANDROID_SDK_ROOT
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    # Try common locations
    if [ -d "$HOME/Library/Android/sdk" ]; then
        export ANDROID_HOME="$HOME/Library/Android/sdk"
    elif [ -d "$HOME/Android/Sdk" ]; then
        export ANDROID_HOME="$HOME/Android/Sdk"
    else
        echo "WARNING: ANDROID_HOME is not set and Android SDK was not found in common locations."
        echo "Please install Android SDK or set ANDROID_HOME environment variable."
        echo "  Android Studio: https://developer.android.com/studio"
        echo "  Command-line tools: https://developer.android.com/studio#command-tools"
    fi
fi

if [ -n "$ANDROID_HOME" ]; then
    echo "Android SDK: $ANDROID_HOME"
fi

# Create local.properties if it doesn't exist
if [ ! -f "local.properties" ] && [ -n "$ANDROID_HOME" ]; then
    echo "sdk.dir=$ANDROID_HOME" > local.properties
    echo "Created local.properties with sdk.dir=$ANDROID_HOME"
fi

# Make gradlew executable if it exists
if [ -f "gradlew" ]; then
    chmod +x gradlew
    echo "Made gradlew executable"
fi

# Create PROGRESS directory
mkdir -p PROGRESS

# Try to build
echo ""
echo "=== Attempting project build ==="
if [ -f "gradlew" ]; then
    ./gradlew assembleDebug --no-daemon 2>&1 || {
        echo ""
        echo "Build failed. This is expected if the project scaffold hasn't been created yet."
        echo "Run task 001-project-scaffold first."
    }
else
    echo "No gradlew found. The project scaffold needs to be created first (task 001-project-scaffold)."
fi

echo ""
echo "=== Setup complete ==="
