package com.nuclearweapons.client;

import com.nuclearweapons.NuclearWeaponsMod;
import com.nuclearweapons.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NuclearWeaponsMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MISSILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.PRIMED_NUKE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.MUSHROOM_CLOUD.get(), MushroomCloudRenderer::new);
    }
}
