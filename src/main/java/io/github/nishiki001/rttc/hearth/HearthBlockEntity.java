package io.github.nishiki001.rttc.hearth;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.server.level.ServerLevel;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.content.steam.SteamSupply;
import io.github.nishiki001.rttc.kinetic.Stokable;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inventory and fire of a {@link HearthBlock}. The slots are the inputs, then fuel, then the output. Fuel moves into the fuel bar
 * whenever there is room. A machine says what its inputs become and what a tick of fire does.
 */
public abstract class HearthBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Stokable, HatchedMultiblock {
    /** Why it can't be lit. */
    public enum Problem { NONE, ALREADY_LIT, NO_INPUT, NO_FUEL, OUTPUT_FULL }

    public static final int DATA_FUEL = 0, DATA_PROGRESS = 1, DATA_PROBLEM = 2, DATA_HEAT = 3, DATA_STEAM = 4, DATA_COUNT = 5;
    public static final int TICKS_PER_FUEL = 1200; // 1 min
    /** The fuel bar holds this many pieces. */
    public static final int MAX_FUEL_ITEMS = 16;
    public static final int MAX_FUEL = MAX_FUEL_ITEMS * TICKS_PER_FUEL;
    /** How long it can light itself again after it has run out of something, and how often it looks. */
    static final int EMBERS = 1200, LOOKS = 10;

