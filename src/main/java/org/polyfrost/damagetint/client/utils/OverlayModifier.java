/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.client.utils;

public interface OverlayModifier {
    void damageTint$setOverlayColors(int[] argbByColumn, boolean fade);

    void damageTint$restoreOverlayColors();
}
