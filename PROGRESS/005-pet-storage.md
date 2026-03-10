## 2026-03-10 - Task: Implement save/load pet state with SharedPreferences

### What was done:
- Verified PetStorage interface and SharedPreferencesPetStorage already implemented:
  - `PetStorage` interface with `save(pet)`, `load(): Pet?`, `reset()`
  - `SharedPreferencesPetStorage` using Gson serialization
  - Save/load on action/pause/resume will be wired in ViewModel (task 009) and Activity (task 010)
- Created `PetStorageTest.kt` with 8 Gson round-trip tests:
  - Default pet round-trip
  - Pet with all fields set
  - Pet with sickSince timestamp
  - Dead pet with zero stats
  - Stat value preservation
  - All PetStage values round-trip
  - All PetMood values round-trip
  - Invalid JSON handling

### Testing:
- `make test` — all tests pass (48 total)
- `make build` — successful

### Notes:
- Steps 3-4 (save on action/pause, load on resume with decay) are Activity/ViewModel concerns addressed in tasks 009-010
- Gson bypasses Kotlin constructors during deserialization but works correctly for this data model
