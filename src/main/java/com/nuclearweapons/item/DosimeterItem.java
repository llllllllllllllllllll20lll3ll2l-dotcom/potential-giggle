package com.nuclearweapons.item;

import com.nuclearweapons.registry.ModBlocks;
import com.nuclearweapons.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Дозиметр: ПКМ — показывает уровень заражения местности
 * и наличие радиации у игрока.
 */
public class DosimeterItem extends Item {
    public DosimeterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int soil = 0;
            BlockPos origin = player.blockPosition();
            for (int dx = -16; dx <= 16; dx++) {
                for (int dy = -8; dy <= 8; dy++) {
                    for (int dz = -16; dz <= 16; dz++) {
                        if (level.getBlockState(origin.offset(dx, dy, dz)).is(ModBlocks.RADIOACTIVE_SOIL.get())) {
                            soil++;
                        }
                    }
                }
            }
            String dose = "0";
            if (soil > 64) {
                dose = "3";
            } else if (soil > 16) {
                dose = "2";
            } else if (soil > 0) {
                dose = "1";
            }
            player.sendSystemMessage(Component.translatable("msg.nuclearweapons.dosimeter", dose, Integer.toString(soil)));

            MobEffectInstance effect = player.getEffect(ModEffects.radiationHolder());
            if (effect != null) {
                player.sendSystemMessage(Component.translatable(
                    "msg.nuclearweapons.dosimeter_effect", Integer.toString(effect.getAmplifier() + 1)));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
