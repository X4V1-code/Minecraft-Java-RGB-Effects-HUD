package dev.xavi.rainbowhud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.xavi.rainbowhud.CritParticleColors;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BillboardParticleSubmittable.class)
public abstract class BillboardParticleSubmittableMixin {
    @WrapOperation(method="drawFace",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/particle/BillboardParticleSubmittable;renderVertex(Lnet/minecraft/client/render/VertexConsumer;Lorg/joml/Quaternionf;FFFFFFFFII)V"))
    private void rainbowhud$gradientVertex(BillboardParticleSubmittable submission,VertexConsumer consumer,
            Quaternionf rotation,float x,float y,float z,float cornerX,float cornerY,float size,
            float u,float v,int vanilla,int light,Operation<Void> original) {
        int color=CritParticleColors.vertexColor(vanilla,CritParticleColors.current(),cornerX,cornerY);
        original.call(submission,consumer,rotation,x,y,z,cornerX,cornerY,size,u,v,color,light);
    }
}
