
package com.hitori.entityfinder.client.mixin;

import com.hitori.entityfinder.client.EntityGlowManager;
import com.hitori.entityfinder.client.EntityTracker;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldRenderer.class)
public abstract class EntityOutlineAlphaMixin {

    @Inject(
            method = "getAndUpdateRenderState",
            at = @At("RETURN")
    )
    private void entityfinder$applyOutlineAlpha(
            Entity entity,
            float tickProgress,
            CallbackInfoReturnable<EntityRenderState> cir
    ) {
        if (!EntityGlowManager.isEnabled()) {
            return;
        }

        EntityRenderState state = cir.getReturnValue();

        if (state == null || !state.hasOutline()) {
            return;
        }

        int argb;

        if (entity instanceof PlayerEntity player) {
            String username = player.getGameProfile().name();

            if (!EntityTracker.isTrackedPlayer(username)) {
                return;
            }

            argb = EntityTracker.getPlayerColor(username);

        } else {
            if (!EntityTracker.isTracked(entity.getType())) {
                return;
            }

            argb = EntityTracker.getColor(entity.getType());
        }

        // Menggunakan ARGB, termasuk nilai Alpha.
        state.outlineColor = argb;
    }
}
