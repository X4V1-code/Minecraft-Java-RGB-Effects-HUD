package dev.xavi.rainbowhud.mixin;

import dev.xavi.rainbowhud.CritParticleAccess;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
    private void rainbowhud$markCritParticle(ParticleEffect effect, double x, double y, double z,
            double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        var type = effect.getType();
        if (type != ParticleTypes.CRIT && type != ParticleTypes.ENCHANTED_HIT) return;
        if (cir.getReturnValue() instanceof CritParticleAccess particle)
            particle.rainbowhud$markCrit(type == ParticleTypes.ENCHANTED_HIT);
    }
}
