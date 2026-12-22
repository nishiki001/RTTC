package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.kinetic.Stokable;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModTags;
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
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The bloomery's inventory and fire. Charcoal from the fuel slot moves into the fuel bar whenever there is room. While lit,
 * each ore burns {@link #TICKS_PER_ORE} ticks of fuel and becomes an iron ingot.
 */
public class BloomeryBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, Stokable {
    public static final int ORE = 0, FUEL = 1, OUTPUT = 2, SLOTS = 3;
    private static final int[] INPUT_SLOTS = {ORE, FUEL}, OUTPUT_SLOTS = {OUTPUT};
    public static final int DATA_FUEL = 0, DATA_PROGRESS = 1, DATA_LIT = 2, DATA_COUNT = 3;
    public static final int TICKS_PER_ORE = 300; // 15 s
    public static final int TICKS_PER_CHARCOAL = TICKS_PER_ORE;
    /** The fuel bar holds this many charcoal. */
    public static final int MAX_CHARCOAL = 16;
    public static final int MAX_FUEL = MAX_CHARCOAL * TICKS_PER_CHARCOAL;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int fuel; // in ticks
    private int progress;
    private long lastTick;
    private float air; // from bellows, since the last tick
    private float extra; // work saved up from air, less than a tick's worth
    private final MultiblockWatch watch = new MultiblockWatch(BloomeryBlock.PATTERN);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_FUEL -> fuel;
                case DATA_PROGRESS -> progress;
                default -> isLit() ? 1 : 0;
            };
        }

        @Override
        public void set(int index, int value) {} // the server's values are never set through the menu

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public BloomeryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOOMERY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BloomeryBlockEntity be) {
        be.lastTick = level.getGameTime();
        ItemStack charcoal = be.items.get(FUEL);
        if (charcoal.is(ModTags.BLOOMERY_FUEL) && be.fuel + TICKS_PER_CHARCOAL <= MAX_FUEL) {
            charcoal.shrink(1);
            be.fuel += TICKS_PER_CHARCOAL;
            be.setChanged();
        }
        if (!be.isLit()) {
            return;
        }
        switch (be.watch.whileRunning(level, pos, state.getValue(BloomeryBlock.FACING))) {
            case UNLOADED -> {
                return; // wait
            }
            case INCOMPLETE -> { // a wall was broken
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.0F);
                be.setLit(false);
                return;
            }
            case FORMED -> {}
        }
        be.extra += be.air;
        be.air = 0;
        be.burn();
        if (be.extra >= 1) {
            be.extra--;
            be.burn();
        }
    }

    /** One tick's worth of work. Air makes it go faster, not cheaper. */
    private void burn() {
        if (problem(this.items.get(ORE), this.fuel, this.items.get(OUTPUT), false) != null) {
            setLit(false); // out of ore or fuel, or the output is full
            return;
        }
        this.fuel--;
        if (++this.progress >= TICKS_PER_ORE) {
            this.progress = 0;
            this.items.get(ORE).shrink(1);
            ItemStack output = this.items.get(OUTPUT);
            if (output.isEmpty()) {
                this.items.set(OUTPUT, new ItemStack(Items.IRON_INGOT));
            } else {
                output.grow(1);
            }
            setChanged();
        }
    }

    /** The bottom layer, all around. */
    @Override
    public boolean takesAirAt(BlockPos wall) {
        return BloomeryBlock.PATTERN.isWall(this.worldPosition, getBlockState().getValue(BloomeryBlock.FACING), wall)
                && wall.getY() == this.worldPosition.getY();
    }

    @Override
    public boolean isBurning() {
        return isLit() && this.level.getGameTime() - this.lastTick <= 1; // loaded, but may not tick
    }

    /** Twice as fast at most, however many bellows there are. */
    @Override
    public void blow(float strength) {
        this.air = Math.min(1, this.air + strength);
    }

    /** Why it can't be lit, as the end of a translation key, or null if it can. Also used by the screen. */
    @Nullable
    public static String problem(ItemStack ore, int fuel, ItemStack output, boolean lit) {
        if (lit) {
            return "already_lit";
        }
        if (!ore.is(ModTags.BLOOMERY_ORES)) {
            return "no_ore";
        }
        if (fuel <= 0) {
            return "no_fuel";
        }
        boolean room = output.isEmpty() || (output.is(Items.IRON_INGOT) && output.getCount() < output.getMaxStackSize());
        return room ? null : "take_ingots";
    }

    /** Whether there is something to burn. The shape is checked separately, see {@link #isFormed}. */
    public boolean canLight() {
        return problem(this.items.get(ORE), this.fuel, this.items.get(OUTPUT), isLit()) == null;
    }

    public boolean isFormed() {
        return this.watch.now(this.level, this.worldPosition, getBlockState().getValue(BloomeryBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    public boolean isLit() {
        return getBlockState().getValue(BloomeryBlock.LIT);
    }

    public void setLit(boolean lit) {
        if (this.level != null && isLit() != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(BloomeryBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (this.items.get(ORE).isEmpty()) {
            this.progress = 0; // otherwise a half-done ingot continues after refuelling
        }
        setChanged();
    }

    /** The charcoal still in the fuel bar; a started one is lost. The slots are dropped by the block. */
    public void dropFuel(Level level, BlockPos pos) {
        if (this.fuel >= TICKS_PER_CHARCOAL) {
            Block.popResource(level, pos, new ItemStack(Items.CHARCOAL, this.fuel / TICKS_PER_CHARCOAL));
        }
        this.fuel = 0;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.rttc.bloomery");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BloomeryMenu(containerId, inventory, this, this.data);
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
        return SLOTS;
    }

    /** What may be put in a slot, by hand or by machine. */
    public static boolean accepts(int slot, ItemStack stack) {
        return switch (slot) {
            case ORE -> stack.is(ModTags.BLOOMERY_ORES);
            case FUEL -> stack.is(ModTags.BLOOMERY_FUEL);
            default -> false;
        };
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(slot, stack);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.fuel = 0;
    }

    /** Only the mouth and the bottom can be reached, the tower covers the rest: ore and charcoal go in, iron comes out below. */
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == OUTPUT;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("burn", this.fuel);
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.fuel = tag.getInt("burn");
        this.progress = tag.getInt("progress");
    }
}
