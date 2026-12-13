package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.block.MissileLauncherBlock;
import com.nuclearweapons.block.NuclearChargeBlock;
import com.nuclearweapons.block.RadioactiveSoilBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, NuclearWeaponsMod.MOD_ID);

    public static final RegistryObject<Block> URANIUM_ORE = BLOCKS.register("uranium_ore",
        () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).strength(3.0F)
            .requiresCorrectToolForDrops().sound(SoundType.STONE)));

    public static final RegistryObject<Block> DEEPSLATE_URANIUM_ORE = BLOCKS.register("deepslate_uranium_ore",
        () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE).strength(4.5F)
            .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));

    public static final RegistryObject<Block> NUCLEAR_CHARGE = BLOCKS.register("nuclear_charge",
        () -> new NuclearChargeBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(3.5F)
            .sound(SoundType.METAL).ignitedByLava(), 1));

    public static final RegistryObject<Block> THERMONUCLEAR_CHARGE = BLOCKS.register("thermonuclear_charge",
        () -> new NuclearChargeBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE).strength(3.5F)
            .sound(SoundType.METAL).ignitedByLava(), 2));

    public static final RegistryObject<Block> TSAR_BOMBA = BLOCKS.register("tsar_bomba",
        () -> new NuclearChargeBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.FIRE).strength(3.5F)
            .sound(SoundType.METAL).ignitedByLava(), 3));

    public static final RegistryObject<Block> MISSILE_LAUNCHER = BLOCKS.register("missile_launcher",
        () -> new MissileLauncherBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(5.0F)
            .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final RegistryObject<Block> RADIOACTIVE_SOIL = BLOCKS.register("radioactive_soil",
        () -> new RadioactiveSoilBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.6F)
            .randomTicks().sound(SoundType.GRAVEL)));
}
