package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.Lighting;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Keyboard.class)
public abstract class KeyboardMixin {
    @Inject(method="onKey",at=@At("HEAD"))
    private void rainbowhud$keyFlash(long window,int action,KeyInput unused,CallbackInfo ci){
        MinecraftClient client=MinecraftClient.getInstance();
        if(action==GLFW.GLFW_PRESS && window==client.getWindow().getHandle() && client.world!=null &&
                (client.currentScreen==null || client.currentScreen instanceof ChatScreen))Lighting.keyPressed();
    }
}
