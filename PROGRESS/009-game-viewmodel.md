## 2026-03-10 - Task: Create GameViewModel to connect engine, storage, and view

### What was done:
- Verified GameViewModel already fully implemented:
  - Extends AndroidViewModel with Application context
  - Exposes `pet: LiveData<Pet>`
  - Init loads from SharedPreferencesPetStorage, falls back to new egg
  - Action methods: feed(), play(), clean(), sleep(), wake(), giveMedicine()
  - Each action updates via GameEngine and saves to storage
  - onResume() recalculates stat decay
  - startNewGame() resets storage and creates fresh egg
- Created GameViewModelTest.kt with 10 tests using FakePetStorage:
  - Init with no saved pet creates egg
  - Init with saved pet loads and updates decay
  - feed/play/clean/sleep/giveMedicine update and save correctly
  - startNewGame resets storage and creates new egg
  - onResume recalculates decay
  - Full lifecycle flow (egg → evolve → feed → reset)

### Testing:
- `make test` — all tests pass
- `make build` — successful

### Notes:
- Uses FakePetStorage (in-memory) to test engine+storage integration without Android context
- GameViewModel uses AndroidViewModel so direct instantiation in unit tests not possible without Robolectric
