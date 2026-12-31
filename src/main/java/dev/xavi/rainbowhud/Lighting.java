package dev.xavi.rainbowhud;

import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

/** Client-only colour calculations. No key codes or key history are retained. */
public final class Lighting {
    private static final long START=System.nanoTime();
    private static long lastPress=Long.MIN_VALUE;
    private static int flashRgb=0xffffff;
    public static boolean image(){return HudConfig.settings.lightingMode==HudConfig.LightingMode.CUSTOM_IMAGE;}
    public static boolean wave(){return HudConfig.settings.lightingMode==HudConfig.LightingMode.WAVE;}
    public static float phase(){
        return (float)(((System.nanoTime()-START)/1e9/Math.max(1,HudConfig.settings.cycleSeconds))%1.0);
    }
    public static void keyPressed(){
        if(!HudConfig.settings.enabled||HudConfig.settings.lightingMode!=HudConfig.LightingMode.REACTIVE)return;
        flashRgb=HudConfig.settings.reactiveRandomColor?Color.HSBtoRGB(ThreadLocalRandom.current().nextFloat(),1f,1f)&0xffffff:HudConfig.settings.reactiveFlashColor;
        lastPress=System.nanoTime();
    }
    public static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t)); int r=(int)Math.round(((a>>16)&255)*(1-t)+((b>>16)&255)*t);
        int g=(int)Math.round(((a>>8)&255)*(1-t)+((b>>8)&255)*t);
        int bl=(int)Math.round((a&255)*(1-t)+(b&255)*t);return (r<<16)|(g<<8)|bl;
    }
    public static int reactive(int idle,int flash,double elapsedMs,double durationMs){
        double p=Math.max(0,Math.min(1,elapsedMs/Math.max(1,durationMs)));
        return mix(flash,idle,p*p*(3-2*p));
    }
    public static int scale(int rgb,float value){
        int r=Math.round(((rgb>>16)&255)*value),g=Math.round(((rgb>>8)&255)*value),b=Math.round((rgb&255)*value);
        return (r<<16)|(g<<8)|b;
    }
    public static float waveHue(float phase,float x,float y,float width,HudConfig.WaveDirection direction){
        float coord=switch(direction){case LEFT_TO_RIGHT->x;case RIGHT_TO_LEFT->-x;case TOP_TO_BOTTOM->y;case BOTTOM_TO_TOP->-y;};
        float h=coord/Math.max(1,width)-phase;
        return h-(float)Math.floor(h);
    }
    public static boolean breathing(){
        return HudConfig.settings.lightingMode==HudConfig.LightingMode.BREATHING_SOLID||HudConfig.settings.lightingMode==HudConfig.LightingMode.BREATHING_CYCLE;
    }
    public static float breathingBrightness(double phase,float floor){
        floor=Math.max(0f,Math.min(1f,floor));
        return (float)(floor+(1-floor)*(.5-.5*Math.cos(2*Math.PI*phase)));
    }
    public static float currentBreathingBrightness(){
        var s=HudConfig.settings;
        double p=((System.nanoTime()-START)/1e9/Math.max(1,s.breathingSeconds))%1;
        return breathingBrightness(p,s.breathingMinBrightness/100f);
    }
    public static int breathingTint(int rgb,double phase,float floor){return scale(rgb,breathingBrightness(phase,floor));}
    public static int tint(float hue,float saturation){
        var s=HudConfig.settings;
        return switch(s.lightingMode){
            case RAINBOW,WAVE->Color.HSBtoRGB(hue,saturation,1f)&0xffffff;
            case SOLID->mix(0xffffff,s.solidColor,saturation);
            case CUSTOM_IMAGE->0xffffff;
            case BREATHING_SOLID->scale(mix(0xffffff,s.breathingColor,saturation),currentBreathingBrightness());
            case BREATHING_CYCLE->scale(Color.HSBtoRGB(hue,saturation,1f)&0xffffff,currentBreathingBrightness());
            case REACTIVE->{
                // Only a timestamp and the generated flash colour remain; no key identity or input text.
                double elapsed=lastPress==Long.MIN_VALUE?Double.POSITIVE_INFINITY:(System.nanoTime()-lastPress)/1e6;
                yield mix(0xffffff,reactive(s.reactiveIdleColor,flashRgb,elapsed,s.reactiveDurationMs),saturation);
            }
        };
    }
    public static int itemTint(float elapsedHue,float saturation,int x,int y,float activation){
        if(breathing()){
            // All eligible icons breathe in sync; switching items still ramps in over the prior delay.
            return mix(0xffffff,tint(phase(),HudConfig.settings.itemRainbowStrength/100f),activation);
        }
        if(wave()){
            elapsedHue=waveHue(phase(),x,y,HudConfig.settings.waveLength,HudConfig.settings.waveDirection);
        }
        return tint(elapsedHue,saturation);
    }
}
