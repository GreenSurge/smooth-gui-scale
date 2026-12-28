# Smooth GUI Scale

Fabric mod for Minecraft 1.21 to 26.4.1. Turns GUI Scale into a slider with 0.1 steps and remembers the value. Works with or without Sodium (0.6 and newer).

The setting is stored in `config/smoothguiscale.properties` inside the profile folder.

## Building

Needs Java 25 and Gradle 9: `gradle collectJars`. The jars land in `build/jars`, one per group of Minecraft versions that share the same GUI code.

- `src/common`: used by every version
- `src/whole-scale`: 1.21.6 and newer
- `src/old-sodium`, `src/new-sodium`: Sodium 0.6/0.7 and 0.8+
- `versions/*`: what differs per version. `extends` in `gradle.properties` reuses another version's files.
