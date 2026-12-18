# DamageTint (UNOFFICIAL) — Fabric 1.20.1 Alpha

An unofficial Fabric backport of [DamageTint by Polyfrost](https://github.com/Polyfrost/DamageTint) for Minecraft 1.20.1.

It keeps the original damage flash customization: choose the tint and opacity, use separate colors for melee, ranged, explosion, magic and critical hits, and enable fade-out for damage and death. A keybind opens the settings screen. Press **O** by default; the key can be changed in Minecraft's Controls menu.

## Requirements

- Minecraft 1.20.1 with Fabric Loader 0.15.11 or newer
- Fabric API
- YetAnotherConfigLib (YACL) 3.4.4 or later for 1.20.1

Fabric Loader 0.15.11 or newer bundles MixinExtras 0.3.5 or later. No separate MixinExtras JAR is required.

## Attribution and license

Based on DamageTint by Polyfrost. The source is available at [Polyfrost/DamageTint](https://github.com/Polyfrost/DamageTint). This backport is distributed under the same LGPL-3.0-only license; see [LICENSE](LICENSE) and [GPL-3.0](LICENSE-GPL-3.0.txt).

This backport replaces the unavailable OneConfig 1.20.1 integration with YACL and uses a Fabric keybind for its settings screen. Mace-specific tinting is omitted because Minecraft 1.20.1 has no mace damage type.

## Verification status

The source builds successfully with Gradle. It has not yet been verified in a running Minecraft client, so this alpha build should be treated as untested in-game.

This unofficial port was developed with AI assistance.
