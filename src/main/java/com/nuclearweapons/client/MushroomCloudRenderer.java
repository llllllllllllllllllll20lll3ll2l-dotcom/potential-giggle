package com.nuclearweapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nuclearweapons.entity.MushroomCloudEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/**
 * Пустой рендер: грибное облако целиком состоит из частиц.
 */
public class MushroomCloudRenderer extends EntityRenderer<MushroomCloudEntity> {
    public MushroomCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MushroomCloudEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        // Частицы рисуются сервером через sendParticles
    }

    @Override
    public ResourceLocation getTextureLocation(MushroomCloudEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
