package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** The opposite of the pump: puts down block after block, the lowest first, never higher than right below itself. */
public class FloodGateBlockEntity extends BlockEntity implements Described {
    /** How far to the sides it fills, and how many blocks it looks at for that. */
    public static final int REACH = 16, MOST = 16384;
    private static final int INTERVAL = 10, BUCKETS = 4;
    /** How long it waits when there is nothing left to fill: longer each time, because a full lake mostly stays full. */
    private static final int REST = 200, LONGEST_REST = 3200;
    /** After so many blocks it looks again, because somebody may have built something in there. */
    private static final int FRESH = 64;
    /** So many places where it may not put anything, like in protected land, it skips in one go. */
    private static final int MOST_REFUSED = 16;

    private final SavedTank tank = new SavedTank(this, BUCKETS * FluidType.BUCKET_VOLUME, this::canPutDown);
    /** For pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    /** Places to fill, the next one last. Found again when it is empty. */
    private final LongArrayList places = new LongArrayList();
    private Fluid listed = Fluids.EMPTY; // what the places are for
    private long restsUntil;
    private int rest = REST, placed;

    public FloodGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLOOD_GATE.get(), pos, state);
    }

    /** Steam has no block, and water doesn't stay in the Nether. */
    private boolean canPutDown(FluidStack stack) {
        return !block(stack.getFluid()).isAir() && (this.level == null || !stack.getFluidType().isVaporizedOnPlacement(this.level, this.worldPosition, stack));
    }

    private static BlockState block(Fluid fluid) {
        return fluid.defaultFluidState().createLegacyBlock();
    }

    void serverTick(ServerLevel level) {
        long now = level.getGameTime();
        if (Math.floorMod(now + this.worldPosition.hashCode(), INTERVAL) != 0 || now < this.restsUntil || this.tank.getFluidAmount() < FluidType.BUCKET_VOLUME || level.hasNeighborSignal(this.worldPosition)) {
            return;
        }
        Fluid fluid = this.tank.getFluid().getFluid();
        if (fluid != this.listed || this.placed >= FRESH) {
            this.placed = 0;
            this.places.clear();
            this.listed = fluid;
        }
        if (this.places.isEmpty()) {
            findPlaces(level, fluid);
        }
        int refused = 0;
        while (!this.places.isEmpty() && refused < MOST_REFUSED) {
            BlockPos pos = BlockPos.of(this.places.removeLong(this.places.size() - 1));
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null || !isRoom(chunk.getBlockState(pos), fluid)) {
                continue;
            }
            if (Digging.place(level, pos, block(fluid))) {
                this.placed++;
                this.rest = REST;
                this.tank.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
                level.playSound(null, this.worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.3F, 0.8F);
                return;
            }
            refused++;
        }
        if (this.places.isEmpty()) {
            this.restsUntil = now + this.rest;
            this.rest = Math.min(LONGEST_REST, 2 * this.rest);
        }
    }

    /** Air, plants and the like, and what only flows there. */
    private static boolean isRoom(BlockState state, Fluid fluid) {
        return state.getFluidState().isEmpty() ? state.canBeReplaced() : isSame(state, fluid) && !state.getFluidState().isSource();
    }

    private static boolean isSame(BlockState state, Fluid fluid) {
        return state.getBlock() instanceof LiquidBlock && state.getFluidState().getType().isSame(fluid);
    }

    /** Everything that is connected with the block below, also through what is full already. It goes down before it goes to the sides. */
    private void findPlaces(ServerLevel level, Fluid fluid) {
        BlockPos start = this.worldPosition.below();
        LongSet seen = new LongOpenHashSet();
        LongHeapPriorityQueue queue = new LongHeapPriorityQueue((a, b) -> {
            int byHeight = Integer.compare(BlockPos.getY(a), BlockPos.getY(b));
            return byHeight != 0 ? byHeight : Double.compare(far(start, a), far(start, b));
        });
        seen.add(start.asLong());
        queue.enqueue(start.asLong());
        while (!queue.isEmpty()) {
            BlockPos pos = BlockPos.of(queue.dequeueLong());
            LevelChunk chunk = level.isOutsideBuildHeight(pos) ? null : BlockNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state == null || !isRoom(state, fluid) && !isSame(state, fluid)) {
                continue;
            }
            if (isRoom(state, fluid)) {
                this.places.add(pos.asLong());
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.size() < MOST && next.getY() <= start.getY() && Math.abs(next.getX() - start.getX()) <= REACH && Math.abs(next.getZ() - start.getZ()) <= REACH && seen.add(next.asLong())) {
                    queue.enqueue(next.asLong());
                }
            }
        }
        this.places.sort((a, b) -> {
            int byHeight = Integer.compare(BlockPos.getY(b), BlockPos.getY(a));
            return byHeight != 0 ? byHeight : Double.compare(far(start, b), far(start, a));
        });
    }

    private static double far(BlockPos start, long pos) {
        int x = BlockPos.getX(pos) - start.getX(), z = BlockPos.getZ(pos) - start.getZ();
        return x * x + z * z;
    }

    @Override
    public Component describe() {
        FluidStack fluid = this.tank.getFluid();
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.flood_gate.off")
                : fluid.getAmount() < FluidType.BUCKET_VOLUME ? Component.translatable("message.rttc.flood_gate.empty")
                : this.level.getGameTime() < this.restsUntil ? Component.translatable("message.rttc.flood_gate.full")
                : Component.translatable("message.rttc.flood_gate.working", fluid.getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
    }
}
