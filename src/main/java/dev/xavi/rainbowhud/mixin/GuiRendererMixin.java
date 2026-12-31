package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.ItemTintAccess;
import dev.xavi.rainbowhud.WaveAccess;
import dev.xavi.rainbowhud.WavePattern;
import dev.xavi.rainbowhud.ImagePattern;
import dev.xavi.rainbowhud.Lighting;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
 @Inject(method="render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",at=@At("HEAD"))
 private void rainbowhud$frame(GpuBufferSlice fog,CallbackInfo ci){WavePattern.prepareFrame();ImagePattern.prepareFrame();}
 @Inject(method="close",at=@At("HEAD")) private void rainbowhud$close(CallbackInfo ci){WavePattern.close();ImagePattern.close();}
 @WrapOperation(method="render(Lnet/minecraft/client/gui/render/GuiRenderer$Draw;Lcom/mojang/blaze3d/systems/RenderPass;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;)V",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"))
 private void rainbowhud$bind(RenderPass pass,RenderPipeline pipeline,Operation<Void> original){original.call(pass,pipeline);WavePattern.bind(pass,pipeline);ImagePattern.bind(pass,pipeline);}
 @WrapMethod(method="method_71058")
 private void rainbowhud$prepareText(TextGuiElementRenderState state,Operation<Void> original){
  boolean was=WavePattern.textActive(); WavePattern.setText(((WaveAccess)(Object)state).rainbowhud$hasWave());
  try{original.call(state);}finally{WavePattern.setText(was);}
 }

 @ModifyExpressionValue(method="prepareItem",at=@At(value="FIELD",target="Lnet/minecraft/client/gl/RenderPipelines;GUI_TEXTURED_PREMULTIPLIED_ALPHA:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
 private RenderPipeline rainbowhud$itemWavePipeline(RenderPipeline pipeline,ItemGuiElementRenderState state,float u,float v,int size,int atlasSize){
  return ((ItemTintAccess)(Object)state).rainbowhud$hasItemWave()?(Lighting.image()?ImagePattern.itemPipeline(pipeline):WavePattern.itemPipeline(pipeline)):pipeline;
 }
 @ModifyConstant(method="prepareItem",constant=@Constant(intValue=-1))
 private int rainbowhud$itemTint(int colour,ItemGuiElementRenderState state,float u,float v,int size,int atlasSize){return ((ItemTintAccess)(Object)state).rainbowhud$getTint();}
}
