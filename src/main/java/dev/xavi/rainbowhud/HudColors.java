package dev.xavi.rainbowhud;
import java.awt.Color;
import java.util.ArrayDeque;
import net.minecraft.util.Identifier;
import net.minecraft.client.gl.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderPipeline;
/** Pure colour math and scoped in-game drawing state. No change to resource textures or gameplay. */
public final class HudColors {
        private static final ThreadLocal<Frame> FRAME = ThreadLocal.withInitial(Frame::new);
    private static final class Frame { int depth; int chatDepth; int tabDepth; int hotbarDepth; int crosshairDepth; int companionDepth; int replayDepth; float hue; int rgb=0xFFFFFF; java.util.Deque<HudElement> elements=new ArrayDeque<>(); }
    public static void enter() {
        Frame f=FRAME.get();
        if(f.depth++==0) {
            float hue=Lighting.phase();
            f.hue=hue;
            f.rgb=Lighting.wave()?0xffffff:Lighting.tint(hue,HudConfig.settings.strength/100f);
        }
    }
    public static void leave() { Frame f=FRAME.get(); f.depth=Math.max(0,f.depth-1); }
    public static void enterChat() { enter(); FRAME.get().chatDepth++; }
    public static void leaveChat() { Frame f=FRAME.get(); f.chatDepth=Math.max(0,f.chatDepth-1); leave(); }
    public static void enterTab() { enter(); FRAME.get().tabDepth++; }
    public static void leaveTab() { Frame f=FRAME.get(); f.tabDepth=Math.max(0,f.tabDepth-1); leave(); }
    public static void enterDebug(){enter();pushElement(HudElement.DEBUG_HUD);}
    public static void leaveDebug(){popElement();leave();}
    private static boolean debug(){return element()==HudElement.DEBUG_HUD&&!chat()&&!tab();}
    public static int debugColor(int original,boolean background){
      if(!active()||!debug())return original;
      int opacity=background?HudConfig.settings.debugBackgroundOpacity:HudConfig.settings.debugTextOpacity;
      int alpha=((original>>>24)*opacity+50)/100;
      int rgb=elementRainbow(HudElement.DEBUG_HUD)&&!Lighting.wave()&&!Lighting.image()?chatBrightnessColor(original,currentHueRgb()):original&0xffffff;
      return (alpha<<24)|rgb;
    }
    public static void enterReplay(Object indicator){enter();FRAME.get().replayDepth++;ReplayIndicatorFade.enter(indicator);}
    public static void leaveReplay(){FRAME.get().replayDepth=Math.max(0,FRAME.get().replayDepth-1);leave();}
    public static boolean replay(){return FRAME.get().replayDepth>0;}
    public static int replayColor(int original){return active()&&replay()?apply(original,0xffffff,ReplayIndicatorFade.opacity()):original;}
    public static void enterMod(String name) {enter(); HudElement e=HudElement.valueOf(name); pushElement(e); FRAME.get().companionDepth++; if(e.region()>0)ItemTracker.begin(e.region());}
    public static void leaveMod() {HudElement e=element();if(e.region()>0)ItemTracker.end(e.region());popElement(); FRAME.get().companionDepth--;leave();}
    public static void enterBaseCrosshair(){enter();enterCrosshair();}
    public static void leaveBaseCrosshair(){leaveCrosshair();leave();}
    public static boolean companion(){return FRAME.get().companionDepth>0;}
    public static boolean baseCrosshair(){return FRAME.get().crosshairDepth>0;}
    public static boolean addonRainbow(){return active()&&companion()&&element()==HudElement.CROSSHAIR_ADDONS&&HudConfig.settings.rainbowCrosshair&&elementRainbow(element());}
    public static int centeredSpriteColor(int original,Identifier id){
      if(!active())return original;
      if(id.getPath().equals("hud/crosshair"))return crosshair(original);
      return texture(original,id);
    }
    public static RenderPipeline centeredSpritePipeline(RenderPipeline original,Identifier id){
      if(!active())return original;
      boolean base=id.getPath().equals("hud/crosshair");
      boolean colored=base?useColoredCrosshair():(HudConfig.settings.rainbowTextures&&elementRainbow(HudElement.ATTACK_INDICATOR)||HudConfig.settings.hudOpacity<100);
      RenderPipeline p=colored&&original==RenderPipelines.CROSSHAIR?RenderPipelines.GUI_TEXTURED:original;
      return waveTexture(id)?WavePattern.pipeline(p):ImagePattern.pipeline(p,imageTextureZone(id));
    }
    public static boolean addonBlend(boolean original){return addonRainbow()?false:original;}
    public static int addonPixel(int original){if(!active()||!companion()||element()!=HudElement.CROSSHAIR_ADDONS||original==0)return original;
      int rgb=addonRainbow()&&!Lighting.wave()&&!Lighting.image()?chatBrightnessColor(original,currentHueRgb()):original&0xffffff;
      return ((((original>>>24)*HudConfig.settings.crosshairAddonsOpacity+50)/100)<<24)|rgb;
    }
    public static int companionItemOpacity(){return companion()?HudConfig.settings.companionOpacity(element()):100;}
    public static int rawTexture(int original,Identifier id,int x,int y){
      if(!active())return original;
      if(companion()){
        if(element()==HudElement.TOTEM_COUNTER){return ItemTracker.textureTint(id,x,y,original);}
        return texture(original,id);
      }
      return playerListTexture(original);
    }
    public static void enterHotbar() {enter(); Frame f=FRAME.get(); if(f.hotbarDepth++==0)ItemTracker.begin(1);}
    public static void leaveHotbar() {Frame f=FRAME.get(); if(f.hotbarDepth>0&&--f.hotbarDepth==0)ItemTracker.end(1);leave();}
    public static void pushElement(HudElement element){FRAME.get().elements.push(element);}
    public static void popElement(){var stack=FRAME.get().elements;if(!stack.isEmpty())stack.pop();}
    public static HudElement element(){var e=FRAME.get().elements.peek();return e==null?HudElement.OTHER:e;}
    public static boolean elementRainbow(HudElement e){return HudConfig.settings.rainbow(e);}
    public static void withElement(HudElement e,Runnable action){pushElement(e);try{action.run();}finally{popElement();}}
    private static HudElement spriteElement(Identifier id){
      if(companion()||chat()||tab())return element();
      if(id==null)return element();String path=id.getPath();
      if(path.startsWith("textures/gui/sprites/"))path=path.substring(21);
      if(path.startsWith("boss_bar/"))return HudElement.BOSS_BAR;
      if(path.startsWith("mob_effect/")||path.startsWith("hud/effect_"))return HudElement.STATUS_EFFECTS;
      if(path.startsWith("spectator/"))return HudElement.SPECTATOR;
      if(path.contains("attack_indicator"))return HudElement.ATTACK_INDICATOR;
      if(path.startsWith("hud/heart/vehicle"))return HudElement.MOUNT_HEALTH;
      if(path.startsWith("hud/heart/"))return HudElement.HEALTH;
      if(path.startsWith("hud/food_"))return HudElement.HUNGER;
      if(path.startsWith("hud/armor_"))return HudElement.ARMOR;
      if(path.startsWith("hud/air"))return HudElement.AIR;
      if(path.startsWith("hud/experience_bar"))return HudElement.XP_BAR;
      if(path.startsWith("hud/jump_bar"))return HudElement.JUMP_BAR;
      if(path.startsWith("hud/locator_bar"))return HudElement.LOCATOR_BAR;
      if(path.startsWith("hud/hotbar_selection"))return HudElement.HOTBAR_SELECTION;
      if(path.startsWith("hud/hotbar_offhand"))return HudElement.HOTBAR_OFFHAND;
      if(path.startsWith("hud/hotbar"))return HudElement.HOTBAR_FRAME;
      return element();
    }
    public static int itemRegion(){if(!active())return 0;
      if(companion()){HudElement e=element();return e.region();}
      return FRAME.get().hotbarDepth>0&&HudConfig.settings.rainbowStaticHotbarItems?1:0;
    }
    public static boolean itemRainbowEnabled(int region){return switch(region){
      case 1->HudConfig.settings.rainbowStaticHotbarItems;
      case 2->HudConfig.settings.rainbowStaticTotemItems&&elementRainbow(HudElement.TOTEM_COUNTER);
      case 3->HudConfig.settings.rainbowStaticArmorItems&&elementRainbow(HudElement.ARMOR_HUD);
      default->false;};}
    public static boolean rainbowChatActive(){return active()&&chat()&&HudConfig.settings.rainbowChat;}
    public static boolean rainbowStyledTextActive(){return active()&&shouldRainbowText();}
    private static boolean shouldRainbowText(){
      if(replay()||Lighting.image())return false;
      if(debug())return elementRainbow(HudElement.DEBUG_HUD);
      if(chat())return HudConfig.settings.rainbowChat;
      if(tab())return HudConfig.settings.rainbowTab;
      return elementRainbow(element())&&(companion()?true:HudConfig.settings.rainbowText);
    }
    public static int currentHueRgb(){return FRAME.get().rgb;}
    // Preserve the brightness of the original style (including grey/white), replacing its hue only.
    public static int chatBrightnessColor(int source,int rainbow) {
        double value=(.2126*((source>>>16)&255)+.7152*((source>>>8)&255)+.0722*(source&255))/255.0;
        int r=(int)Math.round(((rainbow>>>16)&255)*value), g=(int)Math.round(((rainbow>>>8)&255)*value), b=(int)Math.round((rainbow&255)*value);
        return (r<<16)|(g<<8)|b;
    }
    public static void enterCrosshair() { FRAME.get().crosshairDepth++; }
    public static void leaveCrosshair() { Frame f=FRAME.get(); f.crosshairDepth=Math.max(0,f.crosshairDepth-1); }
    private static boolean chat() { return FRAME.get().chatDepth>0; }
    private static boolean tab() { return FRAME.get().tabDepth>0; }
    public static boolean active() {return FRAME.get().depth>0 && HudConfig.settings.enabled;}
    public static int texture(int original){return texture(original,null);}
    public static int texture(int original,Identifier id) { if(debug())return debugColor(original,false);return !active()?original:apply(original,(tab()?HudConfig.settings.rainbowTab:chat()?HudConfig.settings.rainbowChat:(companion()?true:HudConfig.settings.rainbowTextures)&&elementRainbow(spriteElement(id)))?FRAME.get().rgb:0xFFFFFF,(tab()?HudConfig.settings.tabOpacity:chat()?HudConfig.settings.chatOpacity:companion()?HudConfig.settings.companionOpacity(element()):HudConfig.settings.hudOpacity)); }
    public static int text(int original) { if(replay())return replayColor(original);if(active()&&debug())return apply(original,0xffffff,HudConfig.settings.debugTextOpacity);return !active()?original:apply(original,0xFFFFFF,element()==HudElement.ITEM_COUNT?HudConfig.settings.itemCountOpacity:(chat()?HudConfig.settings.chatOpacity:tab()?HudConfig.settings.tabOpacity:companion()?HudConfig.settings.companionOpacity(element()):HudConfig.settings.textOpacity)); }
    public static int background(int original) { if(debug())return debugColor(original,true);if(active()&&tab()&&HudConfig.settings.rainbowTab&&!Lighting.image())return tabBackground(original); return !active()?original:apply(original,0xFFFFFF,(chat()?HudConfig.settings.chatBackgroundOpacity:tab()?HudConfig.settings.tabOpacity:companion()?HudConfig.settings.companionOpacity(element()):HudConfig.settings.backgroundOpacity)); }
    private static int tabBackground(int original) {
      int a=((original>>>24)*HudConfig.settings.tabOpacity+50)/100;
      float light=(.2126f*((original>>>16)&255)+.7152f*((original>>>8)&255)+.0722f*(original&255))/255f;
      float value=Math.min(.45f,.23f+light*.22f);
      int rgb=backgroundRgb(Math.max(.6f,HudConfig.settings.strength/100f),value);
      return (a<<24)|rgb;
    }
    public static int filledBackground(int original) {
      if (!active() || FRAME.get().crosshairDepth>0) return original;
      if(Lighting.image()&&(chat()||tab()||debug()||companion()||element()==HudElement.SCOREBOARD))return background(original);
      if (chat() || tab()) return background(original);
      if(debug())return debugColor(original,true);
      if(!companion() && element()==HudElement.SCOREBOARD && elementRainbow(element())) {int a=((original>>>24)*HudConfig.settings.backgroundOpacity+50)/100; return (a<<24)|backgroundRgb(.75f,.25f);}
      if (!companion()) return original;
      int a=((original>>>24)*HudConfig.settings.companionOpacity(element())+50)/100;
      if (!elementRainbow(element())) return (a<<24)|(original&0xFFFFFF);
      // Keep dark panels dark and bright accents bright as hue shifts.
      float light=(.2126f*((original>>>16)&255)+.7152f*((original>>>8)&255)+.0722f*(original&255))/255f;
      float value=Math.min(1f, Math.max(.22f, light+.12f));
      int rainbow=backgroundRgb(HudConfig.settings.strength/100f,value);
      return (a<<24)|rainbow;
    }
    private static int backgroundRgb(float saturation,float value){
      if(HudConfig.settings.lightingMode==HudConfig.LightingMode.RAINBOW)return Color.HSBtoRGB(FRAME.get().hue,saturation,value)&0xffffff;
      return Lighting.scale(Lighting.wave()?0xffffff:currentHueRgb(),value);
    }
    public static boolean waveTexture(Identifier id){
      if(!Lighting.wave()||!active()||replay())return false;
      if(id!=null&&id.getPath().equals("hud/crosshair"))return HudConfig.settings.rainbowCrosshair;
      if(tab())return HudConfig.settings.rainbowTab;
      if(chat())return HudConfig.settings.rainbowChat;
      return (companion()||HudConfig.settings.rainbowTextures)&&elementRainbow(spriteElement(id));
    }
    public static boolean waveRawTexture(Identifier id){
      return (tab()||companion()&&element()!=HudElement.TOTEM_COUNTER)&&waveTexture(id);
    }
    public static boolean waveFill(){
      if(!active()||!Lighting.wave()||replay())return false;
      if(baseCrosshair())return HudConfig.settings.rainbowCrosshair;
      if(chat())return false; // Chat backing retains original dark contrast.
      if(tab())return HudConfig.settings.rainbowTab;
      if(companion()&&element()==HudElement.CROSSHAIR_ADDONS)return addonRainbow();
      return (companion()||element()==HudElement.SCOREBOARD||debug())&&elementRainbow(element());
    }
    public static HudConfig.ImageZone imageTextureZone(Identifier id){
      if(!Lighting.image()||!active()||replay()||chat()||tab())return null;
      if(id!=null&&id.getPath().equals("hud/crosshair"))return HudConfig.settings.rainbowCrosshair?HudConfig.ImageZone.CROSSHAIR:null;
      if(companion()&&element()==HudElement.CROSSHAIR_ADDONS)return addonRainbow()?HudConfig.ImageZone.CROSSHAIR:null;
      HudElement e=spriteElement(id);
      if(!(companion()||HudConfig.settings.rainbowTextures)||!elementRainbow(e))return null;
      return switch(e){case HOTBAR_FRAME,HOTBAR_SELECTION,HOTBAR_OFFHAND->HudConfig.ImageZone.HOTBAR;default->HudConfig.ImageZone.HUD;};
    }
    public static HudConfig.ImageZone imageFillZone(){
      if(!Lighting.image()||!active()||replay())return null;
      if(chat())return HudConfig.settings.rainbowChat?HudConfig.ImageZone.CHAT:null;
      if(tab())return HudConfig.settings.rainbowTab?HudConfig.ImageZone.TAB:null;
      if(baseCrosshair())return HudConfig.settings.rainbowCrosshair?HudConfig.ImageZone.CROSSHAIR:null;
      if(companion()&&element()==HudElement.CROSSHAIR_ADDONS)return addonRainbow()?HudConfig.ImageZone.CROSSHAIR:null;
      return (companion()||debug()||element()==HudElement.SCOREBOARD)&&elementRainbow(element())?HudConfig.ImageZone.HUD:null;
    }
    public static int playerListTexture(int original) { return active() && tab() ? apply(original,HudConfig.settings.rainbowTab?FRAME.get().rgb:0xFFFFFF,HudConfig.settings.tabOpacity) : original; }
    public static int crosshair(int original) {
        if (!active()) return original;
        int rgb=HudConfig.settings.rainbowCrosshair&&!Lighting.wave()&&!Lighting.image()?FRAME.get().rgb:original&0xFFFFFF;
        int alpha=((original>>>24)*HudConfig.settings.crosshairOpacity+50)/100;
        return (alpha<<24)|rgb;
    }
    public static boolean useColoredCrosshair() {return active()&&(HudConfig.settings.rainbowCrosshair||HudConfig.settings.crosshairOpacity<100);}
    public static int apply(int original,int tint,int opacity) {
        int a=((original>>>24)*opacity+50)/100;
        int r=(((original>>>16)&255)*((tint>>>16)&255)+127)/255;
        int g=(((original>>>8)&255)*((tint>>>8)&255)+127)/255;
        int b=((original&255)*(tint&255)+127)/255;
        return (a<<24)|(r<<16)|(g<<8)|b;
    }
}
