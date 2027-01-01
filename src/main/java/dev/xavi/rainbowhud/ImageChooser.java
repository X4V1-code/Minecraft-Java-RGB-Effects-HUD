package dev.xavi.rainbowhud;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Open a native chooser without blocking Minecraft's render thread. */
final class ImageChooser {
 private static final String[] PATTERNS={"*.webp","*.png","*.jpg","*.jpeg","*.gif","*.bmp","*.WEBP","*.PNG","*.JPG","*.JPEG","*.GIF","*.BMP"};
 private ImageChooser(){}
 static String choose(String previous) throws Exception {
  Path folder=Path.of(System.getProperty("user.home"),"Downloads");
  try{if(previous!=null&&!previous.isBlank()){Path p=ImageFiles.resolve(previous).toAbsolutePath().getParent();if(p!=null&&Files.isReadable(p)&&!p.equals(ImageFiles.directory().toAbsolutePath()))folder=p;}}catch(Exception ignored){}
  if(!Files.isDirectory(folder))folder=Path.of(System.getProperty("user.home"));
  boolean linux=System.getProperty("os.name","").toLowerCase(Locale.ROOT).contains("linux");
  if(linux){
   try{return portal(folder);}catch(Exception ex){
    // Flatpak cannot invoke the host's zenity/kdialog. A manual path in Downloads remains available.
    if(Files.exists(Path.of("/.flatpak-info")))throw new IOException("Desktop chooser unavailable. Put the image in Downloads and paste its full path.",ex);
   }
  }
  try(var stack=MemoryStack.stackPush()){
   var patterns=stack.mallocPointer(PATTERNS.length);for(String pattern:PATTERNS)patterns.put(stack.UTF8(pattern));patterns.flip();
   return TinyFileDialogs.tinyfd_openFileDialog("Choose local HUD image",folder.toString()+java.io.File.separator,patterns,"Image files (WebP, PNG, JPEG, GIF, BMP)",false);
  }
 }
 static String portal(Path folder) throws Exception {
  String script;
  try(var in=ImageChooser.class.getResourceAsStream("/assets/rainbow_hud/choose_image_portal.py")){
   if(in==null)throw new IOException("Portal helper missing");script=new String(in.readAllBytes(),StandardCharsets.UTF_8);
  }
  Process p=new ProcessBuilder("python3","-c",script,folder.toString()).redirectErrorStream(true).start();
  try{
   if(!p.waitFor(265,TimeUnit.SECONDS))throw new IOException("Image chooser timed out");
   String output=new String(p.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
   for(String line:output.split("\\R")){
    if(line.startsWith("OK:"))return new String(Base64.getDecoder().decode(line.substring(3)),StandardCharsets.UTF_8);
    if(line.equals("CANCEL"))return null;
    if(line.startsWith("ERROR:"))throw new IOException(line.substring(6));
   }
   throw new IOException("Desktop chooser could not open");
  }finally{if(p.isAlive())p.destroyForcibly();}
 }
}
