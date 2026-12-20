package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBuilder.class)
public class ChunkBuilderMixin {
    @Inject(method = "scheduleRunTasks", at = @At("HEAD"), cancellable = true)
    private void onScheduleTasks(CallbackInfo ci) {
        if (RenderConfig.INSTANCE.freezeChunkRebuilds) {
            ci.cancel();
        }
    }
}
