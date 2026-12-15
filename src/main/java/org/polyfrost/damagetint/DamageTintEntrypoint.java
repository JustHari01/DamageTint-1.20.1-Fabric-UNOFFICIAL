/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint;

import net.fabricmc.api.ClientModInitializer;
import org.polyfrost.damagetint.client.DamageTintClient;

public final class DamageTintEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DamageTintClient.initialize();
    }
}
