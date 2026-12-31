package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.HudColors;
import dev.xavi.rainbowhud.Lighting;
import dev.xavi.rainbowhud.WaveAccess;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.render.state.TextGuiElementRenderState;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(TextGuiElementRenderState.class)
public abstract class TextStateMixin implements WaveAccess {
 @Unique private boolean rainbowhud$wave;
 @Override public boolean rainbowhud$hasWave(){return rainbowhud$wave;}
 @Shadow @Final @Mutable public int color;
 @Shadow @Final @Mutable public OrderedText orderedText;
 @Shadow @Final @Mutable public int backgroundColor;
 @Inject(method="<init>",at=@At("RETURN"))
 private void rainbowhud$transform(CallbackInfo ci) {
  if (HudColors.active()) {
   rainbowhud$wave=Lighting.wave()&&HudColors.rainbowStyledTextActive();
   if (!rainbowhud$wave&&HudColors.rainbowStyledTextActive()) {
    final int originalColor=color; final int hue=HudColors.currentHueRgb(); final OrderedText originalText=orderedText;
    orderedText=visitor->originalText.accept((index,style,codePoint)->{
      int source=style.getColor()==null?originalColor:style.getColor().getRgb();
      return visitor.accept(index,style.withColor(HudColors.chatBrightnessColor(source,hue)),codePoint);
    });
   }
   color=HudColors.text(color); backgroundColor=HudColors.background(backgroundColor);
  }
 }
}
