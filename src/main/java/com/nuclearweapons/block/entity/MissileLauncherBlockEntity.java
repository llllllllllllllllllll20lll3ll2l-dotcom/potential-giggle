package com.nuclearweapons.block.entity;

import com.nuclearweapons.block.MissileLauncherBlock;
import com.nuclearweapons.entity.MissileEntity;
import com.nuclearweapons.item.WarheadMissileItem;
import com.nuclearweapons.registry.ModBlockEntities;
import com.nuclearweapons.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MissileLauncherBlockEntity extends BlockEntity {
    private ItemStack missile = ItemStack.EMPTY;

    public MissileLauncherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MISSILE_LAUNCHER.get(), pos, state);
    }

    public ItemStack getMissile() {
        return missile;
    }

    public void setMissile(ItemStack stack) {
        this.missile = stack;
        setChanged();
    }

    public ItemStack takeMissile() {
        ItemStack stack = this.missile;
        this.missile = ItemStack.EMPTY;
        setChanged();
        return stack;
    }

    /** Запуск ракеты: полёт вверх-вперёд по направлению установки. */
    public void launch() {
        if (level == null || missile.isEmpty()) {
            return;
        }
        if (!(missile.getItem() instanceof WarheadMissileItem)) {
            return;
        }
        WarheadMissileItem warhead = (WarheadMissileItem) missile.getItem();
        if (!level.isClientSide && level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            double x = worldPosition.getX() + 0.5D;
            double y = worldPosition.getY() + 1.2D;
            double z = worldPosition.getZ() + 0.5D;

            MissileEntity entity = new MissileEntity(ModEntities.MISSILE.get(), level);
            entity.moveTo(x, y, z, 0.0F, 0.0F);
            entity.setWarhead(warhead.getTier());

            Direction dir = getBlockState().getValue(MissileLauncherBlock.FACING);
            entity.shoot(dir.getStepX(), 1.2D, dir.getStepZ(), 1.6F, 2.0F);

            level.addFreshEntity(entity);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 40, 0.6D, 0.6D, 0.6D, 0.02D);
            level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1.5F, 0.6F);
        }
        this.missile = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Missile", 10)) {
            this.missile = ItemStack.parse(registries, tag.getCompound("Missile")).orElse(ItemStack.EMPTY);
        } else {
            this.missile = ItemStack.EMPTY;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.missile.isEmpty()) {
            tag.put("Missile", this.missile.save(registries));
        }
    }
}
