# Living Seasons

A Fabric mod for Minecraft Java Edition 26.4.1.

## Development target

- Minecraft: 26.4.1
- Fabric Loader: 0.20.1
- Fabric API: 0.170.1+26.4.1
- Java: 25
- Mod ID: `livingseasons`

## Build

Install Java 25 and Gradle 9.9.0, then run:

```sh
gradle test build --no-configuration-cache
```

The remapped mod JAR is written to `build/libs/`.

GitHub Actions runs tests and builds the JAR on pushes to `main`, pull requests, and manual workflow dispatch. The resulting JAR is uploaded as a workflow artifact.

## Implementation roadmap

1. Season cycle, world persistence, synchronization, commands, and configuration.
2. Species-aware branching tree generation.
3. Seasonal foliage and reversible leaf states.
4. Autumn leaf litter.
5. Temperature model and seasonal weather.
6. Wind, blizzards, and visibility effects.
7. Snow accumulation, drift, and melt.
8. Freezing survival and insulated armour.
9. Seasonal farming and wildlife behaviour.
10. Calendar item and seasonal daylight.
11. Performance, multiplayer, and world-safety testing.

The current code establishes the Fabric project and a Minecraft-independent season calendar with unit tests. Server persistence and in-game commands are the next part of milestone 1.
