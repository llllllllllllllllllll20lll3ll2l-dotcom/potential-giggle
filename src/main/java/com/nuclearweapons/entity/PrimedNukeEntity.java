package com.nuclearweapons.entity;

import com.nuclearweapons.explosion.NukeExplosion;
import com.nuclearweapons.registry.ModEntities;
import com.nuclearweapons.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Заряд с горящим фитилём (как динамит, только ядерный).
 */
public class PrimedNukeEntity extends Entity implements ItemSupplier {
    private int tier = 1;
    private int fuse = 100;

    public PrimedNukeEntity(EntityType<? extends PrimedNukeEntity> type, Level level) {
        super(type, level);
    }

    public PrimedNukeEntity(Level level, double x, double y, double z, int tier, LivingEntity owner) {
        this(ModEntities.PRIMED_NUKE.get(), level);
        this.setPos(x, y, z);
        this.tier = tier;
        this.fuse = tier == 3 ? 160 : 100;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        // Нет синхронизируемых данных
    }

    @Override
    public void tick() {
        this.handlePortal();
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
        }
        this.fuse--;
        if (this.fuse <= 0) {
            this.discard();
            if (!this.level().isClientSide) {
                NukeExplosion.explodeWarhead((ServerLevel) this.level(), this.position(), this.tier, this, null);
            }
        } else if (this.level().isClientSide && this.fuse % 5 == 0) {
            this.level().addParticle(ParticleTypes.SMOKE,
                this.getX(), this.getY() + 0.6D, this.getZ(), 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    public ItemStack getItem() {
        Item item = ModItems.NUCLEAR_CHARGE.get();
        if (this.tier == 2) {
            item = ModItems.THERMONUCLEAR_CHARGE.get();
        } else if (this.tier == 3) {
            item = ModItems.TSAR_BOMBA.get();
        }
        return new ItemStack(item);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04D;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Tier", this.tier);
        tag.putInt("Fuse", this.fuse);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        this.tier = tag.getInt("Tier");
        this.fuse = tag.getInt("Fuse");
    }
}
