package com.nuclearweapons.item;

import com.nuclearweapons.entity.MissileEntity;
import com.nuclearweapons.registry.ModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Ракета с ядерной боеголовкой. Запускается с руки (ПКМ)
 * или заряжается в пусковую установку.
 */
public class WarheadMissileItem extends Item {
    private final int tier;

    public WarheadMissileItem(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    /** 1 — ядерная, 2 — термоядерная, 3 — царь-бомба. */
    public int getTier() {
        return tier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.7F);
        if (!level.isClientSide) {
            MissileEntity missile = new MissileEntity(ModEntities.MISSILE.get(), player, level);
            missile.setWarhead(tier);
            missile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(missile);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
