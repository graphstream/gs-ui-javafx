# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **Java 11 or later is required** (GraphStream 2.0 runs on Java 8).
- **JavaFX 17** is used.

### Added

- Labels on several lines: a `\n` in `ui.label` starts a new line.
- `Automatic-Module-Name: gs.ui.javafx` in the jar manifest, for use with the
  Java module system.

### Fixed

- `FxViewer` failed to start when the JavaFX toolkit was not started yet
  (#28).
- `FxFileSinkImages` could block forever in `render()`, and failed when an
  image was produced before `begin()`.
- Labels were measured with the default font, whatever `text-size` and
  `text-font`: the text overflowed its background box.
- A node frozen with `layout.frozen` was unfrozen after being dragged with the
  mouse (gs-core#79).
- `ClassCastException` when `ui.color` was not a `Float` (for example a `Double`).
- `text-offset` and `text-padding` were wrong on the Y axis.
- Changes of `ui.points` after the first frame were ignored.
- Setting a label to `null` or an empty text did not clear it.
