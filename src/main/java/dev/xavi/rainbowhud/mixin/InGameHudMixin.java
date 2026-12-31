package dev.xavi.rainbowhud.mixin;
import dev.xavi.rainbowhud.HudColors;
import dev.xavi.rainbowhud.HudElement;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.SpectatorHud;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gl.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
 @Inject(method={"render", "renderDebugHud", "renderDeferredSubtitles", "renderAutosaveIndicator"}, at=@At("HEAD"))
 private void rainbowhud$begin(CallbackInfo ci) { HudColors.enter(); }
 @Inject(method={"render", "renderDebugHud", "renderDeferredSubtitles", "renderAutosaveIndicator"}, at=@At("RETURN"))
 private void rainbowhud$finish(CallbackInfo ci) { HudColors.leave(); }
 @WrapMethod(method="renderCrosshair")
 private void rainbowhud$crosshairScope(DrawContext ctx,RenderTickCounter counter,Operation<Void> original){HudColors.enterBaseCrosshair();try{original.call(ctx,counter);}finally{HudColors.leaveBaseCrosshair();}}
 @WrapMethod(method="renderHotbar")
 private void rainbowhud$hotbar(DrawContext ctx,RenderTickCounter counter,Operation<Void> original){HudColors.enterHotbar();try{original.call(ctx,counter);}finally{HudColors.leaveHotbar();}}
 @WrapMethod(method="renderBossBarHud") private void rainbowhud$scopeBOSS_BAR(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.BOSS_BAR,()->original.call(ctx,timer));}
 @WrapMethod(method="renderStatusEffectOverlay") private void rainbowhud$scopeSTATUS_EFFECTS(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.STATUS_EFFECTS,()->original.call(ctx,timer));}
 @WrapMethod(method="renderOverlayMessage") private void rainbowhud$scopeACTION_BAR(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.ACTION_BAR,()->original.call(ctx,timer));}
 @WrapMethod(method="renderTitleAndSubtitle") private void rainbowhud$scopeTITLES(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.TITLES,()->original.call(ctx,timer));}
 @WrapMethod(method="renderDemoTimer") private void rainbowhud$scopeDEMO_TIMER(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.DEMO_TIMER,()->original.call(ctx,timer));}
 @WrapMethod(method="renderAutosaveIndicator") private void rainbowhud$scopeAUTOSAVE(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.AUTOSAVE,()->original.call(ctx,timer));}
 @WrapMethod(method="renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V") private void rainbowhud$scopeScoreboard(DrawContext ctx,RenderTickCounter timer,Operation<Void> original){HudColors.withElement(HudElement.SCOREBOARD,()->original.call(ctx,timer));}
 @WrapMethod(method="renderHeldItemTooltip") private void rainbowhud$scopeHeld(DrawContext ctx,Operation<Void> original){HudColors.withElement(HudElement.HELD_ITEM_TOOLTIP,()->original.call(ctx));}
 @WrapMethod(method="renderDebugHud") private void rainbowhud$scopeDebug(DrawContext ctx,Operation<Void> original){HudColors.withElement(HudElement.DEBUG_HUD,()->original.call(ctx));}
 @WrapMethod(method="renderSubtitlesHud") private void rainbowhud$scopeSubtitles(DrawContext ctx,boolean deferred,Operation<Void> original){HudColors.withElement(HudElement.SUBTITLES,()->original.call(ctx,deferred));}
 @WrapOperation(method="renderMainHud",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/hud/bar/Bar;drawExperienceLevel(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V")) private void rainbowhud$scopeXpLevel(DrawContext ctx,TextRenderer renderer,int level,Operation<Void> original){HudColors.withElement(HudElement.XP_LEVEL,()->original.call(ctx,renderer,level));}
 @WrapOperation(method="renderMainHud",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/hud/SpectatorHud;renderSpectatorMenu(Lnet/minecraft/client/gui/DrawContext;)V")) private void rainbowhud$scopeSpectatorMenu(SpectatorHud hud,DrawContext ctx,Operation<Void> original){HudColors.withElement(HudElement.SPECTATOR,()->original.call(hud,ctx));}
 @WrapOperation(method="renderMainHud",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/hud/SpectatorHud;render(Lnet/minecraft/client/gui/DrawContext;)V")) private void rainbowhud$scopeSpectator(SpectatorHud hud,DrawContext ctx,Operation<Void> original){HudColors.withElement(HudElement.SPECTATOR,()->original.call(hud,ctx));}
}
