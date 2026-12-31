package dev.xavi.rainbowhud;
import net.fabricmc.api.ClientModInitializer;
public final class RainbowHud implements ClientModInitializer {
    @Override public void onInitializeClient() { HudConfig.load(); }
}
