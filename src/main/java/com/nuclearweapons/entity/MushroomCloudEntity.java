package com.nuclearweapons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;

/**
 * Грибное облако: поднимается вверх и испускает частицы дыма.
 */
public class MushroomCloudEntity extends Entity {
    private int age = 0;

    public MushroomCloudEntity(EntityType<? extends MushroomCloudEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        // Нет синхронизируемых данных
    }

    @Override
    public void tick() {
        this.age++;
        this.setDeltaMovement(0.0D, 0.12D, 0.0D);
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!this.level().isClientSide && this.level() instanceof ServerLevel && this.age % 4 == 0) {
            ServerLevel serverLevel = (ServerLevel) this.level();
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                this.getX(), this.getY(), this.getZ(), 20, 3.0D, 1.6D, 3.0D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                this.getX(), this.getY(), this.getZ(), 12, 2.2D, 1.2D, 2.2D, 0.005D);
            if (this.age < 40) {
                serverLevel.sendParticles(ParticleTypes.FLASH,
                    this.getX(), this.getY() - 4.0D, this.getZ(), 2, 2.0D, 2.0D, 2.0D, 0.0D);
            }
        }
        if (this.age > 300) {
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Age", this.age);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        this.age = tag.getInt("Age");
    }
}
