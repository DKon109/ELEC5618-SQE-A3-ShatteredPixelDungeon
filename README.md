# ELEC5618 Software Quality Engineering — Assignment 3 (Fork)

[![CI](https://github.com/DKon109/SQE-ShatteredPixelDungeon/actions/workflows/ci.yml/badge.svg)](https://github.com/DKon109/SQE-ShatteredPixelDungeon/actions/workflows/ci.yml)

## 1. Academic Assignment & Fork Notice

**This is a university coursework fork, not an original game.** This repository is a fork of *Shattered Pixel Dungeon*, created for the **Software Quality Engineering (ELEC5618)** unit, Assignment 3, at the **University of Sydney**. The assignment's goal was to apply software quality engineering practices — defect analysis, refactoring, and automated testing — to an existing, non-trivial open-source codebase, not to build a game from scratch.

All core game engine code, art, and design belong to the original authors credited below. Only the changes described in Sections 3–7 were made by our team for this assignment. This fork does not accept upstream pull requests and is not affiliated with or endorsed by the original author.

## 2. Original Project & License

- Original project: [Shattered Pixel Dungeon](https://shatteredpixel.com/shatteredpd/) by Evan Debenham ([00-Evan](https://github.com/00-Evan)), based on [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle) by [Watabou](https://www.watabou.ru).
- License: GNU General Public License v3.0 (GPLv3) — see [LICENSE.txt](LICENSE.txt). This fork remains under the same license.
- Official releases of the unmodified game: [Google Play](https://play.google.com/store/apps/details?id=com.shatteredpixel.shatteredpixeldungeon) · [App Store](https://apps.apple.com/app/shattered-pixel-dungeon/id1563121109) · [Steam](https://store.steampowered.com/app/1769170/Shattered_Pixel_Dungeon/) · [GOG](https://www.gog.com/game/shattered_pixel_dungeon) · [Itch.io](https://shattered-pixel.itch.io/shattered-pixel-dungeon)

## 3. Issues We Fixed

- No in-game way to capture a screenshot, and the underlying key listener could be silently dropped after a scene switch or while a modal window was open.
- Rapid screenshot captures within the same second overwrote each other, because filenames only had second-level precision.
- Keybinding lookup logic (`KeyBindings.java`) and the keybinding-assignment UI (`WndKeyBindings.java`) had duplicated logic across multiple call sites, making bindings error-prone to add or change.
- Keybinding **persistence** (`SPDAction`) duplicated near-identical save/load code per keyboard and controller slot.
- `Dungeon.observe()`'s visibility/fog-reveal logic repeated the same "reveal + update fog" block in four separate places (hero FOV, mob awareness, heap awareness, talisman awareness).
- Deleted or overwritten save files could not be recovered: `FileUtils` had no way to check whether a recoverable backup existed, and nested temp-file cleanup built paths with naive string concatenation.
- Menus and the game-over screen could only be operated with the mouse; there was no keyboard/arrow-key navigation.

## 4. Before / After

| Area | Before | After |
|---|---|---|
| Screenshot capture | Not available in-game | `F12` saves a PNG to `screenshots/`, with an in-game log confirmation |
| Screenshot reliability | Listener could be lost after a scene switch or modal window | Listener re-registers every frame at the front of the key-dispatch stack |
| Screenshot filenames | N/A (feature didn't exist) | Millisecond-precision filenames (`screenshot_yyyyMMdd_HHmmss_SSS.png`) prevent collisions |
| Keybinding lookup/assignment UI | Lookup and assignment logic duplicated per call site | Centralized, reusable keybinding lookup and assignment helpers |
| Keybinding persistence | Save/load duplicated per keyboard/controller slot | Shared helper methods driven by a `KEY_SLOTS` / `CONTROLLER_KEY_SLOTS` array |
| Dungeon visibility/fog reveal | Same reveal+fog-update block repeated 4 times in `Dungeon.observe()` | Extracted into `revealVisitedArea()` / `revealVisitedAround()` helpers, same behavior |
| Menu navigation | Mouse-only | Arrow-key navigation on menu and game-over screens |
| Save safety | Deleted/overwritten saves were unrecoverable, no way to check for a backup | Automatic backup of the 5 most recent saves, `hasGameBackup()` check, and a restore button |

## 5. Tests Added

- `SPD-classes/src/test/java/com/watabou/utils/ScreenshotUtilsTest.java` — **12 new tests** covering filename format, determinism, collision avoidance (regression test for the rapid-press bug), locale independence, and the null-argument contract of `ScreenshotUtils.generateFilename()`.
- `SPD-classes/src/test/java/com/watabou/utils/FileUtilsTest.java` — **4 new tests** covering `FileUtils.childDirectoryPath()`'s separator handling (root parent, existing forward/backward slash, missing separator), added alongside the save-recovery refactor.
- All 16 are unit tests; no integration tests were added in this iteration. The engine/UI layer (libGDX) requires a running graphics context, which made end-to-end tests (e.g. full capture → file write → in-game log pipeline, or UI navigation flows) out of scope for this assignment cycle.

## 6. Test Count & Coverage

- **16 new unit tests** added in total (12 in `ScreenshotUtilsTest`, 4 in `FileUtilsTest`) — both files were newly created by the team; there was no pre-existing test suite in this codebase to extend.
- No coverage tool (e.g. JaCoCo) is configured in this project, so a coverage percentage is not available. Run the command in Section 8 to execute the suite locally and see pass/fail counts.

## 7. Design Decisions

- **Per-frame listener re-registration over a permanent global hook**: the screenshot listener re-registers itself every frame at the front of the LIFO key-dispatch stack, so it survives scene switches and modal windows without requiring changes throughout the codebase.
- **Millisecond precision for filenames**: chosen over a counter or UUID suffix so filenames stay both unique and human-sortable by capture time.
- **Locale-independent timestamp formatting**: formatting is pinned to explicit patterns instead of the JVM default locale, avoiding non-ASCII digit issues on non-English systems.
- **Keybinding concerns kept separate**: lookup/UI-assignment (`KeyBindings`/`WndKeyBindings`) and persistence (`SPDAction` save/load) were refactored independently, since they're different layers, rather than merged into one shared abstraction.
- **Behavior-preserving refactor for dungeon visibility**: the fog/visibility duplication in `Dungeon.observe()` was extracted into small helpers without changing observable game behavior, keeping the refactor low-risk.
- **Bounded save backups**: capped at the 5 most recent saves rather than unlimited history, to bound disk usage while still giving a meaningful undo window.

## 8. Team & My Contribution

This was a team assignment; work was split by feature and merged through individual commits. Attribution below is taken directly from the [commit history](https://github.com/DKon109/SQE-ShatteredPixelDungeon/commits/main/).

### My part — Ryoji Kondo ([@DKon109](https://github.com/DKon109)) · Screenshot feature, end to end

- `ScreenshotUtils` helper that saves the framebuffer as a PNG
- New `SCREENSHOT` action registered and bound to `F12`, with capture triggered on key press
- In-game `GameLog` notification on save success/failure, plus the i18n label for the key-bindings menu
- Reliability fixes: the listener re-registers every frame at the front of the LIFO key-dispatch stack (survives scene switches and modal windows), and filenames carry millisecond precision to prevent rapid-capture collisions
- **12 of the 16 new unit tests** (`ScreenshotUtilsTest`), covering filename format, determinism, collision avoidance, locale independence, and null-argument contracts
- This README and repo hygiene (ignoring `.DS_Store` etc.)

### Teammates' parts

Keybinding lookup/persistence refactors, the `Dungeon.observe()` visibility refactor, save backup & recovery (`FileUtils` + its 4 tests), and keyboard menu navigation were implemented by other team members.

## 9. How to Run

This project builds with Gradle, same as upstream Shattered Pixel Dungeon:

- [Compiling for desktop](docs/getting-started-desktop.md)
- [Compiling for Android](docs/getting-started-android.md)
- [Compiling for iOS](docs/getting-started-ios.md)

To run the unit test suite:

```
./gradlew :SPD-classes:test
```

---

<details>
<summary>Original Shattered Pixel Dungeon description (unmodified, kept for attribution)</summary>

[Shattered Pixel Dungeon](https://shatteredpixel.com/shatteredpd/) is an open-source traditional roguelike dungeon crawler with randomized levels and enemies, and hundreds of items to collect and use. It's based on the [source code of Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle), by [Watabou](https://www.watabou.ru).

If you like this game, please consider [supporting the original author on Patreon](https://www.patreon.com/ShatteredPixel)! There is an official blog for this project at [ShatteredPixel.com](https://www.shatteredpixel.com/blog/), and a translation project hosted on [Transifex](https://www.transifex.com/shattered-pixel/shattered-pixel-dungeon/).

Note that the upstream repository does not accept pull requests. The code is provided in hopes that others may find it useful for their own projects, not to allow community contribution. See [`docs/recommended-changes.md`](docs/recommended-changes.md) for the upstream author's guidance on making your own version.

</details>
