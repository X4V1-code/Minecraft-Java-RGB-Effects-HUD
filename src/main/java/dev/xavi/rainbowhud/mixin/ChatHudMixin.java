package dev.xavi.rainbowhud.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.xavi.rainbowhud.HudColors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.DrawnTextConsumer;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
 @WrapMethod(method="render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V")
 private void rainbowhud$chat(DrawContext ctx,TextRenderer renderer,int a,int b,int c,boolean d,boolean e,Operation<Void> original) {
  HudColors.enterChat();try{original.call(ctx,renderer,a,b,c,d,e);}finally{HudColors.leaveChat();}
 }
 @WrapMethod(method="render(Lnet/minecraft/client/font/DrawnTextConsumer;IIZ)V")
 private void rainbowhud$forwardedChat(DrawnTextConsumer consumer,int a,int b,boolean c,Operation<Void> original) {
  HudColors.enterChat();try{original.call(consumer,a,b,c);}finally{HudColors.leaveChat();}
 }
}
