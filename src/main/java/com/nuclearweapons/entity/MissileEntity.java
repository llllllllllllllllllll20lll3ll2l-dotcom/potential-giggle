package com.nuclearweapons.entity;

import com.nuclearweapons.explosion.NukeExplosion;
import com.nuclearweapons.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Ракета с ядерной боеголовкой. Летит по баллистической траектории,
 * взрывается при попадании или по истечении времени полёта.
 */
public class MissileEntity extends ThrowableItemProjectile {
    private int warhead = 1;
    private int life = 0;

    public MissileEntity(EntityType<? extends MissileEntity> type, Level level) {
        super(type, level);
    }

    public MissileEntity(EntityType<? extends MissileEntity> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
    }

    public MissileEntity(EntityType<? extends MissileEntity> type, double x, double y, double z, Level level) {
        super(type, x, y, z, level);
    }

    /** 1 — ядерная, 2 — термоядерная, 3 — царь-бомба. */
    public void setWarhead(int tier) {
        this.warhead = tier;
        Item item = ModItems.NUCLEAR_MISSILE.get();
        if (tier == 2) {
            item = ModItems.THERMONUCLEAR_MISSILE.get();
        } else if (tier == 3) {
            item = ModItems.TSAR_MISSILE.get();
        }
        this.setItem(new ItemStack(item));
    }

    public int getWarhead() {
        return warhead;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.NUCLEAR_MISSILE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.explode();
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.life++;
        if (this.level().isClientSide && this.life > 1) {
            this.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                this.getX(), this.getY() - 0.2D, this.getZ(), 0.0D, -0.02D, 0.0D);
        }
        if (!this.level().isClientSide && this.life > 220) {
            this.explode();
        }
    }

    private void explode() {
        LivingEntity owner = null;
        if (this.getOwner() instanceof LivingEntity) {
            owner = (LivingEntity) this.getOwner();
        }
        NukeExplosion.explodeWarhead((ServerLevel) this.level(), this.position(), this.warhead, this, owner);
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Warhead", this.warhead);
        tag.putInt("Life", this.life);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.warhead = tag.getInt("Warhead");
        this.life = tag.getInt("Life");
    }
}
