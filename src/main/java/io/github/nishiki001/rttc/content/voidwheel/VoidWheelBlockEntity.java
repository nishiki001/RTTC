package io.github.nishiki001.rttc.content.voidwheel;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.weight.Heaviness;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.LargeRotorBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Stones fall into the void and turn it. It only uses up what its machines take. */
public class VoidWheelBlockEntity extends LargeRotorBlockEntity implements HatchedMultiblock {
    /** In Nm: as much as an alternator takes. */
    public static final int POWER = 16_000;
    /** What a stone does on its way down, in J. */
    public static final int JOULES = 16_000;
    /** How far the buckets go down below the axle, only for the eye. */
    public static final int DEEP = 28;
    static final int SLOTS = 3;
    private static final int SPEED = 2, LOOK_INTERVAL = 200, RATTLE_INTERVAL = 14;

    final ItemStackHandler stones = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return Heaviness.of(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler hopper = new RangedWrapper(this.stones, 0, SLOTS) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };
    /** Left in the stones that hang on the chain. */
    private double joules;
    /** Whether stones hang on it. */
    private boolean loaded;

    public VoidWheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOID_WHEEL.get(), pos, state, SPEED, LOOK_INTERVAL, 1.5F);
    }

    /** Only where things fall, and nothing catches them. */
    @Override
    protected int look(ServerLevel level) {
        if (Planet.of(level) != null) {
            return 0;
        }
        Direction across = facing().getClockWise();
        for (int side = -1; side <= 1; side++) {
            BlockPos column = hub().relative(across, side * VoidWheelBlock.RADIUS);
            LevelChunk chunk = KineticNetworks.loadedChunk(level, column);
            if (chunk == null) {
                return -1;
            }
            BlockPos.MutableBlockPos pos = column.mutable();
            for (int y = column.getY() - VoidWheelBlock.RADIUS - 1; y >= level.getMinBuildHeight(); y--) {
                if (!chunk.getBlockState(pos.setY(y)).isAir()) {
                    return 0;
                }
            }
        }
        return POWER;
    }

    @Override
    public int supply() {
        return this.loaded ? super.supply() : 0;
    }

    @Override
    protected void onShafts(ServerLevel level, KineticNetwork network) {
        if (super.supply() > 0 && network.isTurning() && this.loaded && network.supply() > 0) {
            this.joules -= (double) network.demand() * supply() / network.supply() * network.speed() * UPDATE_INTERVAL / 20; // its part of the work
            level.blockEntityChanged(this.worldPosition);
        }
        for (int slot = 0; slot < SLOTS && this.joules <= 0; slot++) {
            while (this.joules <= 0 && !this.stones.getStackInSlot(slot).isEmpty()) {
                this.joules += JOULES * Heaviness.of(this.stones.extractItem(slot, 1, false));
            }
        }
        if (this.loaded != this.joules > 0) {
            this.loaded = this.joules > 0;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** For the renderer. */
    public boolean isLoaded() {
        return this.loaded;
    }

    private int left() {
        int left = 0;
        for (int slot = 0; slot < SLOTS; slot++) {
            left += this.stones.getStackInSlot(slot).getCount();
        }
        return left;
    }

    @Nullable
    @Override
    public Component problem() {
        return !isWhole() ? null : Planet.of(this.level) != null ? Component.translatable("message.rttc.void_wheel.light")
                : super.supply() == 0 ? Component.translatable("message.rttc.void_wheel.ground") : this.loaded ? null : Component.translatable("message.rttc.void_wheel.empty");
    }

    @Nullable
    @Override
    public Component details() {
        return supply() == 0 ? null : Component.translatable("message.rttc.void_wheel.running", supply(), left());
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.equals(VoidWheelBlock.hatch(this.worldPosition, getBlockState())) ? this.hopper : null;
    }

    @Override
    public void panel(Panel panel) {
        for (int slot = 0; slot < SLOTS; slot++) {
            panel.in(this.stones, slot);
        }
        super.panel(panel);
    }

    void drop() {
        for (int slot = 0; slot < SLOTS; slot++) {
            Block.popResource(this.level, this.worldPosition, this.stones.getStackInSlot(slot));
        }
    }

    /** The buckets tip over at the bottom, and the chain rattles. */
    @Override
    protected void turning() {
        if (!this.loaded) {
            return;
        }
        BlockPos hub = hub();
        Direction side = facing().getCounterClockWise(); // where they go down
        RandomSource random = this.level.random;
        double x = hub.getX() + 0.5 + side.getStepX() * VoidWheelBlock.RADIUS, z = hub.getZ() + 0.5 + side.getStepZ() * VoidWheelBlock.RADIUS;
        for (int i = 0; i < 3; i++) {
            this.level.addAlwaysVisibleParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()), x + random.nextDouble() - 0.5, hub.getY() - DEEP - 2,
                    z + random.nextDouble() - 0.5, 0, -0.2, 0);
        }
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), RATTLE_INTERVAL) == 0) {
            this.level.playLocalSound(hub, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.2F, 0.5F + 0.1F * random.nextFloat(), false);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("stones", this.stones.serializeNBT(registries));
        tag.putDouble("joules", this.joules);
        tag.putBoolean("loaded", this.loaded);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.stones.deserializeNBT(registries, tag.getCompound("stones"));
        this.joules = tag.getDouble("joules");
        this.loaded = tag.getBoolean("loaded");
    }
}
