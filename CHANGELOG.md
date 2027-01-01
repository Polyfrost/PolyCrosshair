# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Crosshairs saved in PolyCrosshair 1.0 now show up in your saved crosshairs, at the size they had there
- Saved crosshairs now remember their custom scale and go back to it, and to their Grid Size, when you click them
- Added Center Drawing, which centers crosshairs that are an even number of pixels wide or tall. It's turned on for you when you import one from a 16x16 canvas

### Changed

- Drawing with blend modes no longer allocates memory every frame on Minecraft 1.8.9 and 1.21.1
- Stopped logging warnings about mods that aren't installed
- Looking at entities allocates less memory on Minecraft 1.8.9

### Removed

- The Minecraft 1.21.1 version is no longer listed for 1.21, where it never started

### Fixed

- Fixed the game getting stuck on the loading screen and turning off resource packs with VulkanMod on 1.21.1
- The customized attack indicator no longer disappears while Crosshair Addons shows an icon below the crosshair
- Crosshairs drawn on a 16x16 canvas no longer lose or stretch pixels when pasted, saved or loaded
- Loading a saved crosshair that is bigger than the canvas now switches to a larger Grid Size instead of dropping pixels

## [2.1.1] - 2026-12-24

### Added

- Added 56 crosshair presets, including see-through ones

### Changed

- The friendly crosshair now shows on villagers, golems, and axolotls
- The health color shift now keeps the opacity of see-through pixels
- Vanilla crosshair options are greyed out while they aren't used

### Fixed

- Fixed rounded corners in the crosshair outline
- Fixed the Undo and Redo buttons not updating

## [2.1.0] - 2026-12-20

### Added

- Added Blend Modes
- Added a live preview
- Added support for Minecraft 26.4.1

### Changed

- Opacity now works while the crosshair inverts colors
- Updated to OneConfig 1.12.1
- Invisible teammates are no longer ignored when picking the target crosshair

### Fixed

- Fixed same-team players showing the friendly crosshair on Minemen, which puts every player on shared rank teams

## [2.0.14] - 2026-12-11

### Changed

- Crosshair image is no longer decoded every frame
- Crosshair profile settings are greyed out while Enabled is off, since they only apply when it is on
- Clarified settings text

### Fixed

- Fixed crosshair being hidden in third person when another mod shows it
- Fixed crosshair being off center at fractional GUI scales
- Fixed a crash when checking first person before the game has loaded

## [2.0.13] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [2.0.12] - 2026-11-29

### Fixed

- Fixed both elytra icons drawing with Crosshair Addons 2.2

## [2.0.11] - 2026-11-25

### Fixed

- Fixed compatibility with Polydium crosshair deferral on legacy versions

## [2.0.10] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [2.0.9] - 2026-11-08

### Fixed

- Debug crosshair is now mirrored when it should be

## [2.0.8] - 2026-11-08

### Added

- Added various debug crosshair customizations

### Fixed

- Custom crosshairs are now properly centered

## [2.0.7] - 2026-10-28

### Added

- Added Smooth Scaling option

### Changed

- Moved the Rotation option under the editor

## [2.0.6] - 2026-10-27

### Fixed

- Fixed custom-scale crosshairs snapping to whole GUI units

## [2.0.5] - 2026-10-25

### Added

- Added crosshair rotation
- Added scaling and an "always ready" option to the attack indicator

### Changed

- Bumped OneConfig to 1.5.0

## [2.0.4] - 2026-10-15

### Added

- Added charge colors to the attack indicator

## [2.0.3] - 2026-10-15

### Added

- Added compatibility with Lunar Client crosshair codes
- Added "crosshair" as a config alias

## [2.0.2] - 2026-10-14

### Added

- Added color option to attack indicator

### Changed

- Made config options darken when disabled

## [2.0.1] - 2026-10-13

### Added

- Added a line tool to the editor. Hold shift while dragging to snap to 45 degree angles

### Changed

- Mirror mode now applies to circles and lines
- The C key now cycles through pen, circle, and line

## [2.0.0] - 2026-10-13

### Added

- Added support for Minecraft 1.21.1 and newer
- Added support for Minecraft 1.8.9 on Ornithe

### Changed

- Rewrote the mod from scratch

### Removed

- Dropped support for Forge

## [1.0.3] - 2024-07-24

### Fixed

- Fixed vanilla crosshair on resolutions other than 16x

## [1.0.2] - 2024-06-29

### Changed

- Updated the Gradle wrapper
- Invert option is now on by default

### Fixed

- Fixed vanilla crosshairs having black squares
- Improved scaling and translating

## [1.0.1] - 2024-06-25

### Added

- "Centered" option for crosshairs (in vanilla Minecraft, crosshairs are not centered)

### Changed

- Vanilla crosshair is now used by default instead of the custom crosshair

### Fixed

- Fixed crosshair being uncentered (to both vanilla Minecraft and the actual center)
- Fixed needing "Pad to Even Size" for consistent crosshairs, by fixing scaling

## [1.0.0] - 2024-06-24

### Added

- Initial release
