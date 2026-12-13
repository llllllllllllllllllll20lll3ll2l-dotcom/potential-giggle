package com.nuclearweapons.explosion;

import com.nuclearweapons.entity.MushroomCloudEntity;
import com.nuclearweapons.registry.ModBlocks;
import com.nuclearweapons.registry.ModDamageTypes;
import com.nuclearweapons.registry.ModEffects;
import com.nuclearweapons.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * Ядерный взрыв: кратер, ударная волна, пожары, радиоактивное заражение,
 * грибное облако, урон и радиация для живых существ.
 */
public class NukeExplosion {
    /** Блоки, которые ядерный взрыв не может разрушить. */
    private static final Set<Block> IMMUNE = Set.of(
        Blocks.BEDROCK, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.RESPAWN_ANCHOR,
        Blocks.REINFORCED_DEEPSLATE, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK,
        Blocks.REPEATING_COMMAND_BLOCK, Blocks.BARRIER, Blocks.END_PORTAL_FRAME, Blocks.END_PORTAL
    );

    /** Взрыв по уровню боеголовки: 1 — ядерная, 2 — термоядерная, 3 — царь-бомба. */
    public static void explodeWarhead(ServerLevel level, Vec3 pos, int tier,
                                      @Nullable Entity source, @Nullable LivingEntity owner) {
        if (tier == 2) {
            explode(level, pos, 22, 52, 72, source, owner);
        } else if (tier == 3) {
            explode(level, pos, 34, 78, 104, source, owner);
        } else {
            explode(level, pos, 14, 32, 44, source, owner);
        }
    }

    public static void explode(ServerLevel level, Vec3 pos, int craterRadius, int blastRadius, int radiationRadius,
                               @Nullable Entity source, @Nullable LivingEntity owner) {
        // Звук и световая вспышка
        for (int i = 0; i < 6; i++) {
            level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
                4.0F, 0.65F + level.random.nextFloat() * 0.35F);
        }
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 8, 4.0D, 4.0D, 4.0D, 0.0D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 200, 6.0D, 6.0D, 6.0D, 0.1D);

        // Грибное облако
        MushroomCloudEntity cloud = new MushroomCloudEntity(ModEntities.MUSHROOM_CLOUD.get(), level);
        cloud.moveTo(pos.x, pos.y + craterRadius * 0.6D, pos.z, 0.0F, 0.0F);
        level.addFreshEntity(cloud);

        carveCrater(level, pos, craterRadius);
        contaminate(level, pos, craterRadius, radiationRadius);
        damageEntities(level, pos, blastRadius, radiationRadius, source, owner);
    }

    /** Кратер: сносит блоки, в центре спекает песок в стекло и камень в базальт. */
    private static void carveCrater(ServerLevel level, Vec3 pos, int radius) {
        BlockPos origin = BlockPos.containing(pos);
        int depth = (int) (radius * 0.55D);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -depth; dy <= depth; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double distSq = dx * dx + dy * dy * 2.2D + dz * dz;
                    double edge = radius * (0.85D + level.random.nextDouble() * 0.3D);
                    if (distSq > edge * edge) {
                        continue;
                    }
                    BlockPos bp = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(bp);
                    if (state.isAir() || isImmune(level, bp, state)) {
                        continue;
                    }
                    double dist = Math.sqrt(distSq);
                    if (dist < radius * 0.3D) {
                        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
                            level.setBlock(bp, Blocks.GLASS.defaultBlockState(), 2);
                        } else if (state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE)
                                || state.is(Blocks.ANDESITE) || state.is(Blocks.GRANITE)
                                || state.is(Blocks.DIORITE) || state.is(Blocks.TUFF)
                                || state.is(Blocks.COBBLESTONE) || state.is(Blocks.DEEPSLATE_COBBLESTONE)) {
                            level.setBlock(bp, Blocks.SMOOTH_BASALT.defaultBlockState(), 2);
                        } else {
                            level.removeBlock(bp, false);
                        }
                    } else {
                        level.removeBlock(bp, false);
                    }
                    // Пожары по краю кратера
                    if (dist > radius * 0.75D && level.random.nextFloat() < 0.05F
                            && level.getBlockState(bp.above()).isAir()) {
                        level.setBlock(bp, Blocks.FIRE.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    /** Радиоактивное заражение местности вокруг эпицентра. */
    private static void contaminate(ServerLevel level, Vec3 pos, int craterRadius, int radiationRadius) {
        BlockPos origin = BlockPos.containing(pos);
        int r2 = radiationRadius * radiationRadius;
        for (int dx = -radiationRadius; dx <= radiationRadius; dx++) {
            for (int dz = -radiationRadius; dz <= radiationRadius; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > r2) {
                    continue;
                }
                double dist = Math.sqrt(d2);
                if (dist < craterRadius * 0.5D) {
                    continue;
                }
                float chance = (float) (1.0D - dist / radiationRadius) * 0.75F;
                if (level.random.nextFloat() > chance) {
                    continue;
                }
                for (int dy = 12; dy >= -12; dy--) {
                    BlockPos bp = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(bp);
                    if (state.isAir()) {
                        continue;
                    }
                    if (level.getBlockState(bp.above()).isAir() && !isImmune(level, bp, state)) {
                        level.setBlock(bp, ModBlocks.RADIOACTIVE_SOIL.get().defaultBlockState(), 2);
                    }
                    break;
                }
            }
        }
    }

    /** Ударная волна и радиация для всего живого. */
    private static void damageEntities(ServerLevel level, Vec3 pos, int blastRadius, int radiationRadius,
                                       @Nullable Entity source, @Nullable LivingEntity owner) {
        AABB area = new AABB(pos, pos).inflate(blastRadius * 1.2D);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area,
            entity -> !entity.isSpectator());
        for (LivingEntity entity : entities) {
            double dist = entity.position().distanceTo(pos);
            if (dist <= blastRadius) {
                float damage = (float) ((1.0D - dist / blastRadius) * 24.0D) + 4.0F;
                entity.hurt(ModDamageTypes.nuclearBlast(level, source, owner), damage);
                entity.setRemainingFireTicks(100);
                Vec3 push = entity.position().subtract(pos);
                if (push.lengthSqr() > 0.001D) {
                    entity.setDeltaMovement(entity.getDeltaMovement()
                        .add(push.normalize().scale((1.0D - dist / blastRadius) * 2.2D + 0.3D)));
                    entity.fallDistance = 0.0F;
                }
            }
            if (dist <= radiationRadius && entity instanceof Player) {
                Player player = (Player) entity;
                int amplifier = (int) ((1.0D - dist / radiationRadius) * 3.0D);
                if (amplifier > 3) {
                    amplifier = 3;
                }
                player.addEffect(new MobEffectInstance(ModEffects.radiationHolder(), 1200, amplifier, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 1, true, true));
            }
        }
    }

    private static boolean isImmune(ServerLevel level, BlockPos pos, BlockState state) {
        return IMMUNE.contains(state.getBlock())
            || state.is(BlockTags.WITHER_IMMUNE)
            || state.getDestroySpeed(level, pos) < 0.0F;
    }
}
