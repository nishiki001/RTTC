package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Remembers which controller it belongs to, and looks for one only when somebody moves a fluid. */
public class FluidHatchBlockEntity extends BlockEntity {
    /** From a hatch to its controller, which is never higher: enough for the reactor. A large boiler pushes its steam out of the hatch on top by itself. */
    private static final int RANGE = 4, DOWN = 2;
    private static final int SEARCH_INTERVAL = 20;

    /** What pipes and actuators see; what they may do with it is up to the machine. */
    public final IFluidHandler tank = new TankAccess(this::findTank, true, true);
    private final Neighbours<IFluidHandler> outside = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    @Nullable
    private BlockPos controller;
    private long nextSearch;

    public FluidHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_HATCH.get(), pos, state);
    }

    /** For the controller: gives what is in the tank to the pipes and tanks around this hatch. Returns whether they took any. */
    public boolean push(ServerLevel level, IFluidHandler from) {
        boolean taken = false;
        for (Direction side : Direction.values()) {
            IFluidHandler to = this.outside.at(level, side);
            if (to != null) {
                taken |= !FluidUtil.tryFluidTransfer(to, from, Integer.MAX_VALUE, true).isEmpty();
            }
        }
        return taken;
    }

    private IFluidHandler findTank() {
        if (!(this.level instanceof ServerLevel server)) {
            return EmptyFluidHandler.INSTANCE;
        }
        IFluidHandler tank = this.controller == null ? null : tankOf(server, this.controller);
        if (tank == null && server.getGameTime() >= this.nextSearch) {
            this.nextSearch = server.getGameTime() + SEARCH_INTERVAL;
            this.controller = null;
            for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.offset(-RANGE, -DOWN, -RANGE), this.worldPosition.offset(RANGE, 0, RANGE))) {
                tank = tankOf(server, pos);
                if (tank != null) {
                    this.controller = pos.immutable();
                    break;
                }
            }
        }
        return tank == null ? EmptyFluidHandler.INSTANCE : tank;
    }

    @Nullable
    private IFluidHandler tankOf(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockState(pos).hasBlockEntity() && chunk.getBlockEntity(pos) instanceof HatchedMultiblock machine
                ? machine.tankBehind(this.worldPosition) : null;
    }
}
