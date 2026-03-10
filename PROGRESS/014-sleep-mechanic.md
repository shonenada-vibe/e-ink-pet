## 2026-03-10 - Task: Implement sleep and wake mechanic

### What was done:
- Sleep/wake engine logic was already implemented (GameEngine sleep/wake/auto-wake)
- Added missing UI features:
  - Checkerboard border pattern when sleeping (drawSleepBorder) — black/white only
  - "TAP TO WAKE" text prompt displayed above menu bar during sleep
  - Made PixelRenderer.blackPaint public for border drawing access
- Verified all steps:
  - Sleep icon toggles sleep/wake (MainActivity handles both states)
  - ZZZ overlay shown when mood == SLEEPING
  - Energy recovers at +20/hr while sleeping (GameEngine.update)
  - Checkerboard border pattern around screen edges
  - "TAP TO WAKE" prompt visible; Sleep icon acts as wake button
  - Auto-wake when energy ≥ 100
  - Feed/play/clean blocked when sleeping (GameEngine guards)

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Border pattern uses alternating black squares (pixelSize * 3) on all 4 edges
- Sleep icon in menu bar toggles between sleep and wake — no separate button needed
