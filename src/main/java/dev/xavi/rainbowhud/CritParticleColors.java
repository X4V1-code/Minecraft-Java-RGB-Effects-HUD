package dev.xavi.rainbowhud;

import java.awt.Color;

/** Coherent spatial rainbow; actual billboard vertices are tinted independently. */
public final class CritParticleColors {
    private CritParticleColors() {}
    public record Gradient(float centerHue, float strength) {}
    private static final ThreadLocal<Gradient> CURRENT = new ThreadLocal<>();
    public static Gradient current() { return CURRENT.get(); }

    /** Scoped metadata hand-off; never mutates the particle or leaks to unrelated quads. */
    public static void withGradient(Gradient gradient, Runnable render) {
        Gradient previous = CURRENT.get();
        if (gradient == null && previous == null) { render.run(); return; }
        if (gradient == null) CURRENT.remove(); else CURRENT.set(gradient);
        try { render.run(); }
        finally { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
    }

    public static float worldHue(double x, double y, double z) {
        double wave = x*.42 + y*.20 + z*.34;
        return (float)(wave-Math.floor(wave));
    }

    public static Gradient gradient(int kind, float worldHue, float phase) {
        var s = HudConfig.settings;
        if (!s.enabled || !s.rainbowCritParticles || kind == 0
                || (kind == 2 && !s.rainbowEnchantedHitParticles)
                || s.critParticleStrength == 0) return null;
        return new Gradient(worldHue + phase, s.critParticleStrength / 100f);
    }

    public static int vertexColor(int vanilla, Gradient gradient, float cornerX, float cornerY) {
        if (gradient == null) return vanilla;
        int rgb = vanilla & 0xffffff;
        float brightness = Math.max((rgb >> 16) & 255, Math.max((rgb >> 8) & 255, rgb & 255)) / 255f;
        // The GPU interpolates these different corners over the original particle texture.
        float hue = gradient.centerHue() + cornerX*.125f + cornerY*.045f;
        int rainbow = Color.HSBtoRGB(hue,1f,brightness) & 0xffffff;
        return (vanilla & 0xff000000) | Lighting.mix(rgb,rainbow,gradient.strength());
    }
}
