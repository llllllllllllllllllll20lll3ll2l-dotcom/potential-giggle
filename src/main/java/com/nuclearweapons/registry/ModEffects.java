package com.nuclearweapons.registry;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.effect.RadiationEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, NuclearWeaponsMod.MOD_ID);

    public static final RegistryObject<MobEffect> RADIATION =
        MOB_EFFECTS.register("radiation", () -> new RadiationEffect(MobEffectCategory.HARMFUL, 0x9ACD32));

    /** Holder нужен для MobEffectInstance и проверок hasEffect в 1.21.1. */
    public static Holder<MobEffect> radiationHolder() {
        return BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(
            ResourceKey.create(Registries.MOB_EFFECT, NuclearWeaponsMod.id("radiation")));
    }
}
