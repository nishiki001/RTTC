package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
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
    /** How far to the sides it fills. */
    public static final int REACH = 16;
    private static final int WIDE = 2 * REACH + 1, LAYER = WIDE * WIDE;
    /** The places of one layer. */
    private static final int[] FAR_FIRST = IntStream.range(0, LAYER).boxed().sorted(Comparator.comparingInt(FloodGateBlockEntity::far).reversed()).mapToInt(Integer::intValue).toArray();
    private static final int INTERVAL = 10, BUCKETS = 4;
    /** How long it waits when there is nothing left to fill. A change right below it, or somebody who asks, wakes it up. */
    private static final int REST = 200;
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
    private int placed;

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
                this.tank.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
                level.playSound(null, this.worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.3F, 0.8F);
                return;
            }
            refused++;
        }
        if (this.places.isEmpty()) {
            this.restsUntil = now + REST;
        }
    }

    void wake() {
        this.restsUntil = 0;
    }

    /** Air, plants and the like, and what only flows there. */
    private static boolean isRoom(BlockState state, Fluid fluid) {
        return state.getFluidState().isEmpty() ? state.canBeReplaced() : isSame(state, fluid) && !state.getFluidState().isSource();
    }

    private static boolean isSame(BlockState state, Fluid fluid) {
        return state.getBlock() instanceof LiquidBlock && state.getFluidState().getType().isSame(fluid);
    }

    /** Everything that is connected with the block below, also through what is full already. */
    private void findPlaces(ServerLevel level, Fluid fluid) {
        BlockPos start = this.worldPosition.below();
        BitSet seen = new BitSet(), room = new BitSet(); // by layers from the start down
        IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
        int first = REACH * WIDE + REACH;
        seen.set(first);
        queue.enqueue(first);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty()) {
            int place = queue.dequeueInt(), x = place % WIDE, z = place / WIDE % WIDE;
            at(start, place, pos);
            LevelChunk chunk = level.isOutsideBuildHeight(pos) ? null : BlockNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state == null) {
                continue;
            }
            if (isRoom(state, fluid)) {
                room.set(place);
            } else if (!isSame(state, fluid)) {
                continue;
            }
            visit(place + LAYER, seen, queue);
            if (place >= LAYER) {
                visit(place - LAYER, seen, queue);
            }
            if (x > 0) {
                visit(place - 1, seen, queue);
            }
            if (x < WIDE - 1) {
                visit(place + 1, seen, queue);
            }
            if (z > 0) {
                visit(place - WIDE, seen, queue);
            }
            if (z < WIDE - 1) {
                visit(place + WIDE, seen, queue);
            }
        }
        for (int layer = 0; layer < room.length(); layer += LAYER) { // the lowest and closest last
            for (int column : FAR_FIRST) {
                if (room.get(layer + column)) {
                    this.places.add(at(start, layer + column, pos).asLong());
                }
            }
        }
    }

    private static void visit(int place, BitSet seen, IntArrayFIFOQueue queue) {
        if (!seen.get(place)) {
            seen.set(place);
            queue.enqueue(place);
        }
    }

    private static BlockPos at(BlockPos start, int place, BlockPos.MutableBlockPos pos) {
        return pos.setWithOffset(start, place % WIDE - REACH, -(place / LAYER), place / WIDE % WIDE - REACH);
    }

    private static int far(int column) {
        int x = column % WIDE - REACH, z = column / WIDE - REACH;
        return x * x + z * z;
    }

    /** Whether nothing can get out below it. */
    private boolean isShut(Fluid fluid) {
        BlockState below = this.level.getBlockState(this.worldPosition.below());
        return !isRoom(below, fluid) && !isSame(below, fluid);
    }

    @Override
    public Component describe() {
        FluidStack fluid = this.tank.getFluid();
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.flood_gate.off")
                : fluid.getAmount() < FluidType.BUCKET_VOLUME ? Component.translatable("message.rttc.flood_gate.empty")
                : isShut(fluid.getFluid()) ? Component.translatable("message.rttc.flood_gate.blocked", this.level.getBlockState(this.worldPosition.below()).getBlock().getName())
                : this.level.getGameTime() < this.restsUntil ? Component.translatable("message.rttc.flood_gate.full", REACH)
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
