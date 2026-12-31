package dev.xavi.rainbowhud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
public final class ItemTracker {
 private record Slot(int region,int x,int y){}
 private static final class Entry { ItemStack stack;long since,lastSeen;Entry(ItemStack s,long n){stack=s.copy();since=lastSeen=n;} }
 private record TextureEntry(Identifier id,long since,long lastSeen){}
 private static final Map<Slot,TextureEntry> textures=new HashMap<>();
 private static final Map<Slot,Entry> entries=new HashMap<>();
 private static final Set<Slot> seen=new HashSet<>();
 private static Object world;
 private static final EquipmentSlot[] ARMOR_SLOTS={EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD};
 public static void begin(int region){
  MinecraftClient client=MinecraftClient.getInstance();
  Object current=client==null?null:client.world;
  if(current!=world){entries.clear();textures.clear();seen.clear();world=current;}
  seen.removeIf(k->k.region==region);
 }
 public static void end(int region){entries.keySet().removeIf(k->k.region==region&&!seen.contains(k));textures.keySet().removeIf(k->k.region==region&&!seen.contains(k));}
 /** Armor durability is drawn separately. The same equipped icon should not become
  * "new" on every hit, repair, or HUD movement. Other model-changing components
  * (trim, enchantment, colour, custom model data, etc.) still reset the timer. */
 static boolean sameArmor(ItemStack previous,ItemStack current){
  if(!ItemStack.areItemsEqual(previous,current))return false;
  var a=previous.getComponents();var b=current.getComponents();
  for(var type:a.getTypes())if(type!=DataComponentTypes.DAMAGE&&!Objects.equals(a.get(type),b.get(type)))return false;
  for(var type:b.getTypes())if(type!=DataComponentTypes.DAMAGE&&!Objects.equals(a.get(type),b.get(type)))return false;
  return true;
 }
 private static Slot armorSlot(ItemStack stack,LivingEntity entity,int seed){
  if(entity!=null){
   for(var slot:ARMOR_SLOTS)if(entity.getEquippedStack(slot)==stack)return new Slot(3,slot.ordinal(),entity.getId());
  }
  // uku's Armor HUD supplies a stable per-display-slot seed; use it for copied stacks.
  return new Slot(3,~seed,entity==null?0:entity.getId());
 }
 public static int tint(ItemStack stack,ItemGuiElementRenderState state,LivingEntity entity,int seed){
  return tintAt(stack,state,entity,seed,System.nanoTime());
 }
 static int tintAt(ItemStack stack,ItemGuiElementRenderState state,LivingEntity entity,int seed,long now){
  ItemTintAccess access=(ItemTintAccess)(Object)state;access.rainbowhud$setItemWave(false);
  int region=HudColors.itemRegion();if(region==0||stack.isEmpty())return -1;
  int alpha=HudColors.companionItemOpacity(); int base=HudColors.apply(-1,0xffffff,alpha);
  if(!HudColors.itemRainbowEnabled(region))return base;
  var m=state.pose();int x=Math.round(m.m00()*state.x()+m.m10()*state.y()+m.m20());int y=Math.round(m.m01()*state.x()+m.m11()*state.y()+m.m21());
  Slot slot=region==3?armorSlot(stack,entity,seed):new Slot(region,x,y);seen.add(slot);Entry entry=entries.get(slot);
  if(entry==null||now-entry.lastSeen>1_000_000_000L||!(region==3?sameArmor(entry.stack,stack):ItemStack.areItemsAndComponentsEqual(entry.stack,stack))){entries.put(slot,new Entry(stack,now));return base;}
  entry.lastSeen=now;double seconds=(now-entry.since)/1e9-HudConfig.settings.staticItemDelaySeconds();if(seconds<0)return base;
  float hue=(float)((seconds/Math.max(1,HudConfig.settings.cycleSeconds))%1.0);float sat=HudConfig.settings.itemRainbowStrength/100f*(float)Math.min(1,seconds/.8);
  if(Lighting.wave()||Lighting.image()&&ImagePattern.available(HudConfig.ImageZone.ITEM)){
   access.rainbowhud$setItemWave(true);return WavePattern.encodeItemStrength(base,sat);
  }
  return HudColors.apply(base,Lighting.itemTint(hue,sat,x+8,y+8,(float)Math.min(1,seconds/.8)),100);
 }

 private static double textureAge(Identifier id,int x,int y){
  if(!HudColors.itemRainbowEnabled(2))return -1;
  Slot slot=new Slot(2,x,y);seen.add(slot);long now=System.nanoTime();TextureEntry old=textures.get(slot);
  if(old==null||!old.id.equals(id)||now-old.lastSeen>1_000_000_000L){textures.put(slot,new TextureEntry(id,now,now));return -1;}
  textures.put(slot,new TextureEntry(id,old.since,now));
  return (now-old.since)/1e9-HudConfig.settings.staticItemDelaySeconds();
 }
 public static float textureWaveStrength(Identifier id,int x,int y){
  double seconds=textureAge(id,x,y);
  return seconds<0?-1f:HudConfig.settings.itemRainbowStrength/100f*(float)Math.min(1,seconds/.8);
 }
 public static int textureTint(Identifier id,int x,int y,int original){
  int base=HudColors.apply(original,0xffffff,HudColors.companionItemOpacity());
  double seconds=textureAge(id,x,y);if(seconds<0)return base;
  float h=(float)((seconds/Math.max(1,HudConfig.settings.cycleSeconds))%1.0);
  return HudColors.apply(base,Lighting.itemTint(h,HudConfig.settings.itemRainbowStrength/100f*(float)Math.min(1,seconds/.8),x+8,y+8,(float)Math.min(1,seconds/.8)),100);
 }
}
