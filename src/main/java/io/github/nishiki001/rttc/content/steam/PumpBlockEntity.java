package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Looks twice a second whether there is water below and room for it. The water isn't used up, so one source block is enough. */
public class PumpBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 200;
    private static final int INTERVAL = 10;
    /** In mB each time, at 1 rad/s. It waits until there is room for that much. */
    public static final int STROKE = 500;

    private final Map<Direction, BlockCapabilityCache<IFluidHandler, Direction>> tanks = new EnumMap<>(Direction.class);
    private boolean water, room;
    private long lastTick;

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMP.get(), pos, state);
    }

    @Override
    public int demand() {
        return this.water && this.room && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return !this.water ? Component.translatable("message.rttc.pump.no_water") : !this.room ? Component.translatable("message.rttc.pump.no_room") : null;
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if ((this.lastTick + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        LevelChunk chunk = KineticNetworks.loadedChunk(level, this.worldPosition);
        FluidState below = chunk == null ? Fluids.EMPTY.defaultFluidState() : chunk.getFluidState(this.worldPosition.below());
        this.water = below.isSource() && below.is(FluidTags.WATER);
        IFluidHandler tank = this.water ? findRoom(level) : null;
        this.room = tank != null;
        KineticNetwork network = this.room ? KineticNetworks.at(level, this.worldPosition) : null;
        int speed = network == null ? 0 : network.speed();
        if (speed > 0) {
            tank.fill(new FluidStack(Fluids.WATER, STROKE * speed), IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, this.worldPosition, SoundEvents.GENERIC_SWIM, SoundSource.BLOCKS, 0.1F, 0.7F);
        }
    }

    /** The first neighbour with room for a whole stroke. */
    @Nullable
    private IFluidHandler findRoom(ServerLevel level) {
        FluidStack stroke = new FluidStack(Fluids.WATER, STROKE);
        for (Direction side : Direction.values()) {
            BlockPos next = this.worldPosition.relative(side);
            if (side == Direction.DOWN || KineticNetworks.loadedChunk(level, next) == null) {
                continue;
            }
            IFluidHandler tank = this.tanks.computeIfAbsent(side, s -> BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, next, s.getOpposite(),
                    () -> !isRemoved(), () -> {})).getCapability();
            if (tank != null && tank.fill(stroke.copy(), IFluidHandler.FluidAction.SIMULATE) == STROKE) {
                return tank;
            }
        }
        return null;
    }
}
