package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.electric.ElectricSmeltingRecipe;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.kinetic.Digging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Doesn't explode: it melts the ground under it and falls into the shaft, again and again until it has burnt out. Ores that it meets are smelted. */
public class ThermiteBlock extends ChargeBlock {
    /** In ticks: until it burns, and how long it burns. It needs about 7 for a layer. */
    static final int FUSE = 40, BURNING = 175;
    /** As hard as obsidian, but obsidian itself melts. */
    private static final float HOLDS = 1200;
    private static final float DAMAGE = 4;
    private static final int FIRE_SECONDS = 5;

    public ThermiteBlock(Properties properties) {
        super(properties, FUSE + BURNING);
    }

    @Override
    protected boolean canBeDisarmed(PrimedCharge charge) {
        return charge.getFuse() > BURNING;
    }

    @Override
    protected void countDown(ServerLevel level, PrimedCharge charge) {
        if (charge.getFuse() > BURNING) {
            return;
        }
        if (charge.tickCount % 2 == 0) {
            level.sendParticles(ParticleTypes.LAVA, charge.getX(), charge.getY() + 0.5, charge.getZ(), 2, 0.6, 0.2, 0.6, 0);
            level.sendParticles(ParticleTypes.FLAME, charge.getX(), charge.getY() + 0.2, charge.getZ(), 6, 0.8, 0.1, 0.8, 0.02);
        }
        if (charge.onGround() && ServerSettings.BLASTS_BREAK_BLOCKS.get()) {
            melt(level, charge, charge.blockPosition().below());
            charge.setDeltaMovement(Vec3.ZERO); // or it would hop on the edge of the hole
        }
    }

    private static void melt(ServerLevel level, PrimedCharge charge, BlockPos middle) {
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof LiquidBlock || !melts(level, pos, state, charge)) {
                continue;
            }
            if (state.is(Tags.Blocks.ORES)) {
                Block.getDrops(state, level, pos, null, charge, tool).forEach(drop -> Block.popResource(level, middle.above(), ElectricSmeltingRecipe.smelt(level, drop)));
            }
            if (state.hasBlockEntity()) {
                level.destroyBlock(pos, false, charge); // a chest still loses what is in it
            } else {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, charge.getBoundingBox().inflate(1))) {
            entity.igniteForSeconds(FIRE_SECONDS);
            entity.hurt(level.damageSources().inFire(), DAMAGE);
        }
        level.playSound(null, middle, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 0.6F);
    }

    private static boolean melts(ServerLevel level, BlockPos pos, BlockState state, PrimedCharge charge) {
        return state.getDestroySpeed(level, pos) >= 0 && (state.getBlock().getExplosionResistance() < HOLDS || state.is(Tags.Blocks.OBSIDIANS))
                && !ForceFields.covers(level, Vec3.atCenterOf(pos))
                && (charge.getOwner() instanceof ServerPlayer player ? Digging.isAllowed(level, pos, state, player) : Digging.isAllowed(level, pos, state));
    }

    /** Burnt out. */
    @Override
    protected void explode(ServerLevel level, PrimedCharge charge) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, charge.getX(), charge.getY() + 0.5, charge.getZ(), 30, 0.6, 0.4, 0.6, 0.02);
        level.playSound(null, charge.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 0.7F);
    }
}
