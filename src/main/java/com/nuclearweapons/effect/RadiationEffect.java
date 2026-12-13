package com.nuclearweapons.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Лучевая болезнь: постепенно отнимает здоровье, игнорируя броню.
 */
public class RadiationEffect extends MobEffect {
    public RadiationEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity.tickCount % 20 == 0) {
            entity.hurt(entity.damageSources().magic(), 1.0F + amplifier * 0.5F);
        }
        return true;
    }
}
