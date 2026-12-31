package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@Pseudo
@Mixin(targets="com.replaymod.recording.gui.GuiRecordingOverlay",remap=false)
public abstract class ReplayRecordingCompatMixin {
 @WrapMethod(method="renderRecordingIndicator",remap=false)
 private void rainbowhud$indicator(DrawContext context,Operation<Void> original){
  HudColors.enterReplay(this);try{original.call(context);}finally{HudColors.leaveReplay();}
 }
}
