package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderManager.class)
public class BlockEntityRenderManagerMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRenderBlockEntity(BlockEntityRenderState state, CallbackInfo ci) {
        RenderConfig cfg = RenderConfig.INSTANCE;
        MinecraftClient client = MinecraftClient.getInstance();

        if (!cfg.renderBlockEntities) {
            ci.cancel();
            return;
        }

        if (client.gameRenderer != null && state.pos != null) {
            Camera cam = client.gameRenderer.getCamera();
            Vec3d camPos = cam.getPos();
            double dx = (state.pos.getX() + 0.5) - camPos.x;
            double dy = (state.pos.getY() + 0.5) - camPos.y;
            double dz = (state.pos.getZ() + 0.5) - camPos.z;
            double distSq = dx * dx + dy * dy + dz * dz;

            if (cfg.blockEntityMaxDistance < 64 && distSq > (double) (cfg.blockEntityMaxDistance * cfg.blockEntityMaxDistance)) {
                ci.cancel();
                return;
            }

            if (cfg.aggressiveFrustumCulling && distSq > 36.0) {
                Vector3f look = cam.getHorizontalPlane();
                if ((dx * look.x + dy * look.y + dz * look.z) < -1.5) {
                    ci.cancel();
                    return;
                }
            }
        }

        if (!cfg.renderChests && (state instanceof ChestBlockEntityRenderState || state instanceof ShulkerBoxBlockEntityRenderState)) {
            ci.cancel();
        } else if (!cfg.renderSigns && state instanceof SignBlockEntityRenderState) {
            ci.cancel();
        } else if (!cfg.renderBanners && state instanceof BannerBlockEntityRenderState) {
            ci.cancel();
        } else if (!cfg.renderBeacons && state instanceof BeaconBlockEntityRenderState) {
            ci.cancel();
        }
    }
}
