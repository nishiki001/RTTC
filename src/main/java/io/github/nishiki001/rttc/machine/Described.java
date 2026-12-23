package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.content.electric.SolarPanelBlock;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** A block entity without a screen that tells in one line how it is doing. */
public interface Described {
    /** Only asked on the server. Must not change anything: it may be asked again and again. */
    Component describe();

    /** For useWithoutItem. That is also called with an item in hand, and must then let the player place blocks. */
    static InteractionResult use(Level level, BlockPos pos, Player player) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Described machine) {
            player.displayClientMessage(machine.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The same for the controller of a multiblock, which first tells what is missing. */
    static <B extends Block & MultiblockController> InteractionResult use(Level level, BlockPos pos, Player player, B controller, Direction facing) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel server && !MultiblockFeedback.check(server, player, controller, pos, facing)) {
            return InteractionResult.CONSUME;
        }
        return use(level, pos, player);
    }

    /** Whatever there is to say about a block of ours, for mods that show it when somebody looks at it; null if that is nothing. */
    @Nullable
    static Component of(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(DoubleBlockHalf.LOWER) == DoubleBlockHalf.UPPER) {
            pos = pos.below(); // the block entity is there
        }
        BlockEntity entity = level.getBlockEntity(pos);
        if (state.getBlock() instanceof MultiblockController controller) {
            Direction facing = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH);
            if (controller.status(level, pos, facing) != MultiblockPattern.Status.FORMED) {
                return null; // what it would say is only true for a whole one
            }
        }
        if (entity instanceof Described machine) {
            return machine.describe();
        }
        if (entity instanceof Reading.Source source) {
            return source.reading().text();
        }
        if (entity instanceof KineticMachine || KineticNetworks.at(level, pos) != null) {
            return KineticStatus.describe(level, pos);
        }
        if (state.getBlock() instanceof SolarPanelBlock panel) {
            return panel.describe(level, pos);
        }
        ElectricNetwork cables = ElectricNetworks.at(level, pos);
        return cables == null ? null : cables.describe();
    }
}
