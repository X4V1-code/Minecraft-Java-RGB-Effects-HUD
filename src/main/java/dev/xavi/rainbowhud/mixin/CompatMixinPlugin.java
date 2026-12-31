package dev.xavi.rainbowhud.mixin;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Set;
public final class CompatMixinPlugin implements IMixinConfigPlugin {
 private static final String COLORS="dev/xavi/rainbowhud/HudColors";
 public void onLoad(String p) {} public String getRefMapperConfig(){return null;}
 public boolean shouldApplyMixin(String target,String mixin){
  var loader=FabricLoader.getInstance();
  if(mixin.endsWith("BetterF3CompatMixin"))return loader.isModLoaded("betterf3");
  if(mixin.endsWith("ReplayRecordingCompatMixin"))return loader.isModLoaded("replaymod");
  if(mixin.endsWith("StatusTimerCompatMixin"))return loader.isModLoaded("statuseffecttimer");
  if(mixin.endsWith("CrosshairExtractorCompatMixin")||mixin.endsWith("CompanionCrosshairDrawAnchorMixin")||mixin.endsWith("PixelGridCompatMixin")||mixin.endsWith("PixelGridWaveCompatMixin"))return loader.isModLoaded("crosshairaddons");
  return loader.isModLoaded("totemcounter")||loader.isModLoaded("ukus-armor-hud");
 }
 public void acceptTargets(Set<String> a,Set<String> b){} public List<String> getMixins(){return null;}
 public void preApply(String t,ClassNode c,String m,IMixinInfo i){}
 public void postApply(String t,ClassNode c,String m,IMixinInfo i){
  if(!m.endsWith("CompanionHudAnchorMixin")&&!m.endsWith("CompanionXpAnchorMixin")&&!m.endsWith("CompanionCrosshairDrawAnchorMixin"))return;
  for(MethodNode method:c.methods){
   String origin=null;
   if(method.visibleAnnotations!=null)for(AnnotationNode a:method.visibleAnnotations){
    if(a.desc.equals("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;")&&a.values!=null)
     for(int k=0;k<a.values.size();k+=2)if(a.values.get(k).equals("mixin"))origin=String.valueOf(a.values.get(k+1));
   }
   if(m.endsWith("CompanionCrosshairDrawAnchorMixin")&&"walksy.crosshairaddons.mixin.GuiGraphicsMixin".equals(origin)){
    if(method.name.equals("renderSprite")&&method.desc.endsWith("IIIIIFF)V"))centeredSprite(method,7);
    if(method.name.equals("renderSpriteRegion")&&method.desc.endsWith("IIIIIIIIIFF)V"))centeredSprite(method,11);
   }
   String element=null;
   if("net.uku3lig.totemcounter.mixin.MixinGui".equals(origin)&&method.name.contains("renderCounter"))element="TOTEM_COUNTER";
   if("ru.berdinskiybear.armorhud.mixin.MixinGui".equals(origin)&&method.name.contains("drawArmorHud"))element="ARMOR_HUD";
   if("net.uku3lig.totemcounter.mixin.MixinExperienceBarRenderer".equals(origin)&&method.name.contains("hideExperienceBar"))element="TOTEM_COUNTER_XP";
   if(element!=null&&method.desc.endsWith(")V")){scope(method,element);LoggerFactory.getLogger("Rainbow HUD").info("Scoped {} companion renderer: {}",element,method.name);}
  }
 }
 private static void centeredSprite(MethodNode method,int colorSlot){
  String identifier="L"+FabricLoader.getInstance().getMappingResolver().mapClassName("intermediary","net.minecraft.class_2960").replace('.','/')+";";
  String pipeline="Lcom/mojang/blaze3d/pipeline/RenderPipeline;";
  InsnList entry=new InsnList();
  entry.add(new VarInsnNode(Opcodes.ILOAD,colorSlot));entry.add(new VarInsnNode(Opcodes.ALOAD,2));
  entry.add(new MethodInsnNode(Opcodes.INVOKESTATIC,COLORS,"centeredSpriteColor","(I"+identifier+")I",false));entry.add(new VarInsnNode(Opcodes.ISTORE,colorSlot));
  entry.add(new VarInsnNode(Opcodes.ALOAD,1));entry.add(new VarInsnNode(Opcodes.ALOAD,2));
  entry.add(new MethodInsnNode(Opcodes.INVOKESTATIC,COLORS,"centeredSpritePipeline","("+pipeline+identifier+")"+pipeline,false));entry.add(new VarInsnNode(Opcodes.ASTORE,1));
  method.instructions.insert(entry);method.maxStack=Math.max(2,method.maxStack);
  LoggerFactory.getLogger("Rainbow HUD").info("Scoped centered crosshair sprite: {}",method.name);
 }
 private static void scope(MethodNode method,String element){
  LabelNode start=new LabelNode(),end=new LabelNode(),handler=new LabelNode();
  InsnList entry=new InsnList();entry.add(new LdcInsnNode(element));entry.add(new MethodInsnNode(Opcodes.INVOKESTATIC,COLORS,"enterMod","(Ljava/lang/String;)V",false));entry.add(start);method.instructions.insert(entry);
  for(AbstractInsnNode n:method.instructions.toArray())if(n.getOpcode()==Opcodes.RETURN)method.instructions.insertBefore(n,new MethodInsnNode(Opcodes.INVOKESTATIC,COLORS,"leaveMod","()V",false));
  method.instructions.add(end);method.instructions.add(handler);method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,COLORS,"leaveMod","()V",false));method.instructions.add(new InsnNode(Opcodes.ATHROW));
  method.tryCatchBlocks.add(new TryCatchBlockNode(start,end,handler,null));
  method.maxStack=Math.max(method.maxStack,2);
 }
}
