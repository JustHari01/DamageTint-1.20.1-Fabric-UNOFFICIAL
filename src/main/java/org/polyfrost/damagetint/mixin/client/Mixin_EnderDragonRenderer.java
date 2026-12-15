/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.polyfrost.damagetint.client.utils.DamageVariantTracker;
import org.polyfrost.damagetint.client.utils.OverlayCoords;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnderDragonRenderer.class)
public class Mixin_EnderDragonRenderer {
    @ModifyExpressionValue(
            method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/OverlayTexture;pack(FZ)I"))
    private int damageTint$getOverlayCoords(int original, EnderDragon entity, float entityYaw, float partialTicks,
                                             PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        int coords = OverlayCoords.of(entity.hurtTime > 0, entity.hurtTime, 0,
                DamageVariantTracker.get(entity), original & 0xFFFF);
        return coords == OverlayCoords.NO_OVERRIDE ? original : coords;
    }
}
