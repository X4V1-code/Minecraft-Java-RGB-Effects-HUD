package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo
@Mixin(targets="walksy.crosshairaddons.graphics.CrosshairExtractor",remap=false)
public abstract class CrosshairExtractorCompatMixin {
 @WrapMethod(method="extract",remap=false)
 private void rainbowhud$scope(DrawContext ctx,Operation<Void> original){HudColors.enterMod("CROSSHAIR_ADDONS");try{original.call(ctx);}finally{HudColors.leaveMod();}}
 @ModifyExpressionValue(method="extract",at=@At(value="FIELD",target="Lwalksy/crosshairaddons/config/Config;environmentBlend:Z",remap=false),remap=false)
 private boolean rainbowhud$blend(boolean original){return HudColors.addonBlend(original);}
}
