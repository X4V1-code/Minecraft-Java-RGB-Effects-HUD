package dev.xavi.rainbowhud;

/** Identifies client-only crit particles without changing their physics or original colours. */
public interface CritParticleAccess {
    void rainbowhud$markCrit(boolean enchanted);
}
