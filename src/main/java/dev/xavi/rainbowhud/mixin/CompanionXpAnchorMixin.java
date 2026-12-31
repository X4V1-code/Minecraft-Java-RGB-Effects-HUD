package dev.xavi.rainbowhud.mixin;
import net.minecraft.client.gui.hud.bar.ExperienceBar;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(value=ExperienceBar.class,priority=500)
public abstract class CompanionXpAnchorMixin {}
