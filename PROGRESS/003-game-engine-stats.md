## 2026-03-10 - Task: Implement stat decay and stat modification engine

### What was done:
- Verified GameEngine already implemented with all required methods:
  - `feed(pet, food)` — increases hunger/happiness based on food type, clamped 0-100
  - `play(pet)` — increases happiness by 20, decreases energy by 10
  - `clean(pet)` — restores cleanliness to 100
  - `sleep(pet)` — sets mood to SLEEPING
  - `wake(pet)` — sets mood back to NORMAL
  - `giveMedicine(pet)` — cures sickness
  - `update(pet, currentTime)` — stat decay based on elapsed real time, energy recovery during sleep, auto-wake, evolution, sickness/death checks, mood updates
- All actions guard against invalid states (EGG, DEAD, SLEEPING)
- Stats clamped via `.coerceIn(0, 100)`
- Added 16 additional unit tests covering:
  - Feed clamping to 100
  - Play/feed/clean/sleep guards for egg, dead, sleeping states
  - giveMedicine no-op when not sick
  - Update no-op when dead
  - Energy recovery while sleeping
  - Auto-wake when energy reaches 100
  - Stat decay to zero (not below)
  - Happy mood when stats are high
  - Each food item's stat changes

### Testing:
- `make test` — all tests pass (27 total)
- `make lint` — clean
- `make build` — successful

### Notes:
- GameEngine also includes lifecycle logic (evolution, sickness, death) which overlaps with task 004
- Decay rates: hunger -5/hr, happiness -4/hr, cleanliness -3/hr, energy -6/hr
- Sleep recovery: energy +20/hr
