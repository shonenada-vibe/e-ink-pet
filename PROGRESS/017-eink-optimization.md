## 2026-03-10 - Task: Optimize rendering for e-ink displays

### What was done:
- Cached all Paint objects in PixelRenderer (eliminated inline Paint creation):
  - Added reusable `strokePaint` for stat bar borders
  - Made `textPaint` a cached field, only updating textSize per call
  - Removed inline `Paint().apply{}` in drawStatBar and drawText
- Created `EinkHelper` utility (util/EinkHelper.kt):
  - `requestFullRefresh(view)` — attempts Onyx/Boox EpdController via reflection
  - `requestPartialRefresh(view)` — sets fast partial update mode
  - Caches API availability check to avoid repeated reflection
- Added `forceFullRefresh()` to PetGameView for settings screen access
- Verified all optimization criteria:
  - All Paint objects use isAntiAlias = false
  - No alpha/transparency in rendering
  - E-ink refresh mode via reflection (graceful fallback)
  - invalidate() only called on state change or user interaction
  - postDelayed calls are one-shot timeouts, not continuous timers

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- E-ink devices typically do full-screen refresh; dirty-region tracking not beneficial
- forceFullRefresh() will be exposed via settings screen (task 018)
- Paint caching reduces GC pressure during onDraw
