# Digital Pet

A black-and-white pixel-style virtual pet game for Android e-ink devices. Inspired by classic Tamagotchi.

```
    ......####......
    .....######.....
    ....########....
    ...##########...
    ..############..
    ..####..######..
    ..####..######..
    ..############..
    ...##########...
    ....########....
    .....######.....
    ......####......
```

## Features

- Pure black & white pixel art (optimized for e-ink displays)
- Pet lifecycle: Egg -> Baby -> Child -> Teen -> Adult -> Elder
- Core stats: Hunger, Happiness, Cleanliness, Energy (decay in real time)
- Feed, play, clean, and put your pet to sleep
- Sickness and death mechanics if neglected
- Persistent save — your pet lives even when the app is closed

## Prerequisites

- **JDK 17+** — [Download](https://adoptium.net/)
- **Android SDK** — via [Android Studio](https://developer.android.com/studio) or [command-line tools](https://developer.android.com/studio#command-tools)

### macOS (Homebrew)

```bash
brew install openjdk@17
brew install --cask android-studio
```

### Verify installation

```bash
java -version   # Should show 17+
echo $ANDROID_HOME   # Should point to your Android SDK
```

## Setup

### 1. Generate Gradle Wrapper

The project uses Gradle 8.5 with Kotlin DSL. You need to generate the Gradle wrapper first.

**Option A: Using Android Studio**
Open the project in Android Studio — it will generate the wrapper automatically.

**Option B: Using Gradle CLI** (if installed globally)
```bash
gradle wrapper --gradle-version 8.5
```

**Option C: Manual download**
```bash
mkdir -p gradle/wrapper
# Download gradle-wrapper.jar and gradle-wrapper.properties from:
# https://github.com/gradle/gradle/tree/main/gradle/wrapper
# Or copy from any existing Android project
```

### 2. Set Android SDK path

```bash
# Create local.properties in project root
echo "sdk.dir=$ANDROID_HOME" > local.properties
```

### 3. Build

```bash
./gradlew assembleDebug
# or
make build
```

### 4. Install on device

Connect your e-ink Android device via USB with developer mode enabled:

```bash
./gradlew installDebug
# or
make install
```

## Development

```bash
make build     # Build debug APK
make test      # Run unit tests
make lint      # Run lint checks
make clean     # Clean build artifacts
make install   # Install on connected device
make run       # Build + install
```

## Project Structure

```
app/src/main/java/com/shonenada/pet/
  model/        # Data classes: Pet, PetStats, PetStage, PetMood, FoodItem
  engine/       # GameEngine: stat decay, evolution, lifecycle logic
  storage/      # PetStorage: save/load via SharedPreferences
  renderer/     # PixelRenderer + SpriteData: Canvas-based pixel art rendering
  view/         # PetGameView (custom View), MainActivity, screen enums
  viewmodel/    # GameViewModel: connects engine, storage, and view
```

## Architecture

- **Rendering**: Custom `View` + `Canvas` (not Compose) for pixel-perfect black/white control
- **Pattern**: MVVM with `LiveData`
- **Storage**: `SharedPreferences` + Gson serialization
- **E-ink optimization**: No continuous animation, `invalidate()` only on state change, `isAntiAlias = false`

## License

MIT
