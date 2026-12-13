package com.nuclearweapons.block;

import com.mojang.serialization.MapCodec;
import com.nuclearweapons.registry.ModDamageTypes;
import com.nuclearweapons.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Заражённая почва: накладывает радиацию на всё живое рядом,
 * со временем постепенно распадается (очищается).
 */
public class RadioactiveSoilBlock extends Block {
    public static final MapCodec<RadioactiveSoilBlock> CODEC = simpleCodec(RadioactiveSoilBlock::new);

    public RadioactiveSoilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) entity;
            living.addEffect(new MobEffectInstance(ModEffects.radiationHolder(), 200, 0, true, true));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(4.0D));
        for (LivingEntity living : nearby) {
            living.addEffect(new MobEffectInstance(ModEffects.radiationHolder(), 240, 0, true, true));
            if (random.nextFloat() < 0.25F) {
                living.hurt(ModDamageTypes.radiation(level), 1.0F);
            }
        }
        // Полураспад: почва постепенно очищается
        if (random.nextFloat() < 0.02F) {
            level.setBlock(pos, Blocks.COARSE_DIRT.defaultBlockState(), 2);
        }
    }
}
