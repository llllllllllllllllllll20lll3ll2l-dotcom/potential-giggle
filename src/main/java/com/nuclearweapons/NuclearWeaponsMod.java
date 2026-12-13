package com.nuclearweapons;

import com.nuclearweapons.registry.ModBlockEntities;
import com.nuclearweapons.registry.ModBlocks;
import com.nuclearweapons.registry.ModCreativeTabs;
import com.nuclearweapons.registry.ModEffects;
import com.nuclearweapons.registry.ModEntities;
import com.nuclearweapons.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Ядерное Оружие — мод для Minecraft 1.21.1 (Forge).
 * Добавляет ядерное оружие: заряды, ракеты, пусковые установки,
 * цепочку обработки урана, радиацию и дозиметр.
 */
@Mod(NuclearWeaponsMod.MOD_ID)
public class NuclearWeaponsMod {
    public static final String MOD_ID = "nuclearweapons";

    public NuclearWeaponsMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
