## 2026-03-10 - Task: Implement basic settings screen

### What was done:
- Created SettingsAction enum (EDIT_NAME, RESET_GAME, FORCE_REFRESH, TOGGLE_NOTIFICATIONS, BACK)
- Implemented drawSettingsScreen in PetGameView:
  - "= SETTINGS =" title
  - 5 options rendered as pixel text with ">" markers
  - Pet Name shows current name
  - Notifications shows [ON]/[OFF] toggle
- Implemented handleSettingsTouch with per-option actions:
  - EDIT_NAME → onSettingsAction callback
  - RESET_GAME → onSettingsAction callback
  - FORCE_REFRESH → calls forceFullRefresh() directly
  - TOGGLE_NOTIFICATIONS → toggles in-view state and redraws
  - BACK → returns to MAIN screen
- Added renamePet(name) to GameViewModel
- Wired in MainActivity:
  - EDIT_NAME → AlertDialog with EditText and system keyboard
  - RESET_GAME → AlertDialog with confirmation prompt

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- Notifications toggle is a placeholder (visual only, task 019 will implement)
- AlertDialogs use system UI, not pixel-style (appropriate for keyboard input)
