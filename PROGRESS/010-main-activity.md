## 2026-03-10 - Task: Wire up MainActivity with GameView and ViewModel

### What was done:
- Verified MainActivity already mostly implemented, added missing pieces:
  - Added `onPause()` override to save pet state via `viewModel.savePet()`
  - Added public `savePet()` method to GameViewModel to expose save for onPause
- Verified all steps:
  - Full-screen layout: Theme.DigitalPet.Fullscreen (no action bar, no status bar)
  - Layout XML: activity_main.xml with PetGameView match_parent
  - GameViewModel connected via ViewModelProvider
  - LiveData observed → gameView.setState()
  - Touch events routed: onMenuAction, onFoodSelected, onNewGame
  - onResume() calls viewModel.onResume()
  - onPause() calls viewModel.savePet()
  - Portrait-locked via screenOrientation="portrait" in manifest

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Death screen auto-detected in LiveData observer (mood == DEAD → GameScreen.DEATH)
- Sleep toggle: tapping Sleep when already sleeping calls wake()
