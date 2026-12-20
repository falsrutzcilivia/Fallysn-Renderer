package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.render.item.ItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderState.LayerRenderState.class)
public class ItemRenderStateMixin {
    @Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
    private void onHasGlint(CallbackInfoReturnable<Boolean> cir) {
        if (!RenderConfig.INSTANCE.renderEnchantGlint) {
            cir.setReturnValue(false);
        }
    }
}
