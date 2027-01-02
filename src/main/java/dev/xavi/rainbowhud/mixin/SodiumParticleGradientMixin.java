package dev.xavi.rainbowhud.mixin;

import dev.xavi.rainbowhud.CritParticleColors;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Sodium 0.8's fast quad writer cancels vanilla drawFace before its vertex calls.
 * Colour the four actual packed ABGR vertices in that optional path, preserving its
 * optimized buffer push, UVs, positions, light, alpha, and all unrelated particles.
 */
@Mixin(value=BillboardParticleSubmittable.class, priority=1100)
public abstract class SodiumParticleGradientMixin {
    @Unique private static int rainbowhud$swapRedBlue(int color) {
        return (color & 0xff00ff00) | ((color & 0xff) << 16) | ((color >>> 16) & 0xff);
    }

    @Unique private static int rainbowhud$gradientAbgr(int abgr,float x,float y) {
        var gradient=CritParticleColors.current();
        if(gradient==null)return abgr;
        int argb=rainbowhud$swapRedBlue(abgr);
        return rainbowhud$swapRedBlue(CritParticleColors.vertexColor(argb,gradient,x,y));
    }

    @Dynamic("Sodium 0.8 optional optimized particle quad writer")
    @ModifyArg(method="sodium$emitVertices",remap=false,require=0,index=6,
        at=@At(value="INVOKE",target="Lnet/caffeinemc/mods/sodium/api/vertex/format/common/ParticleVertex;put(JFFFFFII)V",ordinal=0,remap=false))
    private int rainbowhud$sodiumCorner0(int abgr){return rainbowhud$gradientAbgr(abgr,1f,-1f);}

    @Dynamic("Sodium 0.8 optional optimized particle quad writer")
    @ModifyArg(method="sodium$emitVertices",remap=false,require=0,index=6,
        at=@At(value="INVOKE",target="Lnet/caffeinemc/mods/sodium/api/vertex/format/common/ParticleVertex;put(JFFFFFII)V",ordinal=1,remap=false))
    private int rainbowhud$sodiumCorner1(int abgr){return rainbowhud$gradientAbgr(abgr,1f,1f);}

    @Dynamic("Sodium 0.8 optional optimized particle quad writer")
    @ModifyArg(method="sodium$emitVertices",remap=false,require=0,index=6,
        at=@At(value="INVOKE",target="Lnet/caffeinemc/mods/sodium/api/vertex/format/common/ParticleVertex;put(JFFFFFII)V",ordinal=2,remap=false))
    private int rainbowhud$sodiumCorner2(int abgr){return rainbowhud$gradientAbgr(abgr,-1f,1f);}

    @Dynamic("Sodium 0.8 optional optimized particle quad writer")
    @ModifyArg(method="sodium$emitVertices",remap=false,require=0,index=6,
        at=@At(value="INVOKE",target="Lnet/caffeinemc/mods/sodium/api/vertex/format/common/ParticleVertex;put(JFFFFFII)V",ordinal=3,remap=false))
    private int rainbowhud$sodiumCorner3(int abgr){return rainbowhud$gradientAbgr(abgr,-1f,-1f);}
}
