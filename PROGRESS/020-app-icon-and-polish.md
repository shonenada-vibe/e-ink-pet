## 2026-03-11 - Task: Create app icon and final polish

### What was done:
- Replaced `ic_launcher_foreground.xml` with a pixel-art pet face (rounded head, dot eyes, pixel smile)
- Updated `ic_launcher.xml` (pre-v26 fallback) with matching pet face on white background
- Created `ic_launcher_round.xml` for round adaptive icon support
- App name was already set to "Digital Pet" in strings.xml
- Added `TITLE` screen to `GameScreen` enum
- Added `drawTitleScreen()` to `PetGameView` showing the ADULT sprite as mascot, "DIGITAL PET" title text, and "TAP TO START" prompt
- Title screen shows on first launch (tracked via SharedPreferences `has_launched_before` flag)
- Tapping title screen transitions immediately to main game screen
- Added back button handling via `OnBackPressedCallback`: sub-screens return to MAIN, MAIN exits app
- Screen rotation already locked to portrait in AndroidManifest
- All transitions are instant swaps (no animation) — appropriate for e-ink
- Updated `GameViewTest` to account for new TITLE screen enum entry

### Testing:
- `make build` — BUILD SUCCESSFUL
- `make test` — 103 tests passed, 0 failed
- `make lint` — BUILD SUCCESSFUL

### Notes:
- The title screen reuses the existing ADULT sprite as the mascot logo to keep things simple
- First-launch flag uses the same `digital_pet_settings` SharedPreferences as the notification toggle
- Back button uses the modern `OnBackPressedDispatcher` API instead of deprecated `onBackPressed()`
