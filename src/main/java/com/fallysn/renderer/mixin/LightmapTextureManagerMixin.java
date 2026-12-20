package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void onUpdateLightmap(float delta, CallbackInfo ci) {
        if (RenderConfig.INSTANCE.fullbright) {
            ci.cancel();
        }
    }

    @Inject(method = "pack", at = @At("HEAD"), cancellable = true)
    private static void onPackLight(int block, int sky, CallbackInfoReturnable<Integer> cir) {
        if (RenderConfig.INSTANCE.fullbright) {
            cir.setReturnValue(15728880);
        }
    }
}
