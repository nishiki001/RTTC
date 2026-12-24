package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Fills or empties every cart of a train as soon as one of them stands under it. It needs no power, like a hopper. */
public class LoadingStationBlockEntity extends BlockEntity implements ElectricBlock.Ticking, HatchedMultiblock, Panelled, Described {
    public static final int CAPACITY = 64 * FluidType.BUCKET_VOLUME, SLOTS = 9;
    private static final int INTERVAL = 10;
    /** What it moves each time: 8 buckets and 8 stacks a second. */
    static final int FLUID = 4 * FluidType.BUCKET_VOLUME, STACKS = 4;
    /** While nobody around takes what it has unloaded, it asks again only after this many ticks. */
    private static final int REST = 40;
    /** Slower than this is standing. */
    private static final double STANDS = 0.01;
    private static final int ARM_TICKS = 12;

    public final FluidTank tank = new SavedTank(this, CAPACITY, f -> true);
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Pictures of what it takes, from trains or from its hatches. A full bucket or tank stands for its liquid. Empty for everything. */
    public final ItemStackHandler wanted = new ItemStackHandler(SLOTS) {
        /** Without what is in a backpack. */
        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            super.setStackInSlot(slot, contained(stack).isEmpty() ? new ItemStack(stack.getItem()) : stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private boolean unloads, working;
    private int carts;
    private long nextPush;
    /** On the client: since when the arm goes up or down. */
    private long armSince = Long.MIN_VALUE / 2;

    public LoadingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOADING_STATION.get(), pos, state);
    }

    private Direction facing() {
        return getBlockState().getValue(LoadingStationBlock.FACING);
    }

    void setUnloads(boolean unloads) {
        this.unloads = unloads;
        this.nextPush = 0;
        setChanged();
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if ((level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        List<AbstractMinecart> train = standing(level);
        boolean pushes = this.unloads && level.getGameTime() >= this.nextPush && !isEmpty();
        boolean whole = (pushes || !train.isEmpty()) && LoadingStationBlock.PATTERN.status(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        this.carts = whole ? train.size() : 0;
        boolean moved = whole && !train.isEmpty() && (this.unloads ? unload(train) : load(train));
        if (whole && pushes && !push(level)) {
            this.nextPush = level.getGameTime() + REST;
        }
        if (moved != this.working) {
            this.working = moved;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            level.playSound(null, this.worldPosition.above(2), moved ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.4F, 0.8F);
        }
    }

    /** The carts of the train under it, or a single one, or none while they roll. */
    private List<AbstractMinecart> standing(ServerLevel level) {
        BlockPos rails = this.worldPosition.relative(facing().getOpposite(), LoadingStationBlock.TO_RAILS);
        List<AbstractMinecart> here = level.getEntitiesOfClass(AbstractMinecart.class, new AABB(rails));
        if (here.isEmpty()) {
            return here;
        }
        List<AbstractMinecart> train = Trains.trainOf(here.getFirst());
        List<AbstractMinecart> carts = train.isEmpty() ? here : train;
        return carts.stream().allMatch(cart -> cart.getDeltaMovement().horizontalDistance() < STANDS) ? carts : List.of();
    }

    private boolean isWanted(ItemStack stack) {
        return isWanted(picture -> stack.is(picture.getItem()));
    }

    private boolean isWanted(FluidStack fluid) {
        return isWanted(picture -> FluidStack.isSameFluidSameComponents(contained(picture), fluid));
    }

    /** Gases have no bucket, but fit into a tank. */
    private static FluidStack contained(ItemStack stack) {
        return stack.has(ModDataComponents.FLUID) ? stack.get(ModDataComponents.FLUID).copy() : FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
    }

    private boolean isWanted(Predicate<ItemStack> like) {
        boolean all = true;
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack picture = this.wanted.getStackInSlot(slot);
            if (!picture.isEmpty()) {
                if (like.test(picture)) {
                    return true;
                }
                all = false;
            }
        }
        return all;
    }

    private boolean isEmpty() {
        if (!this.tank.isEmpty()) {
            return false;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!this.items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Also gives a locomotive its fuel and water. */
    private boolean load(List<AbstractMinecart> train) {
        int fluid = FLUID, stacks = STACKS;
        for (AbstractMinecart cart : train) {
            IFluidHandler tank = fluid > 0 && !this.tank.isEmpty() && isWanted(this.tank.getFluid()) ? cart.getCapability(Capabilities.FluidHandler.ENTITY, null) : null;
            if (tank != null) {
                fluid -= TankAccess.move(this.tank, tank, fluid, false);
            }
            IItemHandler items = stacks > 0 ? cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null) : null;
            if (items != null) {
                stacks -= ItemHatchBlockEntity.move(this.items, items, stacks, this::isWanted);
            }
        }
        return fluid < FLUID || stacks < STACKS;
    }

    /** A locomotive keeps what it burns. */
    private boolean unload(List<AbstractMinecart> train) {
        int fluid = FLUID, stacks = STACKS;
        for (AbstractMinecart cart : train) {
            if (cart instanceof Locomotive) {
                continue;
            }
            IFluidHandler tank = fluid > 0 ? cart.getCapability(Capabilities.FluidHandler.ENTITY, null) : null;
            if (tank != null && isWanted(tank.drain(fluid, IFluidHandler.FluidAction.SIMULATE))) {
                fluid -= TankAccess.move(tank, this.tank, fluid, false);
            }
            IItemHandler items = stacks > 0 ? cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null) : null;
            if (items != null) {
                stacks -= ItemHatchBlockEntity.move(items, this.items, stacks, this::isWanted);
            }
        }
        return fluid < FLUID || stacks < STACKS;
    }

    /** Into the pipes, tanks and chests around its hatches. */
    private boolean push(ServerLevel level) {
        boolean[] taken = {false};
        forEachHatch((pos, part) -> {
            BlockEntity hatch = level.getBlockEntity(pos);
            if (hatch instanceof FluidHatchBlockEntity fluids && !this.tank.isEmpty()) {
                taken[0] |= fluids.push(level, this.tank);
            } else if (hatch instanceof ItemHatchBlockEntity items) {
                taken[0] |= items.push(level, inventory -> ItemHatchBlockEntity.move(this.items, inventory, STACKS) > 0);
            }
        });
        return taken[0];
    }

    private void forEachHatch(BiConsumer<BlockPos, MultiblockPattern.Part> action) {
        LoadingStationBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (part.optional()) {
                action.accept(pos, part);
            }
        });
    }

