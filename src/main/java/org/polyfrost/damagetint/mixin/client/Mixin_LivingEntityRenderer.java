/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.polyfrost.damagetint.client.utils.DamageVariantTracker;
import org.polyfrost.damagetint.client.utils.OverlayCoords;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class Mixin_LivingEntityRenderer {
    @ModifyReturnValue(method = "getOverlayCoords", at = @At("RETURN"))
    private static int damageTint$getOverlayCoords(int original, LivingEntity entity) {
        boolean hasRedOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
        int coords = OverlayCoords.of(hasRedOverlay, entity.hurtTime, entity.deathTime,
                DamageVariantTracker.get(entity), original & 0xFFFF);
        return coords == OverlayCoords.NO_OVERRIDE ? original : coords;
    }
}
