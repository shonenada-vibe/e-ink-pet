## 2026-03-10 - Task: Implement poop spawning and cleaning mechanic

### What was done:
- Improved poop positioning: replaced fixed offsets with seeded random positions
  - Uses `Random(pet.birthTime)` for stable positions across redraws
  - Poop sprites appear at random offsets around the pet center
- Added cleaning animation:
  - `showCleaning` flag and `showCleaningAnimation()` method
  - Shows 3 bubble sprites (ICON_CLEAN) around pet for 2 seconds
  - Wired in MainActivity: Clean icon triggers animation before cleaning
- Verified all steps:
  - Poop sprites appear when cleanliness < 50
  - Count increases: 1-3 poops based on (50 - cleanliness) / 15 + 1
  - Random positions seeded by birthTime for stability
  - Cleaning shows bubble sprites for 2 seconds
  - After clean, cleanliness = 100 and poops disappear
  - Poops reappear as cleanliness decays (stat-driven rendering)

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Poop random seed is pet.birthTime so positions are consistent per pet but different per game
- Cleaning animation uses ICON_CLEAN (soap bubble) sprite at 0.8x scale
