package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Glowing rock out of a volcano. Where it hits bare volcanic stone, it leaves something behind; it never changes any other block. */
public class LavaBomb extends ThrowableItemProjectile {
    private static final float DAMAGE = 6, SULPHUR = 0.4F, SOIL = 0.6F, MAGMA = 0.65F;
    private static final double DRAG = 0.99;
    private static final int LONGEST = 300;

    public LavaBomb(EntityType<? extends LavaBomb> type, Level level) {
        super(type, level);
    }

    /** Up, and so far to one side that it comes down on the slope. */
    static void launch(ServerLevel level, BlockPos from) {
        double angle = level.random.nextDouble() * 2 * Math.PI, far = Mth.nextDouble(level.random, VolcanicVentBlockEntity.NEAREST, VolcanicVentBlockEntity.FURTHEST);
        BlockPos goal = from.offset((int) (far * Math.cos(angle)), 0, (int) (far * Math.sin(angle)));
        if (!level.isLoaded(goal)) {
            return;
        }
        LavaBomb bomb = new LavaBomb(ModEntities.LAVA_BOMB.get(), level);
        double up = 1.1 + 0.6 * level.random.nextDouble(), drop = level.getHeight(Heightmap.Types.MOTION_BLOCKING, goal.getX(), goal.getZ()) - from.getY();
        int ticks = 0;
        for (double y = 0, speed = up; ticks < LONGEST && (speed > 0 || y > drop); ticks++) {
            y += speed;
            speed = speed * DRAG - bomb.getDefaultGravity();
        }
        double across = far * (1 - DRAG) / (1 - Math.pow(DRAG, ticks));
        bomb.setPos(from.getX() + 0.5, from.getY() + 0.5, from.getZ() + 0.5);
        bomb.setDeltaMovement(across * Math.cos(angle), up, across * Math.sin(angle));
        level.addFreshEntity(bomb);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.MAGMA_BLOCK;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, true, getX(), getY(), getZ(), 0, 0, 0);
            level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!level().isClientSide) {
            hit.getEntity().hurt(damageSources().fallingBlock(this), DAMAGE);
            hit.getEntity().igniteForSeconds(3);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level() instanceof ServerLevel level) {
            settle(level, hit.getBlockPos(), level.random);
        }
    }

    /** What nobody has fetched gets buried again, so that the cone is never full of it. */
    static void settle(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        float chance = random.nextFloat();
        Block left = state.is(ModBlocks.SULPHUR_CRUST) || state.is(Blocks.MAGMA_BLOCK) ? ModBlocks.VOLCANIC_STONE.get() : !state.is(ModBlocks.VOLCANIC_STONE) ? null
                : chance < SULPHUR ? ModBlocks.SULPHUR_CRUST.get() : chance < SOIL ? ModBlocks.VOLCANIC_SOIL.get() : chance < MAGMA ? Blocks.MAGMA_BLOCK : null;
        if (left != null) {
            level.setBlockAndUpdate(pos, left.defaultBlockState());
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.LAVA, getX(), getY(), getZ(), 8, 0.2, 0.2, 0.2, 0);
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.6F);
            discard();
        }
    }
}
