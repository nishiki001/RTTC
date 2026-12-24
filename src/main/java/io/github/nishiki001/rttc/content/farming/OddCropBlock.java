package io.github.nishiki001.rttc.content.farming;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;

/** A crop with one rule of its own instead of light. Everything that makes plants grow does it by random ticks or bone meal, so the rule holds for machines, too. */
public class OddCropBlock extends SeedCropBlock {
    /** Of its random ticks, one in this many makes it grow. */
    static final int SLOWNESS = 5;

    public enum Need {
        LAVA("lava") {
            @Override
            boolean isMet(Level level, BlockPos pos) {
                for (BlockPos near : BlockPos.betweenClosed(pos.offset(-REACH, -1, -REACH), pos.offset(REACH, 1, REACH))) {
                    if (level.getFluidState(near).is(FluidTags.LAVA)) {
                        return true;
                    }
                }
                return false;
            }
        },
        /** Glass is no roof. On the Moon it is always right. */
        NIGHT("night") {
            @Override
            boolean isMet(Level level, BlockPos pos) {
                return level.canSeeSky(pos) && (level.isNight() || Planet.of(level) == Planet.MOON);
            }
        },
        DARK("dark") {
            @Override
            boolean isMet(Level level, BlockPos pos) {
                return level.getRawBrightness(pos, 0) <= DIM;
            }
        },
        /** It doesn't even stand on anything else. */
        MARS_DUST("mars_dust") {
            @Override
            boolean isMet(Level level, BlockPos pos) {
                return true;
            }
        };

        static final int REACH = 2, DIM = 7;
        private final String name;

        Need(String name) {
            this.name = name;
        }

        abstract boolean isMet(Level level, BlockPos pos);
    }

    public final Need need;

    public OddCropBlock(Need need, Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
        this.need = need;
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return simpleCodec(p -> new OddCropBlock(this.need, this::getBaseSeedId, p));
    }

    /** Or on something that isn't tilled. */
    public boolean needsField() {
        return this.need != Need.MARS_DUST;
    }

    /** Whether it is worth helping it now. */
    public boolean canGrow(Level level, BlockPos pos) {
        return this.need.isMet(level, pos);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return needsField() ? state.getBlock() instanceof FarmBlock : state.is(ModBlocks.MARS_DUST);
    }

    /** Like vanilla's, but in any light. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        TriState soilDecides = soil.canSustainPlant(level, below, Direction.UP, state);
        return soilDecides.isDefault() ? mayPlaceOn(soil, level, below) : soilDecides.isTrue();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isMaxAge(state) && this.need.isMet(level, pos) && CommonHooks.canCropGrow(level, pos, state, random.nextInt(SLOWNESS) == 0)) {
            level.setBlock(pos, getStateForAge(getAge(state) + 1), UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader reader, BlockPos pos, BlockState state) {
        return super.isValidBonemealTarget(reader, pos, state) && reader instanceof Level level && this.need.isMet(level, pos);
    }

    /** Says what it is waiting for. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.rttc.crop." + (this.need.isMet(level, pos) ? "growing" : this.need.name)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
