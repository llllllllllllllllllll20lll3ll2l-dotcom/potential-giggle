package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NuclearWeaponsMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> NUCLEAR_TAB =
        CREATIVE_MODE_TABS.register("nuclearweapons", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.nuclearweapons"))
            .icon(() -> new ItemStack(ModItems.NUCLEAR_CORE.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.RAW_URANIUM.get());
                output.accept(ModItems.URANIUM_INGOT.get());
                output.accept(ModItems.ENRICHED_URANIUM.get());
                output.accept(ModItems.PLUTONIUM_INGOT.get());
                output.accept(ModItems.NUCLEAR_CORE.get());
                output.accept(ModItems.URANIUM_ORE.get());
                output.accept(ModItems.DEEPSLATE_URANIUM_ORE.get());
                output.accept(ModItems.NUCLEAR_CHARGE.get());
                output.accept(ModItems.THERMONUCLEAR_CHARGE.get());
                output.accept(ModItems.TSAR_BOMBA.get());
                output.accept(ModItems.NUCLEAR_MISSILE.get());
                output.accept(ModItems.THERMONUCLEAR_MISSILE.get());
                output.accept(ModItems.TSAR_MISSILE.get());
                output.accept(ModItems.MISSILE_LAUNCHER.get());
                output.accept(ModItems.RADIOACTIVE_SOIL.get());
                output.accept(ModItems.DOSIMETER.get());
            })
            .build());
}
