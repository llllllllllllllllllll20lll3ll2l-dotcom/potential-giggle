package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.block.entity.MissileLauncherBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, NuclearWeaponsMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<MissileLauncherBlockEntity>> MISSILE_LAUNCHER =
        BLOCK_ENTITIES.register("missile_launcher", () -> BlockEntityType.Builder
            .of(MissileLauncherBlockEntity::new, ModBlocks.MISSILE_LAUNCHER.get())
            .build(null));
}
