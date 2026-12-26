package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Works in steps of a second, see {@link ReactorCore}. Channels only cool with enough water. Steam that nobody takes blows off, so a full tank is never a danger:
 * what heats up a reactor is a bad layout, or no water. When it can't take any more heat it melts down.
 */
public class ReactorBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, HatchedMultiblock, ElectricBlock.Ticking, Reading.Source {
    /** Fresh rods wait in one slot and take the place of empty ones, which go into the other. Then the core. */
    public static final int FRESH = 0, EMPTIED = 1, CORE = 2, SLOTS = CORE + ReactorCore.SIZE;
    /** How much heat it can take, and from where on it sounds the alarm. */
    public static final int MAX_HEAT = 20_000, ALARM = MAX_HEAT * 7 / 10;
    private static final int WORKING_DEGREES = 300, MELTING_DEGREES = 2800;
    /** What it loses in a second in which nothing heats it up. */
    private static final int REST_COOLING = 100;
    /** In mB for each heat that is carried away. */
    public static final int WATER = 1, STEAM = 30;
    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;
    private static final int SECOND = 20, PUSH_INTERVAL = 10;
    /** For each block that it is wide. */
    private static final float BLAST = 1.8F;
    /** So many places of lava for each place that a row of the core has. */
    private static final int LAVA = 2;
    static final int DATA_HEAT = 0, DATA_WATER = 1, DATA_STATE = 2, DATA_STEAM = 3, DATA_SIZE = 4;
    /** Heat is sent in these, because menus send 16 bits. */
    static final int DATA_UNIT = 10;
    private static final int[] TOP = {FRESH}, OTHER = {FRESH, EMPTIED};

    public enum State { EMPTY, RUNNING, NO_WATER, STOPPED, INCOMPLETE }

