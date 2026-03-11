## 2026-03-11 15:25:17 CST - Task: Add distinct multi-frame animations for each pet action

### What was done:
- Added `AnimationController`, `AnimationState`, `AnimationTrigger`, and `PetAnimationAction` to model ambient vs transient pet animations.
- Expanded `SpriteData` with 2-3 frame animation sequences for idle, eat, play, sleep, bath, rest, happy, sick, walk, evolve, and medicine actions.
- Reworked `PetGameView` to render animation frames through the controller, play finite `postDelayed` sequences for triggered actions, and keep ambient animation frame swaps tied to user interaction or state changes.
- Updated `MainActivity` to trigger the new feed, clean, sleep, and play animation flows through the game view.
- Added unit coverage for animation trigger mapping, ambient-state selection, frame cycling, transient fallback behavior, and sprite animation frame availability.

### Testing:
- `./gradlew clean compileDebugKotlin --no-daemon`
- `make test`
- `make lint`
- `make build`

### Notes:
- Animation playback stays e-ink safe by using finite delayed frame swaps only for explicit actions; there is no continuous animation loop.
- The initial parallel Gradle pass caused build-cache contention, so validation was rerun sequentially for reliable results.
