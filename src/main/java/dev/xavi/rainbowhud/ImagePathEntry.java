package dev.xavi.rainbowhud;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import me.shedaniel.clothconfig2.gui.entries.StringListEntry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Cloth Config row with a native file picker and a manual path fallback. */
public final class ImagePathEntry extends StringListEntry {
 private final ButtonWidget browse;
 public ImagePathEntry(Text name,String value,Text reset,Consumer<String> save){
  super(name,ImageFiles.display(value),reset,()->"",save);
  textFieldWidget.setMaxLength(4096);
  browse=ButtonWidget.builder(Text.literal("Choose image…"),button->choose()).size(124,20).build();
  widgets.add(browse);
 }
 private void choose(){
  try(var stack=MemoryStack.stackPush()){
   var patterns=stack.mallocPointer(5);
   patterns.put(stack.UTF8("*.png")).put(stack.UTF8("*.jpg")).put(stack.UTF8("*.jpeg")).put(stack.UTF8("*.gif")).put(stack.UTF8("*.bmp")).flip();
   String selected=TinyFileDialogs.tinyfd_openFileDialog("Choose local HUD image",System.getProperty("user.home")+"/",patterns,"Image files",false);
   if(selected!=null){
    // Validate immediately; the selected file is imported on Save & Quit.
    var image=ImageFiles.read(Path.of(selected));image.flush();setValue(selected);
   }
  }catch(Throwable ex){
   try{TinyFileDialogs.tinyfd_messageBox("RGB Effects HUD",ex.getMessage()==null?"Could not open image. Paste an absolute image path instead.":ex.getMessage(),"ok","error",true);}catch(Throwable ignored){}
  }
 }
 @Override public int getItemHeight(){return 42;}
 @Override public void render(DrawContext context,int index,int y,int x,int width,int height,int mouseX,int mouseY,boolean hovered,float delta){
  super.render(context,index,y,x,width,20,mouseX,mouseY,hovered,delta);
  browse.setX(x+Math.max(0,width-124));browse.setY(y+21);browse.active=isEditable();browse.render(context,mouseX,mouseY,delta);
 }
}
