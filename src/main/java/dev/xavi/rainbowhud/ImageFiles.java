package dev.xavi.rainbowhud;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/** Local imports only. Copies a bounded, normalized PNG into the profile's config directory. */
public final class ImageFiles {
 public static Path directory(){return FabricLoader.getInstance().getConfigDir().resolve("rgb-effects-hud-images");}
 public static Path resolve(String path){Path p=Path.of(path);return p.isAbsolute()?p:directory().resolve(p);}
 public static String display(String path){if(path==null||path.isBlank())return "";try{return resolve(path).toString();}catch(Exception ex){return path;}}
 public static BufferedImage read(Path path)throws IOException{
  if(!Files.isRegularFile(path)||Files.size(path)>32L*1024*1024)throw new IOException("Choose a WebP, PNG, JPG, JPEG, GIF or BMP image under 32 MB.");
  try(ImageInputStream stream=ImageIO.createImageInputStream(path.toFile())){
   if(stream==null)throw new IOException("Unable to open image");
   // Explicit SPI selection avoids ImageIO context-class-loader discovery issues with nested Fabric JARs.
   ImageReader reader;
   var webp=new WebPImageReaderSpi();
   boolean isWebp=webp.canDecodeInput(stream);stream.seek(0);
   if(isWebp)reader=webp.createReaderInstance();
   else{Iterator<ImageReader> readers=ImageIO.getImageReaders(stream);if(!readers.hasNext())throw new IOException("Unsupported image format");reader=readers.next();}
   try{
    reader.setInput(stream,false,true);int w=reader.getWidth(0),h=reader.getHeight(0);
    if(w<1||h<1||w>4096||h>4096)throw new IOException("Maximum image dimensions are 4096 × 4096.");
    BufferedImage input=reader.read(0);
    double factor=Math.min(1.0,1024.0/Math.max(w,h));
    int nw=Math.max(1,(int)Math.round(w*factor)),nh=Math.max(1,(int)Math.round(h*factor));
    BufferedImage image=new BufferedImage(nw,nh,BufferedImage.TYPE_INT_ARGB);
    if(nw==w&&nh==h){
     image.setRGB(0,0,w,h,input.getRGB(0,0,w,h,null,0,w),0,w);input.flush();
    }else{
     Graphics2D g=image.createGraphics();try{g.setComposite(java.awt.AlphaComposite.Src);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(input,0,0,nw,nh,null);}finally{g.dispose();input.flush();}
    }
    return image;
   }finally{reader.dispose();}
  }
 }
 public static String importImage(HudConfig.ImageZone zone,String selected,String previous){
  if(selected==null||selected.isBlank()){ImagePattern.invalidate(zone);return "";}
  Path tmp=null;
  try{
   Path source=resolve(selected).toAbsolutePath().normalize();
   String filename=zone.name().toLowerCase(java.util.Locale.ROOT)+".png";
   Path dest=directory().resolve(filename).toAbsolutePath().normalize();
   if(source.equals(dest)&&Files.isRegularFile(dest)){ImagePattern.invalidate(zone);return filename;}
   BufferedImage image=read(source);
   Files.createDirectories(dest.getParent());tmp=Files.createTempFile(dest.getParent(),"import-",".png");
   try{if(!ImageIO.write(image,"PNG",tmp.toFile()))throw new IOException("PNG encoder unavailable");}finally{image.flush();}
   try{Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING);}
   ImagePattern.invalidate(zone);
   return filename;
  }catch(Exception e){LoggerFactory.getLogger("RGB Effects HUD").warn("Could not import {} image: {}",zone.label,e.getMessage());return previous;}
  finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
 }
}
