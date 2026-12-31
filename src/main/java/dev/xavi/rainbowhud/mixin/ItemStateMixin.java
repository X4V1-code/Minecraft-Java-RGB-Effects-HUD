package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.ItemTintAccess;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
@Mixin(ItemGuiElementRenderState.class)
public abstract class ItemStateMixin implements ItemTintAccess {
 @Unique private int rainbowhud$tint=-1;
 @Unique private boolean rainbowhud$itemWave;
 @Override public boolean rainbowhud$hasItemWave(){return rainbowhud$itemWave;}
 @Override public void rainbowhud$setItemWave(boolean enabled){rainbowhud$itemWave=enabled;}
 @Override public int rainbowhud$getTint(){return rainbowhud$tint;}
 @Override public void rainbowhud$setTint(int value){rainbowhud$tint=value;}
}
