package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@Pseudo
@Mixin(targets="se.icus.mag.statuseffecttimer.StatusEffectTimerRenderer",remap=false)
public abstract class StatusTimerCompatMixin {
 @WrapMethod(method="drawStatusEffectOverlay",remap=false)
 private void rainbowhud$scope(MinecraftClient client,DrawContext ctx,StatusEffectInstance effect,int x,int y,Operation<Void> original){
  HudColors.enterMod("STATUS_TIMER");try{original.call(client,ctx,effect,x,y);}finally{HudColors.leaveMod();}
 }
}
