package dev.xavi.rainbowhud;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.*;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.textures.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;
import org.slf4j.LoggerFactory;

/** Local images sampled continuously in screen space, masked to each existing draw's alpha. */
public final class ImagePattern {
 private static final EnumMap<HudConfig.ImageZone,Cache> CACHE=new EnumMap<>(HudConfig.ImageZone.class);
 private static final Map<Key,RenderPipeline> PIPES=new HashMap<>();
 private record Key(RenderPipeline base,HudConfig.ImageZone zone,String shader){}
 private static final class Cache implements AutoCloseable {
  final String file;BufferedImage image;GpuTexture texture;GpuTextureView view;GpuBuffer uniform;
  float lastStrength=-1,lastW=-1,lastH=-1,lastTileW=-1,lastTileH=-1,lastPlacement=-1;
  Cache(String file){this.file=file;}
  public void close(){if(view!=null)view.close();if(texture!=null)texture.close();if(uniform!=null)uniform.close();if(image!=null)image.flush();}
 }
 public static void invalidate(HudConfig.ImageZone zone){Cache c=CACHE.remove(zone);if(c!=null)c.close();}
 private static Cache get(HudConfig.ImageZone zone){
  if(zone==null||!Lighting.image()||!HudConfig.settings.enabled||RenderSystem.tryGetDevice()==null)return null;
  var setting=HudConfig.settings.image(zone);if(setting.file==null||setting.file.isBlank()||setting.strength==0)return null;
  Cache old=CACHE.get(zone);if(old!=null&&old.file.equals(setting.file))return old.view!=null?old:null;
  if(old!=null)old.close();
  Cache c=new Cache(setting.file);CACHE.put(zone,c);
  try{
   c.image=ImageFiles.read(ImageFiles.resolve(setting.file));
   int w=c.image.getWidth(),h=c.image.getHeight();
   try(NativeImage nativeImage=new NativeImage(w,h,false)){
    for(int y=0;y<h;y++)for(int x=0;x<w;x++)nativeImage.setColorArgb(x,y,c.image.getRGB(x,y));
    var device=RenderSystem.getDevice();
    c.texture=device.createTexture(()->"RGB Effects HUD "+zone.label,GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,TextureFormat.RGBA8,w,h,1,1);
    device.createCommandEncoder().writeToTexture(c.texture,nativeImage);
    c.view=device.createTextureView(c.texture);
    c.uniform=device.createBuffer(()->"HUD image settings "+zone.label,GpuBuffer.USAGE_UNIFORM|GpuBuffer.USAGE_COPY_DST,32);
   }
   // First-use item pipelines may be created after GuiRenderer's frame hook.
   // Always initialise the UBO before the first draw, not on the following frame.
   var client=MinecraftClient.getInstance();
   if(client!=null&&client.getWindow()!=null){var window=client.getWindow();update(c,setting,window.getFramebufferWidth(),window.getFramebufferHeight(),(float)window.getScaleFactor());}
   return c;
  }catch(Exception e){c.close();c.view=null;c.texture=null;c.uniform=null;c.image=null;LoggerFactory.getLogger("RGB Effects HUD").warn("Image unavailable for {}: {}",zone.label,e.getMessage());return null;}
 }
 public static boolean available(HudConfig.ImageZone zone){return get(zone)!=null;}
 public static RenderPipeline pipeline(RenderPipeline original,HudConfig.ImageZone zone){
  if(original instanceof ImagePipeline||zone==null)return original;
  String shader;
  if(original==RenderPipelines.GUI_TEXTURED)shader="image_texture";
  else if(original==RenderPipelines.GUI)shader="image_color";
  else return original;
  if(!available(zone))return original;
  return PIPES.computeIfAbsent(new Key(original,zone,shader),k->new ImagePipeline(k.base,k.zone,k.shader));
 }
 public static RenderPipeline itemPipeline(RenderPipeline original){
  if(original instanceof ImagePipeline||!available(HudConfig.ImageZone.ITEM))return original;
  String shader;
  if(original==RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA)shader="image_item";
  else if(original==RenderPipelines.GUI_TEXTURED)shader="image_raw_item";
  else return original;
  return PIPES.computeIfAbsent(new Key(original,HudConfig.ImageZone.ITEM,shader),k->new ImagePipeline(k.base,k.zone,k.shader));
 }
 private static final class ImagePipeline extends RenderPipeline {
  final HudConfig.ImageZone zone;
  ImagePipeline(RenderPipeline base,HudConfig.ImageZone zone,String shader){
   super(Identifier.of("rainbow_hud","pipeline/"+shader+"/"+zone.name().toLowerCase(Locale.ROOT)),base.getVertexShader(),Identifier.of("rainbow_hud","core/"+shader),
    base.getShaderDefines(),samplers(base),uniforms(base),base.getBlendFunction(),base.getDepthTestFunction(),base.getPolygonMode(),base.isCull(),base.isWriteColor(),base.isWriteAlpha(),base.isWriteDepth(),base.getColorLogic(),base.getVertexFormat(),base.getVertexFormatMode(),base.getDepthBiasScaleFactor(),base.getDepthBiasConstant(),base.getSortKey()+20000+zone.ordinal()*8);
   this.zone=zone;
  }
 }
 private static List<String> samplers(RenderPipeline base){var s=new ArrayList<>(base.getSamplers());s.add("ImageSampler");return s;}
 private static List<RenderPipeline.UniformDescription> uniforms(RenderPipeline base){var u=new ArrayList<>(base.getUniforms());u.add(new RenderPipeline.UniformDescription("ImageParams",UniformType.UNIFORM_BUFFER));return u;}
 public static void prepareFrame(){
  if(CACHE.isEmpty()||!Lighting.image()||!HudConfig.settings.enabled)return;
  var client=MinecraftClient.getInstance();if(client==null||client.getWindow()==null)return;
  var window=client.getWindow();prepareFrame(window.getFramebufferWidth(),window.getFramebufferHeight(),(float)window.getScaleFactor());
 }
 static void prepareFrame(float w,float h,float scale){
  if(!Lighting.image()||!HudConfig.settings.enabled)return;
  for(var e:CACHE.entrySet())if(e.getValue().view!=null)update(e.getValue(),HudConfig.settings.image(e.getKey()),w,h,scale);
 }
 private static void update(Cache c,HudConfig.ImageSettings setting,float w,float h,float scale){
  w=Math.max(1,w);h=Math.max(1,h);scale=Math.max(1,scale);
  float strength=setting.strength/100f,tileW=setting.tileSize*scale,tileH=tileW*c.image.getHeight()/(float)c.image.getWidth(),placement=setting.placement.ordinal();
  if(strength==c.lastStrength&&w==c.lastW&&h==c.lastH&&tileW==c.lastTileW&&tileH==c.lastTileH&&placement==c.lastPlacement)return;
  try(var stack=MemoryStack.stackPush()){
   ByteBuffer b=stack.malloc(32);b.putFloat(strength).putFloat(tileW).putFloat(tileH).putFloat(placement).putFloat(w).putFloat(h).putFloat(0).putFloat(0).flip();
   RenderSystem.getDevice().createCommandEncoder().writeToBuffer(c.uniform.slice(),b);
  }
  c.lastStrength=strength;c.lastW=w;c.lastH=h;c.lastTileW=tileW;c.lastTileH=tileH;c.lastPlacement=placement;
 }
 public static void bind(RenderPass pass,RenderPipeline pipeline){
  if(pipeline instanceof ImagePipeline ip){
   Cache c=CACHE.get(ip.zone);
   if(c!=null&&c.view!=null&&c.uniform!=null){
    pass.bindTexture("ImageSampler",c.view,RenderSystem.getSamplerCache().getRepeated(FilterMode.LINEAR));
    pass.setUniform("ImageParams",c.uniform);
   }
  }
 }
 /** For custom crosshair grids rendered by WalksyLib's separate batch, sample the same image on each drawn cell. */
 public static int sampleCrosshair(float x,float y,int original){
  Cache c=get(HudConfig.ImageZone.CROSSHAIR);if(c==null)return original;
  var s=HudConfig.settings.image(HudConfig.ImageZone.CROSSHAIR);
  var client=MinecraftClient.getInstance();if(client==null||client.getWindow()==null)return original;
  var window=client.getWindow();
  float u,v;
  if(s.placement==HudConfig.ImagePlacement.SCREEN){u=x/Math.max(1,window.getScaledWidth());v=y/Math.max(1,window.getScaledHeight());}
  else{u=x/Math.max(1,s.tileSize);v=y/Math.max(1,s.tileSize*c.image.getHeight()/(float)c.image.getWidth());u-=(float)Math.floor(u);v-=(float)Math.floor(v);}
  int ix=Math.min(c.image.getWidth()-1,Math.max(0,(int)(u*c.image.getWidth()))),iy=Math.min(c.image.getHeight()-1,Math.max(0,(int)(v*c.image.getHeight())));
  int pixel=c.image.getRGB(ix,iy);float amount=(pixel>>>24)/255f*s.strength/100f;
  float brightness=Math.max(.18f,(float)Math.pow(Math.max((original>>>16)&255,Math.max((original>>>8)&255,original&255))/255f,.7));
  return (original&0xff000000)|Lighting.mix(original,Lighting.scale(pixel,brightness),amount);
 }
 public static void close(){for(Cache c:CACHE.values())c.close();CACHE.clear();}
}
