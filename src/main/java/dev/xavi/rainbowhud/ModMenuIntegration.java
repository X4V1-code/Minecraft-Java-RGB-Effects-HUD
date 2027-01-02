package dev.xavi.rainbowhud;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
public final class ModMenuIntegration implements ModMenuApi {
 @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return ModMenuIntegration::create; }
 private static Screen create(Screen parent) {
  var s=HudConfig.settings;
  var builder=ConfigBuilder.create().setParentScreen(parent).setTitle(Text.literal("RGB Effects HUD"));
  var general=builder.getOrCreateCategory(Text.literal("Appearance")); var e=builder.entryBuilder();
  general.addEntry(e.startBooleanToggle(Text.literal("Enabled"),s.enabled).setDefaultValue(true).setSaveConsumer(v->s.enabled=v).build());
  general.addEntry(e.startBooleanToggle(Text.literal("Rainbow HUD textures"),s.rainbowTextures).setDefaultValue(true).setSaveConsumer(v->s.rainbowTextures=v).build());
  general.addEntry(e.startBooleanToggle(Text.literal("Rainbow HUD text"),s.rainbowText).setDefaultValue(true).setSaveConsumer(v->s.rainbowText=v).build());
  general.addEntry(e.startIntSlider(Text.literal("HUD graphic opacity (%)"),s.hudOpacity,0,100).setDefaultValue(85).setSaveConsumer(v->s.hudOpacity=v).build());
  general.addEntry(e.startIntSlider(Text.literal("HUD text opacity (%)"),s.textOpacity,0,100).setDefaultValue(65).setSaveConsumer(v->s.textOpacity=v).build());
  general.addEntry(e.startIntSlider(Text.literal("Text background opacity (%)"),s.backgroundOpacity,0,100).setDefaultValue(60).setSaveConsumer(v->s.backgroundOpacity=v).build());
  var lighting=builder.getOrCreateCategory(Text.literal("RGB Mode"));
  lighting.addEntry(e.startEnumSelector(Text.literal("RGB Mode"),HudConfig.LightingMode.class,s.lightingMode).setEnumNameProvider(v->Text.literal(((HudConfig.LightingMode)v).label())).setDefaultValue(HudConfig.LightingMode.RAINBOW).setSaveConsumer(v->s.lightingMode=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("Seconds per full colour cycle / RGB wave"),s.cycleSeconds,1,300).setDefaultValue(60).setSaveConsumer(v->s.cycleSeconds=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("Colour strength (%)"),s.strength,0,100).setDefaultValue(55).setSaveConsumer(v->s.strength=v).build());
  lighting.addEntry(e.startColorField(Text.literal("Solid colour"),s.solidColor).setDefaultValue(0x44d62c).setSaveConsumer(v->s.solidColor=v).build());
  lighting.addEntry(e.startEnumSelector(Text.literal("RGB wave direction"),HudConfig.WaveDirection.class,s.waveDirection).setEnumNameProvider(v->Text.literal(((HudConfig.WaveDirection)v).label())).setDefaultValue(HudConfig.WaveDirection.LEFT_TO_RIGHT).setSaveConsumer(v->s.waveDirection=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("RGB wave width (GUI pixels)"),s.waveLength,20,1000).setDefaultValue(160).setSaveConsumer(v->s.waveLength=v).build());
  lighting.addEntry(e.startColorField(Text.literal("Reactive idle colour"),s.reactiveIdleColor).setDefaultValue(0xffffff).setSaveConsumer(v->s.reactiveIdleColor=v).build());
  lighting.addEntry(e.startColorField(Text.literal("Reactive flash colour"),s.reactiveFlashColor).setDefaultValue(0x44d62c).setSaveConsumer(v->s.reactiveFlashColor=v).build());
  lighting.addEntry(e.startBooleanToggle(Text.literal("Random colour on each keypress"),s.reactiveRandomColor).setDefaultValue(false).setSaveConsumer(v->s.reactiveRandomColor=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("Reactive decay (milliseconds)"),s.reactiveDurationMs,50,3000).setDefaultValue(500).setSaveConsumer(v->s.reactiveDurationMs=v).build());
  lighting.addEntry(e.startColorField(Text.literal("Breathing solid colour"),s.breathingColor).setDefaultValue(0x44d62c).setSaveConsumer(v->s.breathingColor=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("Breathing period (seconds)"),s.breathingSeconds,1,60).setDefaultValue(4).setSaveConsumer(v->s.breathingSeconds=v).build());
  lighting.addEntry(e.startIntSlider(Text.literal("Breathing minimum brightness (%)"),s.breathingMinBrightness,0,100).setDefaultValue(25).setSaveConsumer(v->s.breathingMinBrightness=v).build());
  var particles=builder.getOrCreateCategory(Text.literal("Particles"));
  particles.addEntry(e.startBooleanToggle(Text.literal("Rainbow critical-hit particles"),s.rainbowCritParticles).setDefaultValue(false).setSaveConsumer(v->s.rainbowCritParticles=v).build());
  particles.addEntry(e.startBooleanToggle(Text.literal("Include enchanted-hit particles"),s.rainbowEnchantedHitParticles).setDefaultValue(true).setSaveConsumer(v->s.rainbowEnchantedHitParticles=v).build());
  particles.addEntry(e.startIntSlider(Text.literal("Crit particle colour strength (%)"),s.critParticleStrength,0,100).setDefaultValue(100).setSaveConsumer(v->s.critParticleStrength=v).build());
  particles.addEntry(e.startTextDescription(Text.literal("A continuous moving RGB gradient flows across every crit particle and the whole burst, using the RGB cycle speed independently of the selected HUD mode. Other particles and combat behaviour remain unchanged.")).build());
  var images=builder.getOrCreateCategory(Text.literal("Custom Images"));
  images.addEntry(e.startTextDescription(Text.literal("Select Custom image mode, choose a local WebP, PNG, JPG, JPEG, GIF or BMP for each region, then Save & Quit. Blank paths retain the original appearance. Item icons follow the unchanged-item delay.")).build());
  for(HudConfig.ImageZone zone:HudConfig.ImageZone.values()){
   var slot=s.image(zone);
   images.addEntry(new ImagePathEntry(Text.literal(zone.label+" image"),slot.file,e.getResetButtonKey(),v->slot.file=ImageFiles.importImage(zone,v,slot.file)));
   images.addEntry(e.startIntSlider(Text.literal(zone.label+" image strength (%)"),slot.strength,0,100).setDefaultValue(75).setSaveConsumer(v->slot.strength=v).build());
   images.addEntry(e.startIntSlider(Text.literal(zone.label+" tile size (GUI pixels)"),slot.tileSize,8,1000).setDefaultValue(zone.defaultSize).setSaveConsumer(v->slot.tileSize=v).build());
   images.addEntry(e.startEnumSelector(Text.literal(zone.label+" placement"),HudConfig.ImagePlacement.class,slot.placement).setEnumNameProvider(v->Text.literal(((HudConfig.ImagePlacement)v).label())).setDefaultValue(HudConfig.ImagePlacement.TILE).setSaveConsumer(v->slot.placement=v).build());
  }
  var crosshair=builder.getOrCreateCategory(Text.literal("Crosshair"));
  crosshair.addEntry(e.startBooleanToggle(Text.literal("Rainbow crosshair"),s.rainbowCrosshair).setDefaultValue(true).setSaveConsumer(v->s.rainbowCrosshair=v).build());
  crosshair.addEntry(e.startIntSlider(Text.literal("Crosshair opacity (%)"),s.crosshairOpacity,0,100).setDefaultValue(100).setSaveConsumer(v->s.crosshairOpacity=v).build());
  var chat=builder.getOrCreateCategory(Text.literal("Chat and Tab"));
  chat.addEntry(e.startBooleanToggle(Text.literal("Rainbow chat (preserve original text brightness)"),s.rainbowChat).setDefaultValue(true).setSaveConsumer(v->s.rainbowChat=v).build());
  chat.addEntry(e.startIntSlider(Text.literal("Chat text opacity (%)"),s.chatOpacity,0,100).setDefaultValue(65).setSaveConsumer(v->s.chatOpacity=v).build());
  chat.addEntry(e.startIntSlider(Text.literal("Chat background opacity (%)"),s.chatBackgroundOpacity,0,100).setDefaultValue(60).setSaveConsumer(v->s.chatBackgroundOpacity=v).build());
  chat.addEntry(e.startBooleanToggle(Text.literal("Rainbow Tab player list"),s.rainbowTab).setDefaultValue(true).setSaveConsumer(v->s.rainbowTab=v).build());
  chat.addEntry(e.startIntSlider(Text.literal("Tab player list opacity (%)"),s.tabOpacity,0,100).setDefaultValue(85).setSaveConsumer(v->s.tabOpacity=v).build());
  var mods=builder.getOrCreateCategory(Text.literal("Supported HUD mods"));
  mods.addEntry(e.startIntSlider(Text.literal("Status Effect Timer opacity (%)"),s.statusTimerOpacity,0,100).setDefaultValue(100).setSaveConsumer(v->s.statusTimerOpacity=v).build());
  mods.addEntry(e.startIntSlider(Text.literal("TotemCounter opacity (%)"),s.totemCounterOpacity,0,100).setDefaultValue(100).setSaveConsumer(v->s.totemCounterOpacity=v).build());
  mods.addEntry(e.startIntSlider(Text.literal("Armor HUD opacity (%)"),s.armorHudOpacity,0,100).setDefaultValue(85).setSaveConsumer(v->s.armorHudOpacity=v).build());
  mods.addEntry(e.startIntSlider(Text.literal("Crosshair Addons opacity (%)"),s.crosshairAddonsOpacity,0,100).setDefaultValue(100).setSaveConsumer(v->s.crosshairAddonsOpacity=v).build());
  var debug=builder.getOrCreateCategory(Text.literal("F3 / BetterF3"));
  debug.addEntry(e.startBooleanToggle(Text.literal("Rainbow F3 debug menu"),s.rainbow(HudElement.DEBUG_HUD)).setDefaultValue(true).setSaveConsumer(v->s.setRainbow(HudElement.DEBUG_HUD,v)).build());
  debug.addEntry(e.startIntSlider(Text.literal("F3 text opacity (%)"),s.debugTextOpacity,0,100).setDefaultValue(85).setSaveConsumer(v->s.debugTextOpacity=v).build());
  debug.addEntry(e.startIntSlider(Text.literal("F3 background opacity (%)"),s.debugBackgroundOpacity,0,100).setDefaultValue(50).setSaveConsumer(v->s.debugBackgroundOpacity=v).build());
  var replay=builder.getOrCreateCategory(Text.literal("Replay Mod recording indicator"));
  replay.addEntry(e.startBooleanToggle(Text.literal("Fade recording indicator"),s.replayIndicatorFade).setDefaultValue(true).setSaveConsumer(v->s.replayIndicatorFade=v).build());
  replay.addEntry(e.startIntSlider(Text.literal("Faded opacity (%)"),s.replayIndicatorOpacity,0,100).setDefaultValue(25).setSaveConsumer(v->s.replayIndicatorOpacity=v).build());
  replay.addEntry(e.startIntSlider(Text.literal("Fade begins after (seconds)"),s.replayFadeDelaySeconds,0,120).setDefaultValue(5).setSaveConsumer(v->s.replayFadeDelaySeconds=v).build());
  replay.addEntry(e.startIntSlider(Text.literal("Fade duration (seconds)"),s.replayFadeDurationSeconds,0,30).setDefaultValue(2).setSaveConsumer(v->s.replayFadeDurationSeconds=v).build());
  var items=builder.getOrCreateCategory(Text.literal("Static items"));
  items.addEntry(e.startBooleanToggle(Text.literal("Rainbow unchanged hotbar items"),s.rainbowStaticHotbarItems).setDefaultValue(true).setSaveConsumer(v->s.rainbowStaticHotbarItems=v).build());
  items.addEntry(e.startBooleanToggle(Text.literal("Rainbow unchanged Armor HUD items"),s.rainbowStaticArmorItems).setDefaultValue(true).setSaveConsumer(v->s.rainbowStaticArmorItems=v).build());
  items.addEntry(e.startBooleanToggle(Text.literal("Rainbow unchanged TotemCounter icons"),s.rainbowStaticTotemItems).setDefaultValue(true).setSaveConsumer(v->s.rainbowStaticTotemItems=v).build());
  items.addEntry(e.startEnumSelector(Text.literal("Unchanged item delay"),HudConfig.DelayPreset.class,s.staticItemDelay).setEnumNameProvider(v->Text.literal(((HudConfig.DelayPreset)v).label())).setDefaultValue(HudConfig.DelayPreset.S30).setSaveConsumer(v->s.staticItemDelay=v).build());
  items.addEntry(e.startIntField(Text.literal("Custom delay (seconds; select Custom above)"),s.customItemDelaySeconds).setMin(1).setMax(3600).setDefaultValue(30).setSaveConsumer(v->s.customItemDelaySeconds=v).build());
  items.addEntry(e.startIntSlider(Text.literal("Static item rainbow strength (%)"),s.itemRainbowStrength,0,100).setDefaultValue(75).setSaveConsumer(v->s.itemRainbowStrength=v).build());
  var vanillaElements=builder.getOrCreateCategory(Text.literal("Vanilla element toggles"));
  vanillaElements.addEntry(e.startIntSlider(Text.literal("Item stack count opacity (%)"),s.itemCountOpacity,0,100).setDefaultValue(100).setSaveConsumer(v->s.itemCountOpacity=v).build());
  var plusElements=mods;
  for(HudElement element:HudElement.values()){
    if(element==HudElement.DEBUG_HUD)continue;
    var category=element.companion()?plusElements:vanillaElements;
    category.addEntry(e.startBooleanToggle(Text.literal("Rainbow " + element.label),s.rainbow(element)).setDefaultValue(true).setSaveConsumer(v->s.setRainbow(element,v)).build());
  }
  builder.setSavingRunnable(HudConfig::save); return builder.build();
 }
}
