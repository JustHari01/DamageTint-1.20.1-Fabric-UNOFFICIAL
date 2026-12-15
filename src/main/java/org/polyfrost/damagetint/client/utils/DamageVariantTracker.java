/* Based on DamageTint by Polyfrost. Modified by JustHari01 for the 1.20.1 Fabric port. */
package org.polyfrost.damagetint.client.utils;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;

public final class DamageVariantTracker {
    private static final int CRIT_WINDOW_TICKS = 1;

    private DamageVariantTracker() {
    }

    public static void record(LivingEntity entity, DamageSource source) {
        DamageVariantHolder holder = (DamageVariantHolder) entity;
        holder.damageTint$setVariant(classify(source));
        holder.damageTint$setHurtTick(entity.tickCount);
    }

    public static void recordCrit(LivingEntity entity) {
        DamageVariantHolder holder = (DamageVariantHolder) entity;
        DamageVariant variant = holder.damageTint$getVariant();
        if (variant == null || entity.tickCount - holder.damageTint$getHurtTick() > CRIT_WINDOW_TICKS) {
            return;
        }

        if (entity.hurtTime > 0) {
            holder.damageTint$setVariant(DamageVariant.CRIT);
        }
    }

    public static DamageVariant get(LivingEntity entity) {
        DamageVariant variant = ((DamageVariantHolder) entity).damageTint$getVariant();
        return variant != null ? variant : DamageVariant.OTHER;
    }

    private static DamageVariant classify(DamageSource source) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return DamageVariant.RANGED;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            return DamageVariant.EXPLOSION;
        }
        if (source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypes.SONIC_BOOM)
                || source.is(DamageTypes.DRAGON_BREATH)
                || source.is(DamageTypes.WITHER)) {
            return DamageVariant.MAGIC;
        }

        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile) {
            return DamageVariant.RANGED;
        }
        if (direct instanceof LivingEntity && direct == source.getEntity()) {
            return DamageVariant.MELEE;
        }
        return DamageVariant.OTHER;
    }
}
