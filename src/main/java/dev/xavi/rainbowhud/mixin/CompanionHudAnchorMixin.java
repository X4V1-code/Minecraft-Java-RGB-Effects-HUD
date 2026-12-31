package dev.xavi.rainbowhud.mixin;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(value=InGameHud.class,priority=500)
public abstract class CompanionHudAnchorMixin {}
