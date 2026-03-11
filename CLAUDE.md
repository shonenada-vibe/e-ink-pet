# Digital Pet - AI Agent Instructions

## Project
A black-and-white pixel-style virtual pet Android game for e-ink devices. See `PROJECT_CONTEXT.md` for full technical details.

## Agent Workflow

Every agent session MUST follow these steps in order:

### Step 1: Initialize Environment
Run `setup.sh` to ensure the Android SDK and project dependencies are ready.
Use `make build` to verify the project compiles.
**DO NOT skip this step.** Ensure the project builds before proceeding.

### Step 2: Select Next Task
Read `tasks.json` and select ONE task to work on.
Selection criteria (in order of priority):
1. Choose a task where `passes: false`
2. Consider dependencies — fundamental features (model, engine) should be done before UI/rendering
3. Pick the highest-priority incomplete task (lower ID = higher priority)

### Step 3: Implement the Task
- Read the task description and steps carefully
- Implement the functionality to satisfy all steps
- Follow existing code patterns and conventions from `PROJECT_CONTEXT.md`
- All rendering must be pure black and white — no grayscale, no anti-aliasing
- Optimize for e-ink: only invalidate views on state change, never animate continuously

### Step 4: Test Thoroughly
After implementation, verify ALL steps in the task:
- Write unit tests for game logic (stat decay, evolution, etc.)
- Run `make test` to execute tests
- Run `make lint` to check code style
- Ensure `make build` succeeds with no errors
- Fix any errors before proceeding

### Step 5: Update Progress
Write your work to `PROGRESS/{task_id}.md`:
```
## [Date and Time] - Task: [task description]

### What was done:
- [specific changes made]

### Testing:
- [how it was tested]

### Notes:
- [any relevant notes for future agents]
```

### Step 6: Commit Changes
Commit changes with Google git message convention:
```
type: short description

Detailed explanation of what was changed and why.
```
Types: feat, fix, refactor, test, docs, chore

### Step 7: Mark Task Complete
In `tasks.json`, change the task's `passes` from `false` to `true`.

**IMPORTANT:**
- Only mark `passes: true` after ALL steps are verified
- Never delete or modify task descriptions
- Never remove tasks from the list

## Agent Key Rules
1. **One task per session** — Focus on completing one task well
2. **Test before marking complete** — All steps must pass
3. **Document in PROGRESS/** — Help future agents understand your work
4. **Commit your changes** — Keep git history clean
5. **Never remove tasks** — Only flip `passes: false` to `true`
6. **Black and white only** — Every pixel is either black or white, no gray
7. **No continuous animation** — E-ink cannot handle it. Only redraw on state change.
8. **Keep it simple** — This is a retro pet game, not a AAA title
