## 2026-03-10 - Task: Implement food selection sub-screen

### What was done:
- Feed screen rendering and touch handling were already implemented
- Added missing eating animation feature:
  - Created EATING_OVERLAY sprite (8x8) in SpriteData — open mouth shape
  - Added `isEating` flag and `showEatingAnimation()` to PetGameView
  - Shows eating overlay next to pet for 2 seconds via postDelayed, then clears
  - Wired in MainActivity: onFoodSelected triggers showEatingAnimation after feeding
- All steps verified:
  - Feed icon → FEED_SELECT screen
  - Food items displayed with pixel art icons, names, HUN/HAP values
  - Tapping food → feeds pet → returns to MAIN with eating overlay
  - Eating overlay auto-clears after 2 seconds (e-ink friendly: only 2 invalidate calls)
  - Tapping outside food items → cancels back to MAIN

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Eating animation uses postDelayed for e-ink compatibility (2 screen refreshes total)
- EATING_OVERLAY drawn at pet's mouth area (bottom-right of pet sprite)
