package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(PlayerListHud.class)
public abstract class PlayerListMixin {
 @WrapMethod(method="render") private void rainbowhud$tab(DrawContext ctx,int width,Scoreboard board,ScoreboardObjective obj,Operation<Void> original){
  HudColors.enterTab();try{original.call(ctx,width,board,obj);}finally{HudColors.leaveTab();}
 }
}
