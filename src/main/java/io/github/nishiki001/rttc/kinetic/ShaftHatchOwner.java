package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** For the controller's block of a multiblock whose shafts go to {@link ShaftHatchBlock hatches} in its walls, and none to itself. To the networks both are connected, wherever they are. */
public interface ShaftHatchOwner extends KineticPart, MultiblockController {
    @Override
    default boolean connects(BlockState state, Direction side) {
        return false;
    }

    /** All sizes must have their hatches at the same places. */
    @Override
    default List<BlockPos> farParts(BlockPos pos, BlockState state, Function<BlockPos, BlockState> loaded) {
        List<BlockPos> hatches = new ArrayList<>();
        multiblock().forEach(pos, state.getValue(FacingMachineBlock.FACING), (at, part) -> {
            if (part.optional()) {
                BlockState there = loaded.apply(at);
                if (there == null || there.is(ModBlocks.SHAFT_HATCH)) {
                    hatches.add(at.immutable());
                }
            }
        });
        return hatches;
    }

    /** For {@link KineticMachine#problem}: that there is none yet, or null. */
    @Nullable
    default Component missingHatch(Level level, BlockPos pos, BlockState state) {
        return farParts(pos, state, level::getBlockState).isEmpty() ? Component.translatable("message.rttc.shaft_hatch.missing") : null;
    }
}
