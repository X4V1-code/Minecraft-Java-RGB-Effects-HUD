# RGB Effects HUD

![RGB Effects HUD icon](src/main/resources/assets/rainbow_hud/icon.png)

A client-side Fabric mod for Minecraft Java Edition 1.21.11 that adds customisable RGB lighting and individual opacity controls to the in-game HUD.

## Features

- Colour cycle, solid colour, a moving RGB gradient, reactive keypress flashes, and breathing in either solid or cycling colours.
- Adjustable colour, animation speed, gradient wavelength and direction, reactive flash colour and duration, and breathing brightness.
- Individual switches and opacity controls for supported HUD elements: hotbar, health, hunger, crosshair, chat, tab player list, item counts and F3/debug information.
- Customisable delay before unchanged hotbar and supported companion-mod items receive the RGB effect.
- Optional continuous moving RGB gradients across critical-hit particles and the entire burst, with enchanted-hit inclusion and independent colour strength.
- Preserves the original HUD layout and supported custom crosshair geometry.
- **Custom image textures:** import local WebP, PNG, JPG/JPEG, GIF or BMP files into six independent HUD regions. Choose Custom image under RGB Mode, pick images, and save. Linux Flatpak uses the desktop file portal.

The mod is cosmetic and client-side. It does not change server gameplay. Reducing the brightness and opacity of persistent HUD elements may reduce static OLED pixel wear, but RGB animation does not guarantee protection against burn-in.

## Installation

- Minecraft Java Edition **1.21.11**
- Fabric Loader **0.18.0 or newer**
- Fabric API for Minecraft 1.21.11
- Cloth Config API **21.11.0 or newer**
- Java **21 or newer** at runtime
- Mod Menu (recommended for accessing the configuration)

Place the mod JAR in your instance's `mods` folder. In Mod Menu, choose **RGB Effects HUD → Configure**.

## Optional integrations

RGB Effects HUD provides dedicated controls for Status Effect Timer, TotemCounter, uku's Armor HUD, Crosshair Addons But Centered, BetterF3 and the Replay Mod recording indicator. Totem Tweaks' first-person model and pop animation are left intact. HUD+ integration is no longer supported. The companion mods are optional and are not bundled in this repository.

## Build from source

Install JDK 21, then use the included Gradle wrapper:

```bash
./gradlew build
```

If multiple Java versions are installed, set `JAVA_HOME` to your JDK 21 installation before building. The mod and source JARs are produced in `build/libs/`. On Windows, use `gradlew.bat build`.

## License

[MIT](LICENSE). RGB Effects HUD is an independent mod and isn't affiliated with Mojang or Microsoft.

## DISCLAIMER
This was made primarily with AI
