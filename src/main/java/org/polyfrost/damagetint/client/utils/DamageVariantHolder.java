/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.client.utils;

public interface DamageVariantHolder {
    DamageVariant damageTint$getVariant();

    void damageTint$setVariant(DamageVariant variant);

    int damageTint$getHurtTick();

    void damageTint$setHurtTick(int tick);
}
