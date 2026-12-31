package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.HudColors;
import dev.xavi.rainbowhud.HudConfig;
import dev.xavi.rainbowhud.Lighting;
import dev.xavi.rainbowhud.ImagePattern;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(targets="main.walksy.lib.core.render.PixelGridRenderer$GridQuads",remap=false)
public abstract class PixelGridWaveCompatMixin {
 @Shadow @Final private Matrix3x2f pose;
 @Shadow @Final private float x;
 @Shadow @Final private float y;
 @Shadow @Final private int step;
 @Shadow @Final private int pixelSize;
 @Shadow @Final private short[] cells;
 @Shadow @Final private int[] colors;
 @Inject(method="<init>",at=@At("RETURN"),remap=false)
 private void rainbowhud$wavePixels(CallbackInfo ci){
  if((!Lighting.wave()&&!Lighting.image())||!HudColors.addonRainbow())return;
  float phase=Lighting.phase(),width=HudConfig.settings.waveLength,saturation=HudConfig.settings.strength/100f;
  for(int i=0;i<colors.length;i++){
   int original=colors[i];if(original==0)continue;
   float px=x+cells[2*i]*step+pixelSize*.5f,py=y+cells[2*i+1]*step+pixelSize*.5f;
   float sx=pose.m00()*px+pose.m10()*py+pose.m20(),sy=pose.m01()*px+pose.m11()*py+pose.m21();
   float hue=Lighting.waveHue(phase,sx,sy,width,HudConfig.settings.waveDirection);
   colors[i]=Lighting.image()?ImagePattern.sampleCrosshair(sx,sy,original):(original&0xff000000)|HudColors.chatBrightnessColor(original,Lighting.tint(hue,saturation));
  }
 }
}
