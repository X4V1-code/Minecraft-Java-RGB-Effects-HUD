package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.xavi.rainbowhud.HudColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo
@Mixin(targets="main.walksy.lib.core.render.PixelGridRenderer",remap=false)
public abstract class PixelGridCompatMixin {
 @ModifyExpressionValue(method="render",at=@At(value="INVOKE",target="Lmain/walksy/lib/api/config/value/PixelGrid;getColor(II)I",ordinal=1,remap=false),remap=false)
 private static int rainbowhud$pixel(int original){return HudColors.addonPixel(original);}
}
