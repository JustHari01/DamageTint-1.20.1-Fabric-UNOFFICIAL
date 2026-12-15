/* Based on DamageTint by Polyfrost. Modified by JustHari01 for Minecraft 1.20.1 damage types. */
package org.polyfrost.damagetint.client.utils;

public enum DamageVariant {
    OTHER(0),
    MELEE(1),
    RANGED(2),
    MAGIC(3),
    CRIT(4),
    EXPLOSION(5);

    public static final int COLUMNS = 16;

    private final int column;

    DamageVariant(int column) {
        this.column = column;
    }

    public int column() {
        return column;
    }
}
