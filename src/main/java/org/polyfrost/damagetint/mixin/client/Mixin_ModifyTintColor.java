/* Based on DamageTint by Polyfrost. Modified by JustHari01 for Minecraft 1.20.1 overlay pixels. */
package org.polyfrost.damagetint.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.polyfrost.damagetint.client.utils.OverlayModifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(OverlayTexture.class)
public class Mixin_ModifyTintColor implements OverlayModifier {
    @Shadow @Final private DynamicTexture texture;

    @Unique private int[] damageTint$original;
    @Unique private int[] damageTint$written;

    @Override
    @Unique
    public void damageTint$restoreOverlayColors() {
        if (damageTint$written == null) return;
        NativeImage image = damageTint$image();
        int width = image.getWidth();
        int rows = image.getHeight() / 2;
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                image.setPixelRGBA(x, y, damageTint$merge(image.getPixelRGBA(x, y), damageTint$written[i], damageTint$original[i]));
            }
        }
        damageTint$original = null;
        damageTint$written = null;
        texture.upload();
    }

    @Override
    @Unique
    public void damageTint$setOverlayColors(int[] argbByColumn, boolean fade) {
        NativeImage image = damageTint$image();
        int width = image.getWidth();
        int rows = image.getHeight() / 2;
        boolean alreadyTinted = damageTint$written != null;
        if (!alreadyTinted) {
            damageTint$original = new int[width * rows];
            damageTint$written = new int[width * rows];
        }

        for (int x = 0; x < width; x++) {
            int argb = argbByColumn[Math.min(x, argbByColumn.length - 1)];
            int r = argb >> 16 & 0xFF;
            int g = argb >> 8 & 0xFF;
            int b = argb & 0xFF;
            int baseAlpha = 255 - (argb >>> 24);
            for (int y = 0; y < rows; y++) {
                float percent = fade ? 1.0f - ((float) y / 7.0f) : 1.0f;
                int alpha = (int) (255 - ((255 - baseAlpha) * percent));
                // NativeImage uses ABGR channel ordering in Minecraft 1.20.1.
                int packed = alpha << 24 | b << 16 | g << 8 | r;
                int i = y * width + x;
                int current = image.getPixelRGBA(x, y);
                damageTint$original[i] = alreadyTinted
                        ? damageTint$merge(current, damageTint$written[i], damageTint$original[i])
                        : current;
                image.setPixelRGBA(x, y, packed);
                damageTint$written[i] = packed;
            }
        }
        texture.upload();
    }

    @Unique
    private NativeImage damageTint$image() {
        NativeImage image = texture.getPixels();
        if (image == null) throw new IllegalStateException("Overlay texture's image is null");
        return image;
    }

    @Unique
    private static int damageTint$merge(int current, int written, int original) {
        if (((current ^ written) & 0x00FFFFFF) != 0) return current;
        int alpha = (current & 0xFF000000) == (written & 0xFF000000)
                ? original & 0xFF000000
                : current & 0xFF000000;
        return original & 0x00FFFFFF | alpha;
    }
}
