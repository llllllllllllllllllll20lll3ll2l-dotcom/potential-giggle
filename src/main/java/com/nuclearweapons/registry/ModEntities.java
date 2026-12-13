package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.entity.MissileEntity;
import com.nuclearweapons.entity.MushroomCloudEntity;
import com.nuclearweapons.entity.PrimedNukeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NuclearWeaponsMod.MOD_ID);

    public static final RegistryObject<EntityType<MissileEntity>> MISSILE =
        ENTITY_TYPES.register("missile", () -> EntityType.Builder
            .<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
            .sized(0.6F, 0.6F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("missile"));

    public static final RegistryObject<EntityType<PrimedNukeEntity>> PRIMED_NUKE =
        ENTITY_TYPES.register("primed_nuke", () -> EntityType.Builder
            .<PrimedNukeEntity>of(PrimedNukeEntity::new, MobCategory.MISC)
            .sized(0.98F, 0.98F)
            .clientTrackingRange(10)
            .updateInterval(10)
            .build("primed_nuke"));

    public static final RegistryObject<EntityType<MushroomCloudEntity>> MUSHROOM_CLOUD =
        ENTITY_TYPES.register("mushroom_cloud", () -> EntityType.Builder
            .<MushroomCloudEntity>of(MushroomCloudEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(16)
            .updateInterval(4)
            .build("mushroom_cloud"));
}
