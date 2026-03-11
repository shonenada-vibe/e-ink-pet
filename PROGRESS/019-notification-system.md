## 2026-03-10 - Task: Implement background notifications for pet needs

### What was done:
- Created NotificationHelper (util/NotificationHelper.kt):
  - `getLowStats(pet)` — returns list of stat names below threshold (30)
  - `buildMessage(lowStats)` — formats notification message
  - Skips egg and dead pets
- Created PetCheckWorker (util/PetCheckWorker.kt):
  - WorkManager Worker, scheduled every 2 hours
  - Loads pet from SharedPreferences, calculates current stats via GameEngine.update()
  - Sends notification if any stat < 30 with specific stat names
  - Checks notifications_enabled preference before sending
  - Notification opens MainActivity when tapped
  - Creates NotificationChannel for API 26+
- Scheduled worker in MainActivity.onCreate() via enqueueUniquePeriodicWork
- Wired notification toggle in PetGameView to persist to SharedPreferences
- Added POST_NOTIFICATIONS permission in AndroidManifest.xml
- Created NotificationHelperTest with 9 tests:
  - All stats above threshold (no notification)
  - Single/multiple/all stats low
  - Dead pet and egg return empty
  - Boundary values (29 vs 30)
  - Message formatting

### Testing:
- `make build` — successful
- `make test` — all tests pass

### Notes:
- WorkManager minimum periodic interval is 15 minutes; 2 hours is well above
- Notification uses ic_launcher as small icon (placeholder)
