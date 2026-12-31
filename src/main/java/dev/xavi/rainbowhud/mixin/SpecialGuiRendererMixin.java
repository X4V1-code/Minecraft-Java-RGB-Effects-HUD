package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.ItemTintAccess;
import dev.xavi.rainbowhud.WavePattern;
import dev.xavi.rainbowhud.ImagePattern;
import dev.xavi.rainbowhud.Lighting;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.OversizedItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(SpecialGuiElementRenderer.class)
public abstract class SpecialGuiRendererMixin {
 @ModifyExpressionValue(method="renderElement(Lnet/minecraft/client/gui/render/state/special/SpecialGuiElementRenderState;Lnet/minecraft/client/gui/render/state/GuiRenderState;)V",at=@At(value="FIELD",target="Lnet/minecraft/client/gl/RenderPipelines;GUI_TEXTURED_PREMULTIPLIED_ALPHA:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
 private RenderPipeline rainbowhud$oversizedWave(RenderPipeline pipeline,SpecialGuiElementRenderState state,GuiRenderState gui){
  return state instanceof OversizedItemGuiElementRenderState oversized&&((ItemTintAccess)(Object)oversized.guiItemRenderState()).rainbowhud$hasItemWave()?(Lighting.image()?ImagePattern.itemPipeline(pipeline):WavePattern.itemPipeline(pipeline)):pipeline;
 }

 @ModifyConstant(method="renderElement(Lnet/minecraft/client/gui/render/state/special/SpecialGuiElementRenderState;Lnet/minecraft/client/gui/render/state/GuiRenderState;)V",constant=@Constant(intValue=-1))
 private int rainbowhud$oversizedTint(int original,SpecialGuiElementRenderState state,GuiRenderState gui){
  return state instanceof OversizedItemGuiElementRenderState oversized?((ItemTintAccess)(Object)oversized.guiItemRenderState()).rainbowhud$getTint():original;
 }
}
