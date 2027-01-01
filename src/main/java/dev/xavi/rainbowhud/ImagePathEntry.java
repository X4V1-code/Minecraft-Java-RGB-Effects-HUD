package dev.xavi.rainbowhud;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import me.shedaniel.clothconfig2.gui.entries.StringListEntry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.slf4j.LoggerFactory;

/** File picker with an ordinary path field, visible validation errors, and asynchronous portal support. */
public final class ImagePathEntry extends StringListEntry {
 private final ButtonWidget browse;
 private boolean busy=false;
 private String checkedValue=null,error=null,status="Select a file or paste its path. Save & Quit to apply.";
 public ImagePathEntry(Text name,String value,Text reset,Consumer<String> save){
  super(name,ImageFiles.display(value),reset,()->"",save);
  textFieldWidget.setMaxLength(4096);
  browse=ButtonWidget.builder(Text.literal("Choose image…"),button->choose()).size(124,20).build();
  widgets.add(browse);
  setErrorSupplier(this::validate);
 }
 private Optional<Text> validate(){
  if(busy)return Optional.of(Text.literal("Finish selecting an image first."));
  String current=getValue();
  if(!current.equals(checkedValue)){
   checkedValue=current;error=null;
   if(!current.isBlank())try{var decoded=ImageFiles.read(ImageFiles.resolve(current));decoded.flush();}catch(Exception ex){error=ex.getMessage()==null?"Cannot read this image.":ex.getMessage();}
  }
  return error==null?Optional.empty():Optional.of(Text.literal(error));
 }
 private void choose(){
  if(busy)return;
  busy=true;status="Waiting for file chooser…";
  String previous=getValue();var client=MinecraftClient.getInstance();
  CompletableFuture.supplyAsync(()->{
   try{
    String selected=ImageChooser.choose(previous);
    if(selected!=null){var decoded=ImageFiles.read(Path.of(selected));decoded.flush();}
    return new String[]{selected,null};
   }catch(Exception|LinkageError ex){LoggerFactory.getLogger("RGB Effects HUD").warn("Image selection failed: {}",ex.toString());return new String[]{null,ex.getMessage()==null?"Cannot choose image. Paste a file path instead.":ex.getMessage()};}
  }).thenAccept(result->client.execute(()->{
   busy=false;
   if(result[1]!=null){status=result[1];return;}
   if(result[0]!=null){checkedValue=result[0];error=null;setValue(result[0]);status="Image selected. Save & Quit to apply.";}
   else status="Selection cancelled. Existing image kept.";
  }));
 }
 @Override public int getItemHeight(){return 55;}
 @Override public void render(DrawContext context,int index,int y,int x,int width,int height,int mouseX,int mouseY,boolean hovered,float delta){
  super.render(context,index,y,x,width,20,mouseX,mouseY,hovered,delta);
  browse.setX(x+Math.max(0,width-124));browse.setY(y+21);browse.active=isEditable()&&!busy;browse.render(context,mouseX,mouseY,delta);
  var renderer=MinecraftClient.getInstance().textRenderer;
  String display=error==null?status:error;
  context.drawText(renderer,renderer.trimToWidth(display,Math.max(0,width-4)),x+2,y+44,error==null?0xffd0d0d0:0xffff7777,false);
 }
}
