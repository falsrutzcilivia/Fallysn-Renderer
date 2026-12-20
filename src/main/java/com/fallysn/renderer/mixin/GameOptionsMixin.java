package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameOptions.class)
public class GameOptionsMixin {
    @Inject(method = "getAo", at = @At("HEAD"), cancellable = true)
    private void onGetAo(CallbackInfoReturnable<SimpleOption<Boolean>> cir) {
        if (!RenderConfig.INSTANCE.smoothLighting) {
            cir.setReturnValue(SimpleOption.ofBoolean("options.ao", false));
        }
    }

    @Inject(method = "getBiomeBlendRadius", at = @At("HEAD"), cancellable = true)
    private void onGetBiomeBlend(CallbackInfoReturnable<SimpleOption<Integer>> cir) {
        if (!RenderConfig.INSTANCE.biomeBlend) {
            cir.setReturnValue(new SimpleOption<>(
                    "options.biomeBlendRadius",
                    SimpleOption.emptyTooltip(),
                    (text, val) -> text,
                    new SimpleOption.ValidatingIntSliderCallbacks(0, 7),
                    0,
                    val -> {}
            ));
        }
    }
}