    private final int inputs, ticks;
    private final int[] inputSlots, outputSlots;
    private NonNullList<ItemStack> items;
    private int fuel; // in ticks
    private int progress;
    private int embers; // in ticks
    private long lastTick;
    private int bellows; // that blew since the last tick
    /** Only in those that run on steam. It comes through the hatch behind the controller, or from a boiler against that hatch. */
    @Nullable
    private final SteamSupply steam;
    private final MultiblockWatch watch;
    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_FUEL -> fuel;
                case DATA_PROGRESS -> progress;
                case DATA_PROBLEM -> problem().ordinal();
                case DATA_STEAM -> hasSteam() ? 1 : 0;
                default -> heat();
            };
        }

        @Override
        public void set(int index, int value) {} // the server's values are never set through the menu

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    /** ticks of work for one result. */
    protected HearthBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int inputs, int ticks, boolean steam) {
        super(type, pos, state);
        this.inputs = inputs;
        this.ticks = ticks;
        this.inputSlots = IntStream.rangeClosed(0, inputs).toArray(); // with the fuel
        this.outputSlots = new int[] {inputs + 1};
        this.items = NonNullList.withSize(inputs + 2, ItemStack.EMPTY);
        this.watch = new MultiblockWatch(pattern());
        this.steam = steam ? new SteamSupply(this) : null;
    }

    /** Must be the same as in its {@link HearthMenu}. */
    protected HearthFuel fuelKind() {
        return HearthFuel.CHARCOAL;
    }

    /** What the inputs become, or nothing. */
    protected abstract ItemStack result();

    /** Takes what one result needs out of the inputs. */
    protected abstract void consume();

    /** Whether something may go into an input slot. */
    protected abstract boolean acceptsInput(int slot, ItemStack stack);

    /** Every tick while lit. Calls {@link #burn}. */
    protected abstract void tickLit(int bellows);

    /** Every tick while not lit: must cost next to nothing. */
    protected void tickUnlit() {}

    /** In °C, for fires that have to get hot first. */
    protected int heat() {
        return 0;
    }

    void serverTick() {
        this.lastTick = this.level.getGameTime();
        ItemStack added = this.items.get(this.inputs);
        if (added.is(fuelKind().tag) && this.fuel + TICKS_PER_FUEL <= MAX_FUEL) {
            added.shrink(1);
            this.fuel += TICKS_PER_FUEL;
            setChanged();
        }
        int blowing = this.bellows;
        this.bellows = 0;
        if (!isLit()) {
            tickUnlit();
            if (this.embers > 0 && --this.embers % LOOKS == 0 && canLight() && isFormed()) {
                setLit(true);
            }
            return;
        }
        switch (this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(HearthBlock.FACING))) {
            case UNLOADED -> {} // wait
            case INCOMPLETE -> { // a wall was broken
                this.level.playSound(null, this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.0F);
                setLit(false);
            }
            case FORMED -> {
                tickLit(blowing);
                this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
            }
        }
    }

    private BlockPos hatch() {
        return this.worldPosition.relative(getBlockState().getValue(HearthBlock.FACING).getOpposite(), 2);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return this.steam != null && hatch.equals(hatch()) ? this.steam.inlet : null;
    }

    private boolean hasSteam() {
        if (this.steam == null || !(this.level instanceof ServerLevel server)) {
            return false;
        }
        this.steam.look(server, hatch().relative(getBlockState().getValue(HearthBlock.FACING).getOpposite()));
        return this.steam.isRunning();
    }

    /** One tick's worth of steam, if there is any. */
    protected final boolean useSteam() {
        return hasSteam() && this.steam.use();
    }

    /** Burns one tick of fuel, and does this many ticks of work. */
    protected final void burn(int work) {
        if (blocker() != Problem.NONE) {
            setLit(false);
            this.embers = EMBERS;
            return;
        }
        this.fuel--;
        this.progress += work;
        if (this.progress >= this.ticks) {
            this.progress = 0;
            ItemStack made = result().copy(), output = this.items.get(this.inputs + 1);
            consume();
            if (output.isEmpty()) {
                this.items.set(this.inputs + 1, made);
            } else {
                output.grow(made.getCount());
            }
            setChanged();
        }
    }

    private Problem blocker() {
        ItemStack made = result();
        if (made.isEmpty()) {
            return Problem.NO_INPUT;
        }
        if (this.fuel <= 0) {
            return Problem.NO_FUEL;
        }
        ItemStack output = this.items.get(this.inputs + 1);
        boolean room = output.isEmpty() || ItemStack.isSameItemSameComponents(output, made) && output.getCount() + made.getCount() <= output.getMaxStackSize();
        return room ? Problem.NONE : Problem.OUTPUT_FULL;
    }

    /** Why it can't be lit. The shape is checked separately, see {@link #isFormed}. */
    public Problem problem() {
        return isLit() ? Problem.ALREADY_LIT : blocker();
    }

    public boolean canLight() {
        return problem() == Problem.NONE;
    }

    private MultiblockPattern pattern() {
        return ((HearthBlock) getBlockState().getBlock()).multiblock();
    }

    public boolean isFormed() {
        return this.watch.now(this.level, this.worldPosition, getBlockState().getValue(HearthBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    public boolean isLit() {
        return getBlockState().getValue(HearthBlock.LIT);
    }

    public void setLit(boolean lit) {
        if (this.level != null && isLit() != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(HearthBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (result().isEmpty()) {
            this.progress = 0; // otherwise a half-done one continues after refilling
        }
        setChanged();
    }

    /** The bottom layer, all around. */
    @Override
    public boolean takesAirAt(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && pattern().isWall(this.worldPosition, getBlockState().getValue(HearthBlock.FACING), hatch);
    }

    @Override
    public boolean isBurning() {
        return isLit() && this.level.getGameTime() - this.lastTick <= 1; // loaded, but may not tick
    }

    @Override
    public void blow() {
        this.bellows++;
    }

    /** What is still in the fuel bar; a started one is lost. The slots are dropped by the block. */
    void dropFuel(Level level, BlockPos pos) {
        if (this.fuel >= TICKS_PER_FUEL) {
            Block.popResource(level, pos, new ItemStack(fuelKind().item(), this.fuel / TICKS_PER_FUEL));
        }
        this.fuel = 0;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return this.inputs + 2;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < this.inputs ? acceptsInput(slot, stack) : slot == this.inputs && stack.is(fuelKind().tag);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.fuel = 0;
        this.embers = 0;
    }

    /** Only the mouth and the bottom can be reached, the walls cover the rest: things go in, and the result comes out below. */
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? this.outputSlots : this.inputSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == this.inputs + 1;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("burn", this.fuel);
        tag.putInt("progress", this.progress);
        tag.putInt("embers", this.embers);
        if (this.steam != null) {
            this.steam.save(tag, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.fuel = tag.getInt("burn");
        this.progress = tag.getInt("progress");
        this.embers = tag.getInt("embers");
        if (this.steam != null) {
            this.steam.load(tag, registries);
        }
    }
}
