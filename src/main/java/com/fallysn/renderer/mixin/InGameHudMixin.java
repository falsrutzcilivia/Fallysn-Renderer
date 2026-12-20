package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderStatusEffects(CallbackInfo ci) {
        if (!RenderConfig.INSTANCE.renderStatusEffectsHud) {
            ci.cancel();
        }
    }

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onRenderScoreboard(CallbackInfo ci) {
        if (!RenderConfig.INSTANCE.renderScoreboard) {
            ci.cancel();
        }
    }
}
