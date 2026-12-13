package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/**
 * Кастомные типы урона (определяются дата-файлами в data/nuclearweapons/damage_type/).
 */
public class ModDamageTypes {
    public static final ResourceKey<DamageType> NUCLEAR_BLAST =
        ResourceKey.create(Registries.DAMAGE_TYPE, NuclearWeaponsMod.id("nuclear_blast"));

    public static final ResourceKey<DamageType> RADIATION =
        ResourceKey.create(Registries.DAMAGE_TYPE, NuclearWeaponsMod.id("radiation"));

    public static DamageSource nuclearBlast(ServerLevel level, @Nullable Entity direct, @Nullable Entity attacker) {
        Holder<DamageType> holder = level.registryAccess()
            .registryOrThrow(Registries.DAMAGE_TYPE)
            .getHolderOrThrow(NUCLEAR_BLAST);
        return new DamageSource(holder, direct, attacker);
    }

    public static DamageSource radiation(ServerLevel level) {
        Holder<DamageType> holder = level.registryAccess()
            .registryOrThrow(Registries.DAMAGE_TYPE)
            .getHolderOrThrow(RADIATION);
        return new DamageSource(holder);
    }
}