    @Override
    public Component describe() {
        String key = "message.rttc.loading_station." + (this.unloads ? "unloading" : "loading");
        return this.carts == 0 ? Component.translatable(key + ".waiting") : Component.translatable(this.working ? key : key + ".done", this.carts);
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank);
        for (int slot = 0; slot < SLOTS; slot++) {
            panel.in(this.items, slot);
        }
        panel.pictures(this.wanted, Component.translatable("gui.rttc.loading_station.wanted"));
        panel.button(() -> Component.translatable("gui.rttc.loading_station." + (this.unloads ? "unload" : "load")), player -> setUnloads(!this.unloads));
    }

    private boolean isHatch(BlockPos pos) {
        return pos.getY() == this.worldPosition.getY() && LoadingStationBlock.PATTERN.isWall(this.worldPosition, facing(), pos);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.fluidAccess : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.itemAccess : null;
    }

    /** How far the arm is down, from 0 to 1. */
    public float arm(float partialTick) {
        float done = Mth.clamp((this.level.getGameTime() - this.armSince + partialTick) / ARM_TICKS, 0, 1);
        return this.working ? done : 1 - done;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.put("items", this.items.serializeNBT(registries));
        tag.put("wanted", this.wanted.serializeNBT(registries));
        tag.putBoolean("unloads", this.unloads);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("working")) { // sent to a client
            boolean works = tag.getBoolean("working");
            if (works != this.working && this.level != null) {
                this.armSince = this.level.getGameTime();
            }
            this.working = works;
            return;
        }
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        if (tag.contains("items")) {
            this.items.deserializeNBT(registries, tag.getCompound("items"));
        }
        if (tag.contains("wanted")) {
            this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        }
        this.unloads = tag.getBoolean("unloads");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("working", this.working);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Only in while it loads, or what it has just unloaded could come back; out at any time. */
    private final IFluidHandler fluidAccess = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int slot) {
            return LoadingStationBlockEntity.this.tank.getFluid();
        }

        @Override
        public int getTankCapacity(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int slot, FluidStack stack) {
            return !LoadingStationBlockEntity.this.unloads && isWanted(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return LoadingStationBlockEntity.this.unloads || !isWanted(resource) ? 0 : LoadingStationBlockEntity.this.tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return LoadingStationBlockEntity.this.tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return LoadingStationBlockEntity.this.tank.drain(maxDrain, action);
        }
    };
    private final IItemHandler itemAccess = new IItemHandler() {
        @Override
        public int getSlots() {
            return SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return LoadingStationBlockEntity.this.items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return LoadingStationBlockEntity.this.unloads || !isWanted(stack) ? stack : LoadingStationBlockEntity.this.items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return LoadingStationBlockEntity.this.items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return LoadingStationBlockEntity.this.items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !LoadingStationBlockEntity.this.unloads && isWanted(stack);
        }
    };
}
