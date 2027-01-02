package dev.xavi.rainbowhud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.xavi.rainbowhud.CritParticleAccess;
import dev.xavi.rainbowhud.CritParticleColors;
import dev.xavi.rainbowhud.Lighting;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.world.ClientWorld;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BillboardParticle.class)
public abstract class BillboardParticleMixin extends Particle implements CritParticleAccess {
    @Unique private byte rainbowhud$critKind;
    @Unique private float rainbowhud$critWorldHue;
    protected BillboardParticleMixin(ClientWorld world,double x,double y,double z){ super(world,x,y,z); }

    @Override public void rainbowhud$markCrit(boolean enchanted) {
        rainbowhud$critKind=(byte)(enchanted?2:1);
    }

    @Inject(method="renderVertex",at=@At("HEAD"))
    private void rainbowhud$sampleCritPosition(BillboardParticleSubmittable submission, Quaternionf rotation,
            float cameraX,float cameraY,float cameraZ,float delta,CallbackInfo ci) {
        if (rainbowhud$critKind == 0) return;
        rainbowhud$critWorldHue=CritParticleColors.worldHue(lastX+(x-lastX)*delta,lastY+(y-lastY)*delta,lastZ+(z-lastZ)*delta);
    }

    @WrapOperation(method="renderVertex",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/particle/BillboardParticleSubmittable;render(Lnet/minecraft/client/particle/BillboardParticle$RenderType;FFFFFFFFFFFFII)V"))
    private void rainbowhud$submitCritGradient(BillboardParticleSubmittable submission,BillboardParticle.RenderType type,
            float x,float y,float z,float qx,float qy,float qz,float qw,float size,
            float minU,float maxU,float minV,float maxV,int vanilla,int light,Operation<Void> original) {
        var gradient=rainbowhud$critKind==0?null:CritParticleColors.gradient(rainbowhud$critKind,rainbowhud$critWorldHue,Lighting.phase());
        CritParticleColors.withGradient(gradient,()->original.call(submission,type,x,y,z,qx,qy,qz,qw,size,minU,maxU,minV,maxV,vanilla,light));
    }
}
