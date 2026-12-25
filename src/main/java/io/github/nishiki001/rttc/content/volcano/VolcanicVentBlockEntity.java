package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModParticles;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Erupts for a minute every few days, while somebody is around. In between it only compares two numbers, and smokes. */
public class VolcanicVentBlockEntity extends BlockEntity {
    static final int LASTS = 1200, WARNS = 600;
    private static final int DAY = 24_000, EVERY = 5, RUMBLES = 50;
    /** After it slept through its time, because nobody was there, or if it is new. */
    private static final int SOONEST = 1200, LATEST = 12_000;
    /** How far from the vent bombs come down, in blocks. The smallest cone is wider. */
    static final int NEAREST = 12, FURTHEST = 38;
    private static final int DEEPEST = 12;

    /** When it erupts next, in game time. */
    private long next;

    public VolcanicVentBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOLCANIC_VENT.get(), pos, state);
    }

    void eruptAt(long time) {
        this.next = time;
        setChanged();
    }

    /** The lowest air above its lava, or null if something is in the way. */
    @Nullable
    static BlockPos opening(Level level, BlockPos vent) {
        for (int i = 1; i <= DEEPEST; i++) {
            BlockState state = level.getBlockState(vent.above(i));
            if (!state.getFluidState().is(FluidTags.LAVA)) {
                return i > 1 && state.isAir() ? vent.above(i) : null;
            }
        }
        return null;
    }

    void serverTick(ServerLevel level) {
        long now = level.getGameTime();
        if (now < this.next - WARNS) {
            return;
        }
        if (now >= this.next + LASTS) {
            boolean over = now == this.next + LASTS;
            eruptAt(now + (over ? Mth.nextInt(level.random, 2 * DAY, 4 * DAY) : WARNS + Mth.nextInt(level.random, SOONEST, LATEST)));
            show(level, false);
            return;
        }
        BlockPos opening = (now - this.next) % EVERY == 0 ? opening(level, this.worldPosition) : null;
        if (opening == null) {
            return;
        }
        if ((now - this.next) % RUMBLES == 0) {
            boolean erupts = now >= this.next;
            level.playSound(null, opening, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, erupts ? 8 : 5, erupts ? 0.5F : 0.3F);
        }
        if (now >= this.next) {
            show(level, true);
            LavaBomb.launch(level, opening);
        }
    }

    private void show(ServerLevel level, boolean erupting) {
        if (getBlockState().getValue(VolcanicVentBlock.ERUPTING) != erupting) {
            level.setBlock(this.worldPosition, getBlockState().setValue(VolcanicVentBlock.ERUPTING, erupting), Block.UPDATE_CLIENTS);
        }
    }

    /** A column of smoke that shows from far away where the volcano is, and fire while it erupts. */
    static void clientTick(Level level, BlockPos pos, BlockState state) {
        boolean erupting = state.getValue(VolcanicVentBlock.ERUPTING);
        if (level.getGameTime() % (erupting ? 2 : 6) != 0) {
            return;
        }
        BlockPos opening = opening(level, pos);
        if (opening == null) {
            return;
        }
        RandomSource random = level.random;
        level.addAlwaysVisibleParticle(ModParticles.VOLCANO_SMOKE.get(), true, opening.getX() + 0.5 + 2 * random.nextGaussian(), opening.getY() + 1, opening.getZ() + 0.5 + 2 * random.nextGaussian(),
                0.03, erupting ? 0.32 : 0.16, 0);
        if (erupting) {
            for (int i = 0; i < 8; i++) {
                level.addAlwaysVisibleParticle(ParticleTypes.LAVA, true, opening.getX() + 0.5 + 2 * random.nextGaussian(), opening.getY() + 6 * random.nextDouble(),
                        opening.getZ() + 0.5 + 2 * random.nextGaussian(), 0, 0, 0);
                level.addAlwaysVisibleParticle(ParticleTypes.FLAME, true, opening.getX() + 0.5 + random.nextGaussian(), opening.getY(), opening.getZ() + 0.5 + random.nextGaussian(),
                        0.15 * random.nextGaussian(), 0.5 + 0.5 * random.nextDouble(), 0.15 * random.nextGaussian());
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("next", this.next);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.next = tag.getLong("next");
    }
}
