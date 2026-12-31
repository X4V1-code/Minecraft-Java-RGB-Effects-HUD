package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.HudColors;
import dev.xavi.rainbowhud.WavePattern;
import dev.xavi.rainbowhud.Lighting;
import dev.xavi.rainbowhud.ImagePattern;
import dev.xavi.rainbowhud.HudConfig;
import dev.xavi.rainbowhud.HudElement;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.Sprite;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import dev.xavi.rainbowhud.ItemTracker;
import dev.xavi.rainbowhud.ItemTintAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
 // All simple and alpha-only sprite draws forward here; tint once.
 @ModifyVariable(method="drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIII)V",at=@At("HEAD"),argsOnly=true,ordinal=4)
 private int rainbowhud$tintGraphic(int colour,RenderPipeline pipeline,Identifier id,int x,int y,int w,int h,int original) {
  return id.getPath().equals("hud/crosshair") ? HudColors.crosshair(colour) : HudColors.texture(colour,id);
 }
 // Cropped, stretched sprites bypass the whole-sprite overload. Non-stretch sprites forward to it.
 @ModifyArgs(method="drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIIIIIII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/DrawContext;drawSpriteRegion(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/texture/Sprite;IIIIIIIII)V"))
 private void rainbowhud$tintCroppedGraphic(Args args) { Sprite sprite=args.get(1); int colour=args.get(10); args.set(10,HudColors.texture(colour,sprite.getContents().getId())); if(HudColors.waveTexture(sprite.getContents().getId()))args.set(0,WavePattern.pipeline(args.get(0))); else if(Lighting.image())args.set(0,ImagePattern.pipeline(args.get(0),HudColors.imageTextureZone(sprite.getContents().getId()))); }
 // ReplayMod's old GUI renderer uses the raw quad overload, not drawTexture.
 @ModifyVariable(method="drawTexturedQuad(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIIFFFFI)V",at=@At("HEAD"),argsOnly=true,ordinal=4)
 private int rainbowhud$replayIndicatorAlpha(int original){return HudColors.replayColor(original);}
 @WrapMethod(method="drawStackCount") private void rainbowhud$count(TextRenderer renderer,ItemStack stack,int x,int y,String override,Operation<Void> original) {HudColors.withElement(HudElement.ITEM_COUNT,()->original.call(renderer,stack,x,y,override));}
 @ModifyVariable(method="fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V",at=@At("HEAD"),argsOnly=true,ordinal=4)
 private int rainbowhud$chatTabBackground(int colour){return HudColors.filledBackground(colour);}
 @ModifyVariable(method="drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIII)V",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private RenderPipeline rainbowhud$crosshairPipeline(RenderPipeline pipeline,RenderPipeline original,Identifier id,int x,int y,int w,int h,int color){RenderPipeline p=id.getPath().equals("hud/crosshair")&&HudColors.useColoredCrosshair()?RenderPipelines.GUI_TEXTURED:pipeline;return HudColors.waveTexture(id)?WavePattern.pipeline(p):ImagePattern.pipeline(p,HudColors.imageTextureZone(id));}

 @WrapMethod(method="drawTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIFFIIIIIII)V")
 private void rainbowhud$rawWave(RenderPipeline pipeline,Identifier id,int x,int y,float u,float v,int w,int h,int rw,int rh,int tw,int th,int colour,Operation<Void> original){
  if((Lighting.wave()||Lighting.image())&&HudColors.active()&&HudColors.companion()&&HudColors.element()==HudElement.TOTEM_COUNTER){
   int base=HudColors.apply(colour,0xffffff,HudColors.companionItemOpacity());
   float strength=ItemTracker.textureWaveStrength(id,x,y);
   RenderPipeline themed=Lighting.image()?ImagePattern.itemPipeline(pipeline):WavePattern.itemPipeline(pipeline);
   if(strength>=0&&themed!=pipeline){pipeline=themed;colour=WavePattern.encodeItemStrength(base,strength);}
   else colour=base;
  }else{
   if(HudColors.waveRawTexture(id))pipeline=WavePattern.pipeline(pipeline);
   else if(Lighting.image()&&HudColors.companion())pipeline=ImagePattern.pipeline(pipeline,HudColors.imageTextureZone(id));
   colour=HudColors.rawTexture(colour,id,x,y);
  }
  original.call(pipeline,id,x,y,u,v,w,h,rw,rh,tw,th,colour);
 }
 @ModifyVariable(method="fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private RenderPipeline rainbowhud$waveFillPipeline(RenderPipeline pipeline){return HudColors.waveFill()?WavePattern.pipeline(pipeline):ImagePattern.pipeline(pipeline,HudColors.imageFillZone());}
 @WrapOperation(method="drawItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;III)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/render/state/GuiRenderState;addItem(Lnet/minecraft/client/gui/render/state/ItemGuiElementRenderState;)V"))
 private void rainbowhud$trackItem(GuiRenderState state,ItemGuiElementRenderState item,Operation<Void> original,LivingEntity entity,World world,ItemStack stack,int x,int y,int seed){
  ((ItemTintAccess)(Object)item).rainbowhud$setTint(ItemTracker.tint(stack,item,entity,seed));original.call(state,item);
 }
}
