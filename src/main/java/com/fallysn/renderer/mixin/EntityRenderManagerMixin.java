package com.fallysn.renderer.mixin;

import com.fallysn.renderer.config.RenderConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.entity.state.ItemFrameEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.state.ProjectileEntityRenderState;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRenderEntity(EntityRenderState state, CallbackInfo ci) {
        RenderConfig cfg = RenderConfig.INSTANCE;
        MinecraftClient client = MinecraftClient.getInstance();

        if (!cfg.renderEntities) {
            ci.cancel();
            return;
        }

        if (cfg.entityMaxDistance < 64 && state.squaredDistanceToCamera > (double) (cfg.entityMaxDistance * cfg.entityMaxDistance)) {
            ci.cancel();
            return;
        }

        if (cfg.aggressiveFrustumCulling && state.squaredDistanceToCamera > 36.0 && client.gameRenderer != null) {
            Camera cam = client.gameRenderer.getCamera();
            Vec3d camPos = cam.getPos();
            Vector3f look = cam.getHorizontalPlane();
            double dx = state.x - camPos.x;
            double dy = state.y - camPos.y;
            double dz = state.z - camPos.z;
            double dot = dx * look.x + dy * look.y + dz * look.z;
            if (dot < -1.5) {
                ci.cancel();
                return;
            }
        }

        if (!cfg.renderPlayers && state instanceof PlayerEntityRenderState playerState) {
            if (client.player != null && !playerState.name.equals(client.player.getName().getString())) {
                ci.cancel();
                return;
            }
        }

        if (!cfg.renderDroppedItems && state instanceof ItemEntityRenderState) {
            ci.cancel();
            return;
        }

        if (!cfg.renderProjectiles && state instanceof ProjectileEntityRenderState) {
            ci.cancel();
            return;
        }

        if (!cfg.renderItemFrames && state instanceof ItemFrameEntityRenderState) {
            ci.cancel();
            return;
        }

        if (!cfg.entityShading) {
            state.light = 15728880;
        }

        if (!cfg.renderEntityShadows) {
            state.shadowRadius = 0.0F;
        }

        if (!cfg.renderNameTags) {
            state.displayName = null;
        }
    }
}
