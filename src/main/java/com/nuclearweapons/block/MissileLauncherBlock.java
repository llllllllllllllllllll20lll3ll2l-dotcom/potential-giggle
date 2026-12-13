package com.nuclearweapons.block;

import com.mojang.serialization.MapCodec;
import com.nuclearweapons.block.entity.MissileLauncherBlockEntity;
import com.nuclearweapons.item.WarheadMissileItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * Пусковая установка (ШПУ): ПКМ с ракетой — зарядить,
 * редстоун-сигнал — запуск ракеты вверх-вперёд.
 */
public class MissileLauncherBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MissileLauncherBlock> CODEC = simpleCodec(MissileLauncherBlock::new);
    public static final BooleanProperty LOADED = BooleanProperty.create("loaded");

    public MissileLauncherBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(LOADED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LOADED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
            .setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(LOADED, false);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MissileLauncherBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() instanceof WarheadMissileItem && !state.getValue(LOADED)) {
            if (!level.isClientSide) {
                if (level.getBlockEntity(pos) instanceof MissileLauncherBlockEntity) {
                    MissileLauncherBlockEntity launcher = (MissileLauncherBlockEntity) level.getBlockEntity(pos);
                    launcher.setMissile(stack.copyWithCount(1));
                    stack.shrink(1);
                    level.setBlock(pos, state.setValue(LOADED, true), 3);
                    level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (state.getValue(LOADED)) {
            if (!level.isClientSide) {
                if (level.getBlockEntity(pos) instanceof MissileLauncherBlockEntity) {
                    MissileLauncherBlockEntity launcher = (MissileLauncherBlockEntity) level.getBlockEntity(pos);
                    ItemStack missile = launcher.takeMissile();
                    if (!missile.isEmpty()) {
                        if (!player.getInventory().add(missile)) {
                            player.drop(missile, false);
                        }
                        level.setBlock(pos, state.setValue(LOADED, false), 3);
                        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide && level.hasNeighborSignal(pos) && state.getValue(LOADED)) {
            if (level.getBlockEntity(pos) instanceof MissileLauncherBlockEntity) {
                MissileLauncherBlockEntity launcher = (MissileLauncherBlockEntity) level.getBlockEntity(pos);
                launcher.launch();
                level.setBlock(pos, state.setValue(LOADED, false), 3);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MissileLauncherBlockEntity) {
            MissileLauncherBlockEntity launcher = (MissileLauncherBlockEntity) level.getBlockEntity(pos);
            ItemStack missile = launcher.getMissile();
            if (!missile.isEmpty()) {
                popResource(level, pos, missile);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
