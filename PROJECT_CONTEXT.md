# Digital Pet - Project Context

## Overview
A black-and-white pixel-style virtual pet Android game, inspired by classic Tamagotchi devices. Designed specifically for e-ink (ink screen) Android devices with optimized rendering for slow-refresh displays.

## Target Device
- Android e-ink/ink screen devices (e.g., Boox, Kindle-like tablets)
- Screen characteristics: black and white only, no grayscale, slow refresh rate (~1-2 FPS practical)
- Touch input supported

## Design Principles
1. **Pure black and white** - No grayscale, no anti-aliasing. Every pixel is either on or off.
2. **Minimal screen refreshes** - E-ink displays are slow. Only redraw when state changes, never animate continuously.
3. **Large pixel art** - Use a virtual pixel grid (e.g., 64x64 logical pixels scaled up) for chunky retro aesthetics.
4. **Simple interaction** - Tap-based menu navigation, no gestures or drag operations.
5. **Battery friendly** - E-ink devices excel at low power. The game should sleep between interactions.

## Game Features

### Core Pet Mechanics
- **Pet Lifecycle**: Egg -> Baby -> Child -> Teen -> Adult -> Elder
- **Stats**: Hunger, Happiness, Cleanliness, Energy (each 0-100)
- **Stat Decay**: Stats decrease over real time (even when app is closed, via background calculation)
- **Evolution**: Pet evolves based on care quality (good care = healthy evolution, neglect = sickly forms)

### Player Actions
- **Feed**: Choose from different food items to restore hunger
- **Play**: Simple mini-interactions (e.g., tap-based catch game) to boost happiness
- **Clean**: Bathe the pet when cleanliness drops, one-tap action
- **Sleep**: Put pet to bed to restore energy (takes real time)
- **Medicine**: Cure sickness when pet is ill from neglect

### Status & UI
- **Main Screen**: Pet sprite centered, status icons along top edge, action menu at bottom
- **Status Screen**: Detailed stat bars (drawn as pixel blocks)
- **Menu Navigation**: Bottom bar with icons: Feed, Play, Clean, Sleep, Status, Settings
- **Notifications**: Android notifications when pet needs attention (optional)

### Pet Visuals (Pixel Art)
- All sprites are black-and-white bitmap arrays
- Pet has idle, eating, sleeping, playing, sick, and happy animation frames
- "Animation" = 2-3 frames toggled on state change (not continuous)
- Poop sprites appear on screen when cleanliness is low

### Persistence
- Pet state saved to local SharedPreferences or Room database
- Time-based stat decay calculated on app resume (catch-up mechanic)
- Single save slot

### Death & Restart
- If any stat hits 0 for extended time, pet becomes sick
- If sickness is untreated, pet dies
- Death screen with gravestone pixel art
- Option to start a new egg

## Tech Stack

### Platform
- **Language**: Kotlin
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 34 (Android 14)
- **Build System**: Gradle with Kotlin DSL

### Architecture
- **Pattern**: MVVM (Model-View-ViewModel)
- **Rendering**: Custom `View` with `Canvas` drawing (NOT Jetpack Compose - better control for pixel-perfect rendering)
- **Local Storage**: SharedPreferences for pet state, Room for historical data (optional)
- **Background**: WorkManager for stat decay notifications
- **DI**: Manual dependency injection (project is small, no need for Dagger/Hilt)

### Project Structure
```
app/
  src/
    main/
      java/com/shonenada/pet/
        model/          # Pet data models, enums
        viewmodel/      # GameViewModel
        view/           # Custom Canvas views, Activities
        renderer/       # Sprite rendering, pixel art data
        engine/         # Game logic, stat decay, evolution
        storage/        # Save/load pet state
        util/           # Constants, helpers
      res/
        layout/         # Minimal XML layouts
        values/         # Strings, dimensions
        drawable/       # App icon only (all game art is code-drawn)
```

### E-ink Optimization Strategy
- Use `View.invalidate()` only on state change, never on timer
- Avoid transparency and alpha blending
- Use `Paint` with `isAntiAlias = false` for sharp pixel edges
- Request full e-ink refresh mode via system APIs where available
- Dark-on-light rendering (black pixels on white background)

## Coding Conventions

### Kotlin Style
- Follow official Kotlin coding conventions
- Use `data class` for models
- Use `sealed class` for state representations
- Prefer `val` over `var`
- Use coroutines for async work (not RxJava)

### Naming
- Files: PascalCase (e.g., `GameViewModel.kt`)
- Classes: PascalCase
- Functions/variables: camelCase
- Constants: SCREAMING_SNAKE_CASE
- Packages: lowercase

### Code Organization
- One class per file (except small related data classes)
- Keep functions under 30 lines where possible
- Document public APIs with KDoc
- No wildcard imports

### Testing
- Unit tests with JUnit 5
- Use `kotlinx-coroutines-test` for coroutine testing
- Test game logic (stat decay, evolution) thoroughly
- UI testing optional (e-ink rendering is hard to test automatically)

### Git
- Commit messages follow Google convention: `type: short description`
- Types: feat, fix, refactor, test, docs, chore
- One logical change per commit
