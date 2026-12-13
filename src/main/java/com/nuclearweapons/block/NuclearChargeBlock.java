package com.nuclearweapons.block;

import com.mojang.serialization.MapCodec;
import com.nuclearweapons.entity.PrimedNukeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * Ядерный заряд: ставится как блок, подрывается кремнём/огнивом или редстоуном.
 * tier: 1 — ядерный, 2 — термоядерный, 3 — царь-бомба.
 */
public class NuclearChargeBlock extends Block {
    public static final MapCodec<NuclearChargeBlock> CODEC = simpleCodec(props -> new NuclearChargeBlock(props, 1));

    private final int tier;

    public NuclearChargeBlock(BlockBehaviour.Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (!level.isClientSide) {
            prime(level, pos, player);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            if (stack.is(Items.FLINT_AND_STEEL)) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                stack.consume(1, player);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos)) {
            prime(level, pos, null);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        }
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (!level.isClientSide) {
            prime(level, pos, explosion.getIndirectSourceEntity());
        }
    }

    private void prime(Level level, BlockPos pos, @Nullable LivingEntity owner) {
        if (level.isClientSide) {
            return;
        }
        PrimedNukeEntity nuke = new PrimedNukeEntity(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, tier, owner);
        level.addFreshEntity(nuke);
        level.playSound(null, nuke.getX(), nuke.getY(), nuke.getZ(),
            SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(owner, GameEvent.PRIME_FUSE, pos);
    }
}
