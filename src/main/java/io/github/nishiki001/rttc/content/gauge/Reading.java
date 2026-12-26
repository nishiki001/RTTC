package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.content.arcade.ArcadeScores;
import io.github.nishiki001.rttc.content.rail.Timetable;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import javax.annotation.Nullable;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.content.pipe.SortingFluidPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** What a gauge shows: how full or how busy something is, from 0 to 1, and that in words. A display board shows the list instead, if there is one. */
public record Reading(double part, String big, Component text, List<Line> list) {
    /** What stands on the left and on the right. */
    public record Line(String left, String right) {}

    public Reading(double part, String big, Component text) {
        this(part, big, text, List.of());
    }

    public Reading(double part, Component text) {
        this(part, Math.round(part * 100) + "%", text);
    }

    /** The highest value of the dial, and of redstone. */
    static final int FULL = 15;

    /** A block entity that knows better than its tanks and items what matters. */
    public interface Source {
        Reading reading();
    }

    /** With numbers: "Heat: 20 / 100 °C". The key takes the percentage, then the two of them. */
    public static Reading of(String what, double value, double most) {
        double part = most <= 0 ? 0 : Mth.clamp(value / most, 0, 1);
        return new Reading(part, Component.translatable("message.rttc.gauge." + what, (int) Math.round(part * 100), Math.round(value), Math.round(most)));
    }

    /** As many steps of the dial are in each quarter, so that each quarter starts with a step of its own. */
    private static final int[] QUARTERS = {4, 3, 4, 3};

    /** Like a comparator: 0 is only for nothing at all, and 15 only for full. */
    static int level(double part) {
        if (part <= 0) {
            return 0;
        }
        double left = Math.min(1, part) * QUARTERS.length + 1e-6;
        int level = 1;
        for (int steps : QUARTERS) {
            if (left < 1) {
                return level + (int) (left * steps);
            }
            left--;
            level += steps;
        }
        return level;
    }

    /** From whichever side there is something to measure. */
    @Nullable
    static Reading of(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            Reading reading = of(level, pos, side);
            if (reading != null) {
                return reading;
            }
        }
        return null;
    }

    /** Null if there is nothing to measure, or the block isn't loaded. */
    @Nullable
    static Reading of(ServerLevel level, BlockPos pos, Direction side) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return null;
        }
        BlockState state = chunk.getBlockState(pos);
        BlockEntity entity = chunk.getBlockEntity(pos);
        if (entity instanceof Source source) {
            return source.reading();
        }
        if (state.is(ModBlocks.ARCADE_MACHINE)) {
            return ArcadeScores.of(level).read();
        }
        if (state.is(ModBlocks.STATION_RAIL)) {
            return Timetable.read(level, pos);
        }
        KineticNetwork shafts = KineticNetworks.at(level, pos);
        if (shafts != null) {
            shafts.update();
            return of("shaft", shafts.supply() == 0 ? 0 : shafts.demand(), shafts.supply());
        }
        ElectricNetwork cables = ElectricNetworks.at(level, pos);
        if (cables != null) {
            return new Reading(cables.load(), cables.describe());
        }
        if (level.getCapability(ElectricPort.CAPABILITY, pos, state, entity, side) instanceof StorePort port && port.store() != null) {
            EnergyStore store = port.store();
            return of("energy", store.energy() / 1000, store.capacity() / 1000);
        }
        IFluidHandler tanks = state.getBlock() instanceof FluidPipeBlock || state.getBlock() instanceof SortingFluidPipeBlock ? null : level.getCapability(Capabilities.FluidHandler.BLOCK, pos, state, entity, side);
        if (tanks != null) {
            long amount = 0, capacity = 0;
            for (int i = 0; i < tanks.getTanks(); i++) {
                amount += tanks.getFluidInTank(i).getAmount();
                capacity += tanks.getTankCapacity(i);
            }
            if (capacity > 0) {
                return of("fluid", amount, capacity);
            }
        }
        if (state.hasAnalogOutputSignal()) {
            int signal = state.getAnalogOutputSignal(level, pos);
            return new Reading(signal == 0 ? 0 : (signal - 1) / (FULL - 1.0) + 1e-6, Component.translatable("message.rttc.gauge.signal", signal));
        }
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, state, entity, side);
        if (items != null && items.getSlots() > 0) {
            int signal = ItemHandlerHelper.calcRedstoneFromInventory(items);
            return new Reading(signal == 0 ? 0 : (signal - 1) / (FULL - 1.0) + 1e-6, Component.translatable("message.rttc.gauge.signal", signal));
        }
        return null;
    }
}
