package dev.xavi.rainbowhud.mixin;

import dev.xavi.rainbowhud.CritParticleColors;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep gradient metadata alongside the real per-render-type buffered quad index. */
@Mixin(targets="net.minecraft.client.particle.BillboardParticleSubmittable$Vertices")
public abstract class BillboardParticleVerticesMixin {
    @Shadow private int nextVertexIndex;
    @Unique private Int2ObjectOpenHashMap<CritParticleColors.Gradient> rainbowhud$gradients;

    @Inject(method="vertex",at=@At("HEAD"))
    private void rainbowhud$rememberGradient(float x,float y,float z,float qx,float qy,float qz,float qw,float size,
            float minU,float maxU,float minV,float maxV,int color,int light,CallbackInfo ci) {
        var gradient=CritParticleColors.current();
        if(gradient==null)return;
        if(rainbowhud$gradients==null)rainbowhud$gradients=new Int2ObjectOpenHashMap<>();
        rainbowhud$gradients.put(nextVertexIndex,gradient);
    }

    @ModifyVariable(method="render",at=@At("HEAD"),argsOnly=true)
    private BillboardParticleSubmittable.Consumer rainbowhud$replayGradient(BillboardParticleSubmittable.Consumer consumer) {
        if(rainbowhud$gradients==null||rainbowhud$gradients.isEmpty())return consumer;
        int[] index={0};
        return (x,y,z,qx,qy,qz,qw,size,minU,maxU,minV,maxV,color,light)->{
            var gradient=rainbowhud$gradients.get(index[0]++);
            CritParticleColors.withGradient(gradient,()->consumer.consume(x,y,z,qx,qy,qz,qw,size,minU,maxU,minV,maxV,color,light));
        };
    }

    @Inject(method="reset",at=@At("HEAD"))
    private void rainbowhud$clearGradients(CallbackInfo ci) {
        if(rainbowhud$gradients!=null)rainbowhud$gradients.clear();
    }
}
