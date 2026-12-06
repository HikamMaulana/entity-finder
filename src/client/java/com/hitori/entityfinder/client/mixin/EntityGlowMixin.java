
package com.hitori.entityfinder.client.mixin;

import com.hitori.entityfinder.client.EntityGlowManager;
import com.hitori.entityfinder.client.EntityTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityGlowMixin {

    @Inject(
            method = "isGlowing",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entityFinder$checkGlow(
            CallbackInfoReturnable<Boolean> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (entity instanceof PlayerEntity player) {
            if (EntityGlowManager.isEnabled()
                    && EntityTracker.isTrackedPlayer(
                    player.getGameProfile().name()
            )) {
                cir.setReturnValue(
                        EntityGlowManager.shouldGlow(entity)
                );
            }
        } else if (EntityGlowManager.isEnabled()
                && EntityTracker.isTracked(entity.getType())) {
            cir.setReturnValue(
                    EntityGlowManager.shouldGlow(entity)
            );
        }
    }

    @Inject(
            method = "getTeamColorValue",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entityFinder$customOutlineColor(
            CallbackInfoReturnable<Integer> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (!EntityGlowManager.shouldGlow(entity)) {
            return;
        }

        int color;

        if (entity instanceof PlayerEntity player) {
            color = EntityTracker.getPlayerColor(
                    player.getGameProfile().name()
            );
        } else {
            color = EntityTracker.getColor(entity.getType());
        }

        // Preserve ARGB, including alpha.
        cir.setReturnValue(color);
    }
}
