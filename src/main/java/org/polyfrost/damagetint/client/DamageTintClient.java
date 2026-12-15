/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.polyfrost.damagetint.client.utils.OverlayModifier;

public final class DamageTintClient {
    private static final long CHROMA_FRAME_NANOS = 1_000_000_000L / 60;
    private static OverlayTexture tintedOverlay;
    private static long lastChromaUpdate;

    private DamageTintClient() {
    }

    public static void initialize() {
        KeyMapping openConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.damagetint.config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.damagetint"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.consumeClick()) {
                client.setScreen(DamageTintConfig.createScreen(client.screen));
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> onFrame(Minecraft.getInstance()));
    }

    private static void onFrame(Minecraft minecraft) {
        if (minecraft.gameRenderer == null) return;
        OverlayTexture overlay = minecraft.gameRenderer.overlayTexture();
        if (overlay != tintedOverlay) {
            tintedOverlay = overlay;
            DamageTintConfig.applyOverlayColors((OverlayModifier) overlay);
        }

        if (!DamageTintConfig.enabled || !DamageTintConfig.hasChroma()) {
            lastChromaUpdate = 0L;
            return;
        }
        long now = System.nanoTime();
        if (now - lastChromaUpdate >= CHROMA_FRAME_NANOS) {
            lastChromaUpdate = now;
            DamageTintConfig.updateOverlayColors();
        }
    }
}
