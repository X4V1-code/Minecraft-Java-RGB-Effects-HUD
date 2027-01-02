package dev.xavi.rainbowhud;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public final class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("rainbow-hud.json");
    public static Settings settings = new Settings();
    public static final class Settings {
        public boolean enabled = true;
        public boolean rainbowTextures = true;
        public boolean rainbowCritParticles = false;
        public boolean rainbowEnchantedHitParticles = true;
        public int critParticleStrength = 100;
        public boolean rainbowText = true;
        public int cycleSeconds = 60;
        public LightingMode lightingMode = LightingMode.RAINBOW;
        public int solidColor = 0x44d62c;
        public WaveDirection waveDirection = WaveDirection.LEFT_TO_RIGHT;
        public int waveLength = 160;
        public int reactiveIdleColor = 0xffffff;
        public int reactiveFlashColor = 0x44d62c;
        public boolean reactiveRandomColor = false;
        public int reactiveDurationMs = 500;
        public int breathingColor = 0x44d62c;
        public int breathingSeconds = 4;
        public int breathingMinBrightness = 25;
        public java.util.Map<String,ImageSettings> images = new java.util.HashMap<>();
        public ImageSettings image(ImageZone zone){
          if(images==null)images=new java.util.HashMap<>();
          return images.computeIfAbsent(zone.name(), key->new ImageSettings(zone.defaultSize));
        }
        public int strength = 55;
        public int hudOpacity = 85;
        public int textOpacity = 65;
        public int itemCountOpacity = 100;
        public int debugTextOpacity = 85;
        public int debugBackgroundOpacity = 50;
        public java.util.Map<String,Boolean> elementRainbow = new java.util.HashMap<>();
        public boolean rainbow(HudElement e){return elementRainbow==null||elementRainbow.getOrDefault(e.name(),true);}
        public void setRainbow(HudElement e,boolean enabled){if(elementRainbow==null)elementRainbow=new java.util.HashMap<>();elementRainbow.put(e.name(),enabled);}
        public int backgroundOpacity = 60;
        public boolean rainbowCrosshair = true;
        public int crosshairOpacity = 100;
        public int chatOpacity = 65;
        public int chatBackgroundOpacity = 60;
        public int tabOpacity = 85;
        public boolean replayIndicatorFade = true;
        public int replayIndicatorOpacity = 25;
        public int replayFadeDelaySeconds = 5;
        public int replayFadeDurationSeconds = 2;
        public int statusTimerOpacity = 100;
        public int totemCounterOpacity = 100;
        public int armorHudOpacity = 85;
        public int crosshairAddonsOpacity = 100;
        public boolean rainbowStaticArmorItems = true;
        public boolean rainbowStaticTotemItems = true;
        public int companionOpacity(HudElement e){return switch(e){
          case STATUS_TIMER -> statusTimerOpacity; case TOTEM_COUNTER,TOTEM_COUNTER_XP -> totemCounterOpacity;
          case ARMOR_HUD -> armorHudOpacity; case CROSSHAIR_ADDONS -> crosshairAddonsOpacity; default -> 100;
        };}
        public boolean rainbowChat = true;
        public boolean rainbowTab = true;
        public boolean rainbowStaticHotbarItems = true;
        public DelayPreset staticItemDelay = DelayPreset.S30;
        public int customItemDelaySeconds = 30;
        public int itemRainbowStrength = 75;
        public int staticItemDelaySeconds() { return staticItemDelay==null || staticItemDelay==DelayPreset.CUSTOM ? customItemDelaySeconds : staticItemDelay.seconds; }
        void sanitize() { if(images==null)images=new java.util.HashMap<>(); for(ImageZone zone:ImageZone.values()){ImageSettings i=image(zone);if(i.file==null)i.file="";i.strength=clamp(i.strength,0,100);i.tileSize=clamp(i.tileSize,8,1000);if(i.placement==null)i.placement=ImagePlacement.TILE;} if(lightingMode==null)lightingMode=LightingMode.RAINBOW; if(waveDirection==null)waveDirection=WaveDirection.LEFT_TO_RIGHT; solidColor&=0xffffff; reactiveIdleColor&=0xffffff; reactiveFlashColor&=0xffffff; waveLength=clamp(waveLength,20,1000); reactiveDurationMs=clamp(reactiveDurationMs,50,3000); breathingColor&=0xffffff; breathingSeconds=clamp(breathingSeconds,1,60); breathingMinBrightness=clamp(breathingMinBrightness,0,100); cycleSeconds=clamp(cycleSeconds,1,300); strength=clamp(strength,0,100); critParticleStrength=clamp(critParticleStrength,0,100); hudOpacity=clamp(hudOpacity,0,100); textOpacity=clamp(textOpacity,0,100); itemCountOpacity=clamp(itemCountOpacity,0,100); debugTextOpacity=clamp(debugTextOpacity,0,100); debugBackgroundOpacity=clamp(debugBackgroundOpacity,0,100); if(elementRainbow==null)elementRainbow=new java.util.HashMap<>(); backgroundOpacity=clamp(backgroundOpacity,0,100); crosshairOpacity=clamp(crosshairOpacity,0,100); chatOpacity=clamp(chatOpacity,0,100); chatBackgroundOpacity=clamp(chatBackgroundOpacity,0,100); tabOpacity=clamp(tabOpacity,0,100); replayIndicatorOpacity=clamp(replayIndicatorOpacity,0,100); replayFadeDelaySeconds=clamp(replayFadeDelaySeconds,0,120); replayFadeDurationSeconds=clamp(replayFadeDurationSeconds,0,30); statusTimerOpacity=clamp(statusTimerOpacity,0,100); totemCounterOpacity=clamp(totemCounterOpacity,0,100); armorHudOpacity=clamp(armorHudOpacity,0,100); crosshairAddonsOpacity=clamp(crosshairAddonsOpacity,0,100); if(staticItemDelay==null)staticItemDelay=DelayPreset.S30; customItemDelaySeconds=clamp(customItemDelaySeconds,1,3600); itemRainbowStrength=clamp(itemRainbowStrength,0,100); }
    }
    public enum LightingMode {
        RAINBOW("Colour cycle"),SOLID("Solid colour"),WAVE("Moving RGB gradient"),REACTIVE("Reactive keypress"),BREATHING_SOLID("Breathing (solid colour)"),BREATHING_CYCLE("Breathing (cycling colours)"),CUSTOM_IMAGE("Custom image");
        private final String label;LightingMode(String label){this.label=label;}public String label(){return label;}
    }
    public enum ImageZone {
        CHAT("Chat background",180),TAB("Tab background",180),HUD("HUD graphics and backgrounds",48),ITEM("Item icons",24),CROSSHAIR("Crosshair",24),HOTBAR("Hotbar frame",96);
        public final String label;public final int defaultSize;
        ImageZone(String label,int defaultSize){this.label=label;this.defaultSize=defaultSize;}
    }
    public enum ImagePlacement { TILE("Tile across screen"),SCREEN("Fit across screen");
        private final String label;ImagePlacement(String label){this.label=label;}public String label(){return label;}
    }
    public static final class ImageSettings {
        public String file="";
        public int strength=75;
        public int tileSize=48;
        public ImagePlacement placement=ImagePlacement.TILE;
        public ImageSettings(){}
        public ImageSettings(int size){tileSize=size;}
    }
    public enum WaveDirection {
        LEFT_TO_RIGHT("Left to right"),RIGHT_TO_LEFT("Right to left"),TOP_TO_BOTTOM("Top to bottom"),BOTTOM_TO_TOP("Bottom to top");
        private final String label;WaveDirection(String label){this.label=label;}public String label(){return label;}
    }
    public enum DelayPreset {
        S5(5), S10(10), S20(20), S30(30), S40(40), S45(45), S50(50), S60(60), CUSTOM(0);
        public final int seconds;
        DelayPreset(int seconds){this.seconds=seconds;}
        public String label(){return this==CUSTOM?"Custom":seconds+" seconds";}
    }
    private static int clamp(int value,int min,int max) { return Math.max(min, Math.min(max,value)); }
    public static void load() {
        try { if (Files.isRegularFile(PATH)) { Settings parsed = GSON.fromJson(Files.readString(PATH),Settings.class); if (parsed != null) settings=parsed; } settings.sanitize(); }
        catch (Exception e) { LoggerFactory.getLogger("Rainbow HUD").warn("Could not read Rainbow HUD config; using defaults", e); settings=new Settings(); }
        if (!Files.exists(PATH)) save();
    }
    public static void save() {
        settings.sanitize();
        try { Files.createDirectories(PATH.getParent()); Files.writeString(PATH,GSON.toJson(settings)); }
        catch (IOException e) { LoggerFactory.getLogger("Rainbow HUD").warn("Could not save Rainbow HUD configuration",e); }
    }
}
