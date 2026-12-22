package io.github.nishiki001.rttc.content.stoneage;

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
public class BloomeryBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int ORE = 0, FUEL = 1, OUTPUT = 2, SLOTS = 3;
    public static final int DATA_FUEL = 0, DATA_PROGRESS = 1, DATA_LIT = 2, DATA_COUNT = 3;
    public static final int TICKS_PER_ORE = 300; // 15 s
    public static final int TICKS_PER_CHARCOAL = TICKS_PER_ORE;
    /** The fuel bar holds this many charcoal. */
    public static final int MAX_CHARCOAL = 16;
    public static final int MAX_FUEL = MAX_CHARCOAL * TICKS_PER_CHARCOAL;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int fuel; // in ticks
    private int progress;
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
        ItemStack charcoal = be.items.get(FUEL);
        if (charcoal.is(ModTags.BLOOMERY_FUEL) && be.fuel + TICKS_PER_CHARCOAL <= MAX_FUEL) {
            charcoal.shrink(1);
            be.fuel += TICKS_PER_CHARCOAL;
            be.setChanged();
        }
        if (!be.isLit()) {
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            BloomeryShape.Check shape = be.checkShape();
            if (shape.loaded() && !shape.complete()) { // a wall was broken
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.0F);
                be.setLit(false);
                return;
            }
        }
        if (problem(be.items.get(ORE), be.fuel, be.items.get(OUTPUT), false) != null) {
            be.setLit(false); // out of ore or fuel, or the output is full
            return;
        }
        be.fuel--;
        if (++be.progress >= TICKS_PER_ORE) {
            be.progress = 0;
            be.items.get(ORE).shrink(1);
            ItemStack output = be.items.get(OUTPUT);
            if (output.isEmpty()) {
                be.items.set(OUTPUT, new ItemStack(Items.IRON_INGOT));
            } else {
                output.grow(1);
            }
            be.setChanged();
        }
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

    public boolean canLight() {
        return problem(this.items.get(ORE), this.fuel, this.items.get(OUTPUT), isLit()) == null && checkShape().complete();
    }

    public BloomeryShape.Check checkShape() {
        return BloomeryShape.check(this.level, this.worldPosition, facing());
    }

    private Direction facing() {
        return getBlockState().getValue(BloomeryBlock.FACING);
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

    // hoppers work like on a furnace: ore from above, charcoal from the sides, iron out below
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case ORE -> stack.is(ModTags.BLOOMERY_ORES);
            case FUEL -> stack.is(ModTags.BLOOMERY_FUEL);
            default -> false;
        };
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[] {side == Direction.UP ? ORE : side == Direction.DOWN ? OUTPUT : FUEL};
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
