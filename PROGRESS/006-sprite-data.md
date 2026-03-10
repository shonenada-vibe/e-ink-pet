## 2026-03-10 - Task: Define pixel art sprite data as boolean/bit arrays

### What was done:
- Verified SpriteData object already fully implemented with all required sprites:
  - 6 pet stage sprites (16x16): EGG, BABY, CHILD, TEEN, ADULT, ELDER
  - 4 mood overlays (8x8): HAPPY_FACE, SAD_FACE, SICK_FACE, SLEEP_ZZZ
  - 6 UI icon sprites (12x12): ICON_FEED, ICON_PLAY, ICON_CLEAN, ICON_SLEEP, ICON_STATUS, ICON_SETTINGS
  - Action sprites (12x12): MEDICINE
  - Misc sprites: POOP (8x8), GRAVESTONE (16x16)
  - Helper `getPetSprite(stage)` mapping function
- Created `SpriteDataTest.kt` with 7 tests:
  - Pet sprite dimensions (16x16)
  - Mood overlay dimensions (8x8)
  - Action icon dimensions (12x12)
  - Poop sprite dimensions (8x8)
  - Gravestone sprite dimensions (16x16)
  - getPetSprite returns correct sprite for each stage
  - All sprites contain at least one black pixel

### Testing:
- `make test` — all tests pass
- `make build` — successful

### Notes:
- Sprites use string-art helper: '#' = black pixel, '.' = white pixel
