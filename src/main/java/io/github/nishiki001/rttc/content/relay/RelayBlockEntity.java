package io.github.nishiki001.rttc.content.relay;

import io.github.nishiki001.rttc.content.teleport.Pointing;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Offers what another block offers on the same side: its slots, tanks and electric port. They are the very same objects, so a network that
 * reaches a machine both ways still counts it once. It holds nothing itself, and never loads a chunk.
 */
public class RelayBlockEntity extends BlockEntity implements ElectricBlock.Ticking, Described, Pointing {
    /** In blocks, along each axis. */
    public static final int RANGE = 16;
    private static final int LOOK_INTERVAL = 20;

    /** One kind of connection. */
    private final class Mirror<T> {
        private final BlockCapability<T, Direction> kind;
        private final Map<Direction, BlockCapabilityCache<T, Direction>> sides = new HashMap<>(); // null is a side as well

        Mirror(BlockCapability<T, Direction> kind) {
            this.kind = kind;
        }

        @Nullable
        T at(@Nullable Direction side) {
            if (!(level instanceof ServerLevel server) || !isInReach(target) || isRelay(server, target)) {
                return null;
            }
            BlockCapabilityCache<T, Direction> cache = this.sides.get(side);
            if (cache == null) {
                BlockPos of = target;
                cache = BlockCapabilityCache.create(this.kind, server, of, side, () -> !isRemoved() && of.equals(target), RelayBlockEntity.this::changed);
                this.sides.put(side, cache);
            }
            return cache.getCapability();
        }
    }

    private final Mirror<IItemHandler> items = new Mirror<>(Capabilities.ItemHandler.BLOCK);
    private final Mirror<IFluidHandler> fluids = new Mirror<>(Capabilities.FluidHandler.BLOCK);
    private final Mirror<ElectricPort> ports = new Mirror<>(ElectricPort.CAPABILITY);
    private final Outlets outlets = new Outlets(this);
    @Nullable
    private BlockPos target;
    private int lookIn;
    private boolean givesPower;

    public RelayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RELAY.get(), pos, state);
    }

    @Nullable
    public IItemHandler items(@Nullable Direction side) {
        return this.items.at(side);
    }

    @Nullable
    public IFluidHandler fluids(@Nullable Direction side) {
        return this.fluids.at(side);
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        return this.ports.at(side);
    }

    private boolean isInReach(@Nullable BlockPos there) {
        return there != null && Math.max(Math.abs(there.getY() - this.worldPosition.getY()), Math.max(Math.abs(there.getX() - this.worldPosition.getX()), Math.abs(there.getZ() - this.worldPosition.getZ()))) <= RANGE;
    }

    /** Two of them could lead to each other for ever. */
    private static boolean isRelay(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof RelayBlock;
    }

    /** The other block came, went or became something else. */
    private void changed() {
        this.lookIn = 0;
        this.level.invalidateCapabilities(this.worldPosition);
    }

    /** The cables of a generator only run because it runs them, and it doesn't know the ones here. */
    @Override
    public void serverTick() {
        if (this.target == null) {
            return;
        }
        if (--this.lookIn <= 0) {
            this.lookIn = LOOK_INTERVAL;
            this.givesPower = false;
            for (Direction side : Direction.values()) {
                ElectricPort port = port(side);
                this.givesPower |= port != null && port.role() != ElectricPort.Role.MACHINE;
            }
        }
        if (this.givesPower) {
            this.outlets.run();
        }
    }

    @Override
    public String pointTo(ServerLevel level, GlobalPos there) {
        BlockPos pos = there.pos();
        if (!there.dimension().equals(level.dimension()) || !isInReach(pos)) {
            return "message.rttc.relay.far";
        }
        if (isRelay(level, pos) || !offersAnything(level, pos)) {
            return "message.rttc.relay.nothing";
        }
        this.target = pos.immutable();
        this.items.sides.clear();
        this.fluids.sides.clear();
        this.ports.sides.clear();
        setChanged();
        changed();
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RelayBlock.LINKED, false));
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RelayBlock.LINKED, true));
        showWay(level);
        return "message.rttc.linking_tool.linked";
    }

    private static boolean offersAnything(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side) != null || level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side) != null
                    || level.getCapability(ElectricPort.CAPABILITY, pos, side) != null) {
                return true;
            }
        }
        return false;
    }

    /** Sparks from here to there. */
    void showWay(ServerLevel level) {
        if (!isInReach(this.target)) {
            return;
        }
        Vec3 from = Vec3.atCenterOf(this.worldPosition), way = Vec3.atCenterOf(this.target).subtract(from);
        int steps = Math.max(1, (int) (way.length() * 3));
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.add(way.scale((double) i / steps));
            level.sendParticles(ParticleTypes.WITCH, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    @Override
    public Component describe() {
        if (this.target == null) {
            return Component.translatable("message.rttc.relay.none");
        }
        boolean there = isInReach(this.target) && this.level.isLoaded(this.target) && offersAnything((ServerLevel) this.level, this.target);
        return there ? Component.translatable("message.rttc.relay.leads", this.level.getBlockState(this.target).getBlock().getName(), this.target.getX(), this.target.getY(), this.target.getZ())
                : Component.translatable("message.rttc.relay.gone", this.target.getX(), this.target.getY(), this.target.getZ());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.target != null) {
            tag.putLong("target", this.target.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.target = tag.contains("target") ? BlockPos.of(tag.getLong("target")) : null;
    }
}
