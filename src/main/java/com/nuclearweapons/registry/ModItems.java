package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.item.DosimeterItem;
import com.nuclearweapons.item.WarheadMissileItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, NuclearWeaponsMod.MOD_ID);

    // --- Материалы ---
    public static final RegistryObject<Item> RAW_URANIUM =
        ITEMS.register("raw_uranium", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> URANIUM_INGOT =
        ITEMS.register("uranium_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENRICHED_URANIUM =
        ITEMS.register("enriched_uranium", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PLUTONIUM_INGOT =
        ITEMS.register("plutonium_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NUCLEAR_CORE =
        ITEMS.register("nuclear_core", () -> new Item(new Item.Properties()));

    // --- Ракеты (запускаются с руки или из пусковой установки) ---
    public static final RegistryObject<Item> NUCLEAR_MISSILE =
        ITEMS.register("nuclear_missile", () -> new WarheadMissileItem(new Item.Properties().stacksTo(16), 1));
    public static final RegistryObject<Item> THERMONUCLEAR_MISSILE =
        ITEMS.register("thermonuclear_missile", () -> new WarheadMissileItem(new Item.Properties().stacksTo(16), 2));
    public static final RegistryObject<Item> TSAR_MISSILE =
        ITEMS.register("tsar_missile", () -> new WarheadMissileItem(new Item.Properties().stacksTo(8), 3));

    // --- Приборы ---
    public static final RegistryObject<Item> DOSIMETER =
        ITEMS.register("dosimeter", () -> new DosimeterItem(new Item.Properties().stacksTo(1)));

    // --- Предметы блоков ---
    public static final RegistryObject<Item> URANIUM_ORE =
        ITEMS.register("uranium_ore", () -> new BlockItem(ModBlocks.URANIUM_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEEPSLATE_URANIUM_ORE =
        ITEMS.register("deepslate_uranium_ore", () -> new BlockItem(ModBlocks.DEEPSLATE_URANIUM_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> NUCLEAR_CHARGE =
        ITEMS.register("nuclear_charge", () -> new BlockItem(ModBlocks.NUCLEAR_CHARGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> THERMONUCLEAR_CHARGE =
        ITEMS.register("thermonuclear_charge", () -> new BlockItem(ModBlocks.THERMONUCLEAR_CHARGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TSAR_BOMBA =
        ITEMS.register("tsar_bomba", () -> new BlockItem(ModBlocks.TSAR_BOMBA.get(), new Item.Properties()));
    public static final RegistryObject<Item> MISSILE_LAUNCHER =
        ITEMS.register("missile_launcher", () -> new BlockItem(ModBlocks.MISSILE_LAUNCHER.get(), new Item.Properties()));
    public static final RegistryObject<Item> RADIOACTIVE_SOIL =
        ITEMS.register("radioactive_soil", () -> new BlockItem(ModBlocks.RADIOACTIVE_SOIL.get(), new Item.Properties()));
}
