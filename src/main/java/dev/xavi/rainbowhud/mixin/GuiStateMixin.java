package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.WavePattern;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(GuiRenderState.class)
public abstract class GuiStateMixin {
 @ModifyVariable(method="addPreparedTextElement",at=@At("HEAD"),argsOnly=true)
 private SimpleGuiElementRenderState rainbowhud$glyphWave(SimpleGuiElementRenderState state){return WavePattern.textActive()?WavePattern.wrap(state):state;}
}
