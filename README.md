# Anchur Client

Anchur Client is a clean, open-source Minecraft Fabric client for 1.21.11.
It features a custom title screen, a click-GUI (Right Shift), a pill HUD, and a set of quality-of-life modules.

## Build

Install a Java 21 JDK, then run:

```bash
./gradlew build
```

The distributable JAR is written to `build/libs/anchurclient-3.4.4.jar`.

The build targets Minecraft 1.21.11 and uses Fabric intermediary mappings.
ImGui 1.90.0 and its native libraries are bundled in the output JAR.

## License

MIT. See LICENSE file.
