## 2026-03-10 - Task: Implement death screen and new game flow

### What was done:
- Death screen was mostly implemented; added missing info:
  - Changed "REST IN PEACE" to "Your pet has passed away"
  - Added pet stage display ("Stage: ADULT")
  - Added age at death display ("Age: Xd Yh")
- Verified all steps:
  - Auto-transition to DEATH screen when mood == DEAD (MainActivity observer)
  - Gravestone pixel art centered on screen
  - "Your pet has passed away" text
  - Pet name, stage, and age displayed
  - "TAP TO START NEW GAME" prompt
  - Tap triggers startNewGame() → fresh egg on MAIN screen
  - Full lifecycle verified via engine tests (evolution, sickness, death, restart)

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Death triggered by sickness lasting 24+ hours (GameEngine.checkDeath)
- Age calculated from birthTime at time of rendering
