package dev.xavi.rainbowhud.mixin;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(value=DrawContext.class,priority=500)
public abstract class CompanionCrosshairDrawAnchorMixin {}
