## 2026-03-11 15:39:25 CST - Task: Add a coin currency system that accumulates over time

### What was done:
- Added a persisted `coins: Long` field to `Pet` with a default of `0`.
- Extended `GameEngine` to award passive coins over elapsed real time using stage-based multipliers and to add action bonuses for feeding, playing, cleaning, and curing sickness.
- Added a coin sprite to `SpriteData` and rendered a coin counter in the top-right area of the main game screen.
- Expanded storage and engine tests to cover multiplier math, passive earning, action rewards, legacy JSON compatibility, and sprite coverage.

### Testing:
- `make test`
- `make lint`
- `make build`

### Notes:
- Passive coin earning is calculated in the engine, not the viewmodel, so resume/load behavior stays consistent with the existing stat-decay flow.
- Egg stage uses a `0x` coin multiplier, so coins start accumulating once the pet reaches BABY.