    final FluidTank water = tank(f -> f.is(FluidTags.WATER)), steam = tank(f -> f.is(ModFluids.STEAM));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.steam);
    @Nullable
    private BlockCapabilityCache<IFluidHandler, Direction> above;
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private ReactorCore core = new ReactorCore(i -> ItemStack.EMPTY);
    private State state = State.EMPTY;
    private int heat;
    private final MultiblockSizes sizes = new MultiblockSizes(ReactorBlock.SIZES);
    /** Of the reactor that stood here last. */
    private int width = ReactorBlock.WIDTHS[0];
    private boolean coreChanged = true;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_HEAT -> ReactorBlockEntity.this.heat / DATA_UNIT;
                case DATA_WATER -> ReactorBlockEntity.this.water.getFluidAmount();
                case DATA_STEAM -> ReactorBlockEntity.this.steam.getFluidAmount();
                default -> ReactorBlockEntity.this.state.ordinal();
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public ReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR.get(), pos, state);
    }

    private FluidTank tank(Predicate<FluidStack> fluid) {
        return new SavedTank(this, CAPACITY, fluid);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + HashCommon.mix(this.worldPosition.asLong());
        if (this.steam.getFluidAmount() > 0 && Math.floorMod(time, PUSH_INTERVAL) == 0) {
            push(level);
        }
        if (Math.floorMod(time, SECOND) == 0) {
            second(level);
        }
    }

    private void second(ServerLevel level) {
        refuel();
        if (this.coreChanged) {
            this.coreChanged = false;
            this.core = readCore();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        if (this.core.heat() == 0 && this.heat == 0) {
            setState(level, State.EMPTY);
            return;
        }
        MultiblockPattern.Status status = measure();
        if (status == MultiblockPattern.Status.UNLOADED) {
            return;
        }
        int excess = 0;
        if (status != MultiblockPattern.Status.FORMED) {
            setState(level, State.INCOMPLETE);
        } else if (this.core.heat() == 0) {
            setState(level, State.EMPTY);
        } else if (level.hasNeighborSignal(this.worldPosition)) {
            setState(level, State.STOPPED);
        } else {
            boolean cooled = this.water.getFluidAmount() >= this.core.cooled() * WATER;
            setState(level, cooled ? State.RUNNING : State.NO_WATER);
            excess = cooled ? this.core.excess() : this.core.heat();
            if (cooled) {
                boil(level);
            }
            burnRods();
        }
        int before = signal();
        this.heat = Math.max(0, this.heat + (excess > 0 ? excess : -REST_COOLING));
        if (this.heat >= MAX_HEAT) {
            meltDown(level);
            return;
        }
        if (this.heat >= ALARM) {
            boolean high = level.getGameTime() / SECOND % 2 == 0;
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 4, high ? 1.2F : 0.8F);
        }
        level.blockEntityChanged(this.worldPosition);
        if (signal() != before) {
            level.updateNeighbourForOutputSignal(this.worldPosition, getBlockState().getBlock());
        }
    }

    /** Whether it is whole, and which size. What has no place in a smaller one falls out. */
    MultiblockPattern.Status measure() {
        Direction facing = getBlockState().getValue(ReactorBlock.FACING);
        MultiblockPattern.Status status = this.sizes.look(this.level, this.worldPosition, facing);
        int width = ReactorBlock.WIDTHS[this.sizes.current()];
        if (width != this.width) {
            this.width = width;
            for (int place = 0; place < ReactorCore.SIZE; place++) {
                if (!ReactorCore.has(width, place)) {
                    Block.popResourceFromFace(this.level, this.worldPosition, facing, removeItemNoUpdate(CORE + place));
                }
            }
            setChanged();
        }
        return status;
    }

    private ReactorCore readCore() {
        return new ReactorCore(i -> this.items.get(CORE + i));
    }

    private void setState(ServerLevel level, State state) {
        this.state = state;
        boolean lit = state == State.RUNNING || state == State.NO_WATER;
        if (getBlockState().getValue(ReactorBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(ReactorBlock.LIT, lit));
        }
    }

    /** Fresh rods for empty ones, as long as there are some, and room for the empty ones. */
    private void refuel() {
        for (int slot = CORE; slot < SLOTS && !this.items.get(FRESH).isEmpty(); slot++) {
            ItemStack emptied = this.items.get(EMPTIED);
            if (this.items.get(slot).is(ModItems.EMPTY_FUEL_ROD) && emptied.getCount() < ModItems.EMPTY_FUEL_ROD.get().getDefaultMaxStackSize()) {
                this.items.set(EMPTIED, ModItems.EMPTY_FUEL_ROD.toStack(emptied.getCount() + 1));
                setItem(slot, this.items.get(FRESH).split(1));
            }
        }
    }

    private void burnRods() {
        for (int slot = CORE; slot < SLOTS; slot++) {
            ItemStack rod = this.items.get(slot);
            if (rod.is(ModItems.FUEL_ROD)) {
                ItemStack rest = FuelRodItem.burn(rod);
                if (rest != rod) {
                    setItem(slot, rest);
                }
            }
        }
    }

    private void boil(ServerLevel level) {
        this.water.drain(this.core.cooled() * WATER, IFluidHandler.FluidAction.EXECUTE);
        int made = this.core.cooled() * STEAM;
        if (this.steam.fill(new FluidStack(ModFluids.STEAM, made), IFluidHandler.FluidAction.EXECUTE) < made) {
            Vec3 hatch = Vec3.atCenterOf(ReactorBlock.steamHatch(getBlockState(), this.worldPosition, this.width));
            level.sendParticles(ParticleTypes.CLOUD, hatch.x, hatch.y + 0.8, hatch.z, 12, 0.3, 0.2, 0.3, 0.05);
        }
    }

    private void push(ServerLevel level) {
        BlockPos outlet = ReactorBlock.steamHatch(getBlockState(), this.worldPosition, this.width).above();
        if (this.above == null || !this.above.pos().equals(outlet)) {
            this.above = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, outlet, Direction.DOWN, () -> !isRemoved(), () -> {});
        }
        IFluidHandler above = this.above.getCapability();
        if (above != null && this.state != State.INCOMPLETE) {
            this.steam.drain(above.fill(this.steam.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Nothing of it is left, the larger it was the less of what stood around it, and some of the core runs down into the crater. */
    private void meltDown(ServerLevel level) {
        BlockPos middle = ReactorBlock.middle(getBlockState(), this.worldPosition, this.width);
        float blast = BLAST * this.width;
        int around = this.width / 2 + 1;
        boolean breaks = ServerSettings.BLASTS_BREAK_BLOCKS.get();
        clearContent();
        level.removeBlock(this.worldPosition, false);
        level.explode(null, middle.getX() + 0.5, middle.getY() + 0.5, middle.getZ() + 0.5, blast, breaks, breaks ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
        for (int i = 0; breaks && i < LAVA * this.width; i++) {
            BlockPos.MutableBlockPos pos = middle.offset(level.random.nextIntBetweenInclusive(-around, around), 0, level.random.nextIntBetweenInclusive(-around, around)).mutable();
            while (level.isEmptyBlock(pos.below()) && pos.getY() > middle.getY() - blast * 2 && !level.isOutsideBuildHeight(pos.below())) {
                pos.move(Direction.DOWN);
            }
            if (level.isEmptyBlock(pos)) {
                Digging.place(level, pos, Blocks.LAVA.defaultBlockState());
            }
        }
    }

    /** How many places a row of its core has, and how many blocks wide it is. */
    public int width() {
        return this.width;
    }

    /** Of the core, in °C, from water that just boils under pressure to where it melts. */
    public static int degrees(int heat) {
        return WORKING_DEGREES + (int) ((long) (MELTING_DEGREES - WORKING_DEGREES) * heat / MAX_HEAT);
    }

    int heat() {
        return this.heat;
    }

    State state() {
        return this.state;
    }

    /** For comparators: the alarm begins at 10. */
    @Override
    public Reading reading() {
        return new Reading(this.heat / (double) MAX_HEAT, Component.translatable("message.rttc.gauge.core", degrees(this.heat), degrees(MAX_HEAT)));
    }

    int signal() {
        return this.heat == 0 ? 0 : 1 + this.heat * 14 / MAX_HEAT;
    }

    /** For the renderer. */
    public ReactorCore core() {
        return this.core;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(ReactorBlock.waterHatch(getBlockState(), this.worldPosition, this.width)) ? this.inlet
                : hatch.equals(ReactorBlock.steamHatch(getBlockState(), this.worldPosition, this.width)) ? this.outlet : null;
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
        this.coreChanged = true;
    }

    @Override
    public void setChanged() { // comes after every change by a player or a pipe
        super.setChanged();
        this.coreChanged = true;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ReactorMenu(containerId, inventory, this, this.data, this.width);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == FRESH ? stack.is(ModItems.FUEL_ROD) : slot != EMPTIED && ReactorCore.has(this.width, slot - CORE) && ReactorCore.fits(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? TOP : OTHER;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return slot == FRESH && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == EMPTIED;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("steam", this.steam.writeToNBT(registries, new CompoundTag()));
        tag.putInt("heat", this.heat);
        tag.putInt("width", this.width);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.steam.readFromNBT(registries, tag.getCompound("steam"));
        this.heat = tag.getInt("heat");
        this.sizes.setCurrent(tag.getInt("width") / 2 - 1);
        this.width = ReactorBlock.WIDTHS[this.sizes.current()];
        this.core = readCore();
        this.coreChanged = true;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("width", this.width);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
