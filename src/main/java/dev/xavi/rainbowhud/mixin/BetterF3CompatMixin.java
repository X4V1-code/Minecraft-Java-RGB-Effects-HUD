package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import java.util.List;
@Pseudo
@Mixin(targets="me.cominixo.betterf3.utils.DebugRenderer",remap=false)
public abstract class BetterF3CompatMixin {
 @WrapMethod(method={"drawLeftText","drawRightText"},remap=false)
 private static void rainbowhud$column(List<?> lines,DrawContext ctx,MinecraftClient client,TextRenderer renderer,List<?> raw,Operation<Void> original){
  HudColors.enterDebug();try{original.call(lines,ctx,client,renderer,raw);}finally{HudColors.leaveDebug();}
 }
}
