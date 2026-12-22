package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.gear.BatteryItem;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Charges the item in one slot, and empties the battery in the other. */
public class AccumulatorBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, ElectricBlock.Ticking {
    /** In J: an hour of a lamp, or 14 minutes of a macerator. */
    public static final int CAPACITY = 500_000;
    /** How much goes in or out, in W. */
    public static final int WATTS = 2000;
    public static final int CHARGED = 0, EMPTIED = 1, SLOTS = 2;
    static final int DATA_ENERGY = 0, DATA_CHARGING = 1, DATA_EMPTYING = 2, DATA_SIZE = 3;
    /** The energy is sent in these, because menus send 16 bits. */
    static final int DATA_UNIT = 100;
    private static final int SHOW_INTERVAL = 10;
    private static final int[] TOP = {EMPTIED}, SIDES = {CHARGED}, BOTTOM = {CHARGED, EMPTIED};

    final EnergyStore energy = new EnergyStore(CAPACITY, WATTS / 20.0);
    public final StorePort port = new StorePort(this, ElectricPort.Role.STORAGE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_ENERGY -> (int) AccumulatorBlockEntity.this.energy.energy() / DATA_UNIT;
                case DATA_CHARGING -> isCharging() ? 1 : 0;
                default -> isEmptying() ? 1 : 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public AccumulatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACCUMULATOR.get(), pos, state);
    }

    @Override
    public void serverTick() {
        this.outlets.run();
        if (isCharging()) {
            this.energy.use(EnergyItem.charge(this.items.get(CHARGED), (int) this.energy.available()));
            this.level.blockEntityChanged(this.worldPosition);
        }
        if (isEmptying()) {
            this.energy.add(EnergyItem.drain(this.items.get(EMPTIED), (int) Math.min(this.energy.rate, this.energy.capacity - this.energy.energy())));
            this.level.blockEntityChanged(this.worldPosition);
        }
        if (this.level.getGameTime() % SHOW_INTERVAL == 0) {
            int charge = Mth.ceil(this.energy.energy() * AccumulatorBlock.FULL / CAPACITY);
            if (charge != getBlockState().getValue(AccumulatorBlock.CHARGE)) {
                this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(AccumulatorBlock.CHARGE, charge));
            }
        }
    }

    private boolean isCharging() {
        return this.energy.energy() >= 1 && EnergyItem.room(this.items.get(CHARGED)) > 0;
    }

    private boolean isEmptying() {
        return this.energy.energy() <= CAPACITY - 1 && EnergyItem.energy(this.items.get(EMPTIED)) > 0;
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
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new AccumulatorMenu(containerId, inventory, this, this.data);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return fits(slot, stack);
    }

    static boolean fits(int slot, ItemStack stack) {
        return slot == EMPTIED ? stack.getItem() instanceof BatteryItem : stack.getItem() instanceof EnergyItem;
    }

    /** Full batteries in at the top, things to charge at the sides, and what is done out at the bottom. */
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? TOP : side == Direction.DOWN ? BOTTOM : SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && (slot == EMPTIED ? EnergyItem.energy(stack) == 0 : EnergyItem.room(stack) == 0);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.energy.set(input.getOrDefault(ModDataComponents.ENERGY, 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.energy.energy() >= 1) {
            components.set(ModDataComponents.ENERGY, (int) this.energy.energy());
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("energy");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("energy", this.energy.energy());
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.set(tag.getDouble("energy"));
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }
}
