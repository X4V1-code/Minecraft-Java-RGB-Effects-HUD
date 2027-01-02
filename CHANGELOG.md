# Changelog

## 1.2.6
- Fixed invisible crit gradients with Sodium 0.8: its optimized ABGR particle vertex writer receives the same four spatial RGB colours as the vanilla renderer. No performance settings or unrelated particles are changed.

## 1.2.5
- Replace randomly assigned critical-hit colours with a continuous spatial RGB wave. Four independently coloured vertices form a smooth gradient across each existing particle sprite and the whole burst. Existing toggles, strength, texture, alpha, lighting and physics are preserved.

## 1.2.4
- Added optional rainbow critical-hit particles, including a separate enchanted-hit option and colour-strength slider. Recolours existing client-side particles without affecting combat or unrelated particles.

## 1.2.3
- Fixed file picking on Linux/Flatpak through the XDG Desktop Portal; the picker runs asynchronously and reports validation errors.
- Added bundled pure Java WebP decoding alongside PNG, JPG, JPEG, GIF and BMP.
- Improved custom image rendering and cache handling.

## 1.2.2
- Fixed unchanged armor item lighting in uku's Armor HUD: durability changes and widget movement no longer restart the RGB delay. Replacing or removing equipment still resets the timer.

## 1.2.1
- Marked Custom Images and the Custom image RGB mode as **Not working yet**.
- Prepared a portable source repository and added MIT licensing.

## 1.2.0
- Added experimental per-region custom image controls.
- Fixed the moving RGB gradient on vanilla HUD sprites, including hearts, hunger, hotbar and crosshair.

## 1.1.2
- Renamed Rainbow HUD to RGB Effects HUD.
- Extended per-pixel gradients to item icons and supported custom crosshairs.

## 1.1.1–1.1.0
- Added static, moving gradient, reactive and breathing lighting modes under RGB Mode.

Earlier releases added per-element opacity and RGB toggles, companion-mod integrations, brightness-aware chat text, player-list effects, recording-indicator fade and F3/BetterF3 controls.
