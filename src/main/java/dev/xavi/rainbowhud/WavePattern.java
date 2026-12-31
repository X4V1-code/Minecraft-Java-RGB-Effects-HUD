package dev.xavi.rainbowhud;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.render.VertexConsumer;
import org.lwjgl.system.MemoryStack;

/** Original texture alpha and geometry are retained; only the chosen draw's fragment colours change. */
public final class WavePattern {
    private static final Map<RenderPipeline,RenderPipeline> PIPELINES = new IdentityHashMap<>();
    private static final Map<RenderPipeline,RenderPipeline> ITEM_PIPELINES = new IdentityHashMap<>();
    private static GpuBuffer params;
    private static final ThreadLocal<Boolean> TEXT = ThreadLocal.withInitial(()->false);
    public static boolean textActive(){return TEXT.get();}
    public static void setText(boolean value){TEXT.set(value);}
    public static RenderPipeline pipeline(RenderPipeline original) {
        if(original instanceof WavePipeline)return original;
        String shader;
        if(original==RenderPipelines.GUI_TEXTURED) shader="texture";
        else if(original==RenderPipelines.GUI) shader="color";
        else if(original==RenderPipelines.GUI_TEXT) shader="text";
        else if(original==RenderPipelines.GUI_TEXT_INTENSITY) shader="text_intensity";
        else return original;
        return PIPELINES.computeIfAbsent(original,p->new WavePipeline(p,shader));
    }
    // Item states carry their own 0–100% gradient strength and unchanged-item ramp, not a global override.
    public static int encodeItemStrength(int original,float strength){
        int amount=Math.round(Math.max(0f,Math.min(1f,strength))*255f);
        int brightness=Math.round(.2126f*((original>>>16)&255)+.7152f*((original>>>8)&255)+.0722f*(original&255));
        return (original&0xff000000)|(amount<<16)|(brightness<<8)|brightness;
    }
    public static RenderPipeline itemPipeline(RenderPipeline original){
        if(original instanceof WavePipeline)return original;
        String shader;
        if(original==RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA)shader="item";
        else if(original==RenderPipelines.GUI_TEXTURED)shader="raw_item";
        else return original;
        return ITEM_PIPELINES.computeIfAbsent(original,p->new WavePipeline(p,shader));
    }
    private static final class WavePipeline extends RenderPipeline {
        WavePipeline(RenderPipeline base,String shader) {
            super(Identifier.of("rainbow_hud","pipeline/"+shader),base.getVertexShader(),
                Identifier.of("rainbow_hud","core/"+shader),base.getShaderDefines(),base.getSamplers(),uniforms(base),
                base.getBlendFunction(),base.getDepthTestFunction(),base.getPolygonMode(),base.isCull(),
                base.isWriteColor(),base.isWriteAlpha(),base.isWriteDepth(),base.getColorLogic(),
                base.getVertexFormat(),base.getVertexFormatMode(),base.getDepthBiasScaleFactor(),base.getDepthBiasConstant(),base.getSortKey()+10000);
        }
    }
    private static java.util.List<RenderPipeline.UniformDescription> uniforms(RenderPipeline base){
        var list=new ArrayList<>(base.getUniforms());
        list.add(new RenderPipeline.UniformDescription("WaveParams",UniformType.UNIFORM_BUFFER));return list;
    }
    public static void prepareFrame(){
        if(!HudConfig.settings.enabled||!Lighting.wave())return;
        if(params==null||params.isClosed())params=RenderSystem.getDevice().createBuffer(()->"Rainbow HUD wave parameters",GpuBuffer.USAGE_UNIFORM|GpuBuffer.USAGE_COPY_DST,32);
        try(var stack=MemoryStack.stackPush()){
            ByteBuffer data=stack.malloc(32);
            data.putFloat(Lighting.phase()).putFloat(HudConfig.settings.strength/100f)
                .putFloat((float)(HudConfig.settings.waveLength*MinecraftClient.getInstance().getWindow().getScaleFactor()))
                .putFloat(HudConfig.settings.waveDirection.ordinal())
                .putFloat(MinecraftClient.getInstance().getWindow().getFramebufferHeight()).putFloat(0).putFloat(0).putFloat(0).flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(params.slice(),data);
        }
    }
    public static void bind(RenderPass pass,RenderPipeline pipeline){
        if(pipeline instanceof WavePipeline&&params!=null)pass.setUniform("WaveParams",params);
    }
    public static void close(){if(params!=null){params.close();params=null;}}
    public static SimpleGuiElementRenderState wrap(SimpleGuiElementRenderState state){
        RenderPipeline pipeline=pipeline(state.pipeline());
        return pipeline==state.pipeline()?state:new Wrapped(state,pipeline);
    }
    private record Wrapped(SimpleGuiElementRenderState original,RenderPipeline pipeline) implements SimpleGuiElementRenderState {
        public void setupVertices(VertexConsumer consumer){original.setupVertices(consumer);}
        public TextureSetup textureSetup(){return original.textureSetup();}
        public ScreenRect scissorArea(){return original.scissorArea();}
        public ScreenRect bounds(){return original.bounds();}
    }
}
