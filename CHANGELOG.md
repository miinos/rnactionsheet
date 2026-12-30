# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2026-12-30

### Added
- `userInterfaceStyle` (`'light' | 'dark'`) support on Android with explicit palette and bottom sheet background tinting
- `cancelButtonTintColor` support on Android

### Fixed
- Resolved `colorError` attribute dynamically via `getIdentifier` for compatibility with AGP non-transitive R classes
- Fixed `textColorPrimary` and `textColorSecondary` resolution on Android to properly handle `ColorStateList` theme resources via `ContextCompat`
- Guarded `ReadableMap` reads with `!isNull(...)` and type checks to prevent crashes when `undefined`/`null` values are passed from JS
- Guarded `BottomSheetDialog.show()` against finishing or destroyed activities to prevent `WindowManager$BadTokenException` crashes
- Guarded `setBackgroundTintList` when the bottom sheet background drawable is `null`, falling back to `setBackgroundColor`
- Wrapped AGP `classpath` in `android/build.gradle` with `if (project == rootProject)` to prevent AGP version conflicts in host apps
- Updated JS option index validation to reject `NaN` and non-integer numbers

## [1.0.1] - 2026-09-20

### Fixed
- Fixed Android build error with `selectableBackgroundResId` in Java lambda expression (`must be final or effectively final`)

## [1.0.0] - 2026-09-19

### Added
- Turbo Module spec (`NativeRNActionSheet.ts`) for New Architecture / Codegen support
- Runtime validation of `ActionSheetOptions` (non-empty options array, bounds-checked indices)
- `disabledButtonIndices` support on Android (items rendered as disabled / non-clickable)
- `react-native.config.json` for reliable autolinking

### Changed
- Android destructive button color now uses `?attr/colorError` from the Material theme instead of hardcoded `#E53935`
- Android divider height corrected from `1px` to `1dp`
- AGP updated from `7.2.1` to `8.3.2`
- Replaced deprecated `lintOptions` block with `lint` in `android/build.gradle`
- GitHub Actions updated from `v3` to `v4`

## [0.1.2] - 2025-01-01

### Added
- Promise-based API (`showActionSheetWithOptionsAsync`)
- Native dark mode support on Android via theme attribute resolution
- Material ripple feedback on Android options

### Fixed
- Double-callback protection via `AtomicBoolean`

## [0.1.1] - 2024-12-01

### Fixed
- Minor packaging fixes

## [0.1.0] - 2024-11-01

### Added
- Initial release
- Native `BottomSheetDialog` on Android with Material Design
- `ActionSheetIOS` delegation on iOS
- TypeScript types with strict mode
- Callback and async/await API
