## 2026-03-10 - Task: Implement simple play mini-interaction

### What was done:
- Implemented play mini-game in PetGameView:
  - `startPlayGame()` initializes 3-round ball-catch game
  - `drawPlayScreen()` shows ball sprite (ICON_PLAY) at random positions, pet sprite, round counter
  - `handlePlayTouch()` detects ball hits with generous tap margin for e-ink
  - After 3 rounds, triggers `onPlayResult` callback with hit count
- Added `showHappy` flag and happy face overlay (HAPPY_FACE sprite) shown for 2 seconds after playing
- Added `happinessBonus` parameter to `GameEngine.play()` and `GameViewModel.play()`
- Wired in MainActivity:
  - Play icon → `startPlayGame()` (replaces instant play)
  - `onPlayResult` callback: 5 base happiness + 10 per hit (miss=5, all hits=35)
- Happiness varies: 0 hits → +5 (slight), 3 hits → +35 (more)

### Testing:
- `make build` — successful
- `make test` — all tests pass (existing play tests still work via default parameter)

### Notes:
- Ball positions randomized per round within safe screen area
- E-ink friendly: each round is a single screen draw, no continuous animation
- ICON_PLAY sprite reused as ball (12x12 scaled 1.5x)
