package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.TakeOnly;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/**
 * Does what twenty {@link ElectrolyzerBlockEntity electrolyzers} do, for the same energy each time. Out of water it keeps both gases, because each has a side
 * of the roof for itself: oxygen over the gold on the left, deuterium over the steel on the right.
 */
public class ElectrolysisHallBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, TerminalOwner, Described {
    public static final int WATTS = 20 * ElectrolyzerBlockEntity.WATTS;
    /** In J, for one round: what the small one uses. */
    public static final int ROUND = ElectrolyzerBlockEntity.WATTS * ElectrolyzerBlockEntity.TICKS / 20;
    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;
    static final int INPUT = 0, SLOTS = 4;
    private static final int LOOK = 100, SECOND = 20, BUBBLING = 40, FADE = 40, STACKS = 4;
    /** Of the bath, in how many steps clients see it. */
    private static final int LEVELS = 16;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectrolyzingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTROLYZING.get());
    private final ElectrolyzingFluids fluidRecipes = new ElectrolyzingFluids();
    /** What it splits, then what comes out. */
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != INPUT || recipe(stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            ElectrolysisHallBlockEntity.this.changed = true;
            setChanged();
        }
    };
    private final RangedWrapper outputs = new RangedWrapper(this.items, INPUT + 1, SLOTS);
    private final TakeOnly outlet = new TakeOnly(this.items, INPUT + 1, SLOTS);
    private final IItemHandler hatch = new CombinedInvWrapper(new RangedWrapper(this.items, INPUT, INPUT + 1) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    }, this.outlet);
    public final SavedTank bath = new Tank(f -> this.fluidRecipes.get(this.level, f) != null);
    public final SavedTank oxygen = new Tank(f -> f.is(ModFluids.OXYGEN)), deuterium = new Tank(f -> f.is(ModFluids.DEUTERIUM));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.bath), oxygenOutlet = TankAccess.drainOnly(this.oxygen), deuteriumOutlet = TankAccess.drainOnly(this.deuterium);
    private final MultiblockWatch watch = new MultiblockWatch(ElectrolysisHallBlock.PATTERN, this::findHatches);
    /** Whether its slots and tanks have to be looked at again. */
    private boolean changed = true;
    private boolean whole, room;
    private int terminals;
    @Nullable
    private ElectrolyzingRecipe recipe;
    /** In J, for the round that it is at, and how much of that came in the last tick. */
    private double done, rate;
    private long lastWork = Long.MIN_VALUE / 2;
    /** What clients last heard of the bath. */
    private int shown;

    private final class Tank extends SavedTank {
        private Tank(Predicate<FluidStack> fluid) {
            super(ElectrolysisHallBlockEntity.this, CAPACITY, fluid);
        }

        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            ElectrolysisHallBlockEntity.this.changed = true;
        }
    }

    public ElectrolysisHallBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYSIS_HALL.get(), pos, state, new EnergyStore(WATTS / 10.0, WATTS / 20.0));
    }

    private Direction facing() {
        return getBlockState().getValue(ElectrolysisHallBlock.FACING);
    }

    private void findHatches() {
        this.terminals = 0;
        ServerLevel level = (ServerLevel) this.level;
        ElectrolysisHallBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), (long) LOOK * BUBBLING);
        boolean lit = getBlockState().getValue(ElectrolysisHallBlock.LIT);
        if (this.changed) {
            this.changed = false;
            this.recipe = findRecipe();
            this.room = this.recipe != null && hasRoom(this.recipe);
        }
        boolean wants = this.room;
        this.energy.setOpen(wants);
        if (time % SECOND == 0) {
            if (this.whole) {
                push(level);
            }
            int look = BuiltInRegistries.FLUID.getId(this.bath.getFluid().getFluid()) * (LEVELS + 1) + Math.ceilDiv(this.bath.getFluidAmount() * LEVELS, CAPACITY);
            if (look != this.shown) {
                this.shown = look;
                level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        if (!lit && (!wants || this.energy.energy() == 0)) {
            if (time % LOOK == 0) {
                this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
            }
            return;
        }
        this.whole = this.watch.whileRunning(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        if (this.whole && wants) {
            work(level);
        }
        boolean works = this.whole && wants && level.getGameTime() - this.lastWork < FADE;
        if (works != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(ElectrolysisHallBlock.LIT, works));
        }
        if (works && time % BUBBLING == 0) {
            level.playSound(null, this.worldPosition.relative(facing().getOpposite(), ElectrolysisHallBlock.TO_MIDDLE).above(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.8F, 0.8F);
        }
    }

    @Nullable
    private ElectrolyzingRecipe recipe(ItemStack stack) {
        return stack.isEmpty() || this.level == null ? null : this.recipes.getRecipeFor(new SingleRecipeInput(stack), this.level).map(RecipeHolder::value).orElse(null);
    }

    /** What lies in its slot goes first. */
    @Nullable
    private ElectrolyzingRecipe findRecipe() {
        ElectrolyzingRecipe forItem = recipe(this.items.getStackInSlot(INPUT));
        if (forItem != null) {
            return forItem;
        }
        ElectrolyzingRecipe forFluid = this.fluidRecipes.get(this.level, this.bath.getFluid());
        return forFluid != null && this.bath.getFluidAmount() >= forFluid.fluidInput().getAmount() ? forFluid : null;
    }

    /** For everything solid, or if it only makes gases, for some of one of them. A gas without room escapes. */
    private boolean hasRoom(ElectrolyzingRecipe recipe) {
        List<ItemStack> made = new ArrayList<>();
        made.add(recipe.getResultItem(this.level.registryAccess()));
        recipe.extras().forEach(extra -> made.add(extra.stack()));
        made.removeIf(ItemStack::isEmpty);
        if (made.isEmpty()) {
            return recipe.oxygen() > 0 && this.oxygen.getSpace() > 0 || recipe.fluidInput().is(Fluids.WATER) && this.deuterium.getSpace() > 0;
        }
        ItemStackHandler trial = new ItemStackHandler(this.outputs.getSlots());
        for (int slot = 0; slot < trial.getSlots(); slot++) {
            trial.setStackInSlot(slot, this.outputs.getStackInSlot(slot).copy());
        }
        return made.stream().allMatch(stack -> ItemHandlerHelper.insertItemStacked(trial, stack.copy(), false).isEmpty());
    }

    private void work(ServerLevel level) {
        double joules = this.energy.use(Math.min(WATTS / 20.0, ROUND - this.done));
        if (joules <= 0) {
            return;
        }
        this.rate = joules;
        this.lastWork = level.getGameTime();
        this.done += joules;
        setChanged();
        if (this.done >= ROUND - 0.5) {
            this.done = 0;
            finish(level, this.recipe);
        }
    }

    private void finish(ServerLevel level, ElectrolyzingRecipe recipe) {
        boolean water = recipe.fluidInput().is(Fluids.WATER);
        if (recipe.fluidInput().isEmpty()) {
            this.items.extractItem(INPUT, 1, false);
        } else {
            this.bath.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }
        ItemHandlerHelper.insertItemStacked(this.outputs, recipe.getResultItem(level.registryAccess()).copy(), false);
        for (ProcessingRecipe.Extra extra : recipe.extras()) {
            if (level.random.nextFloat() < extra.chance()) {
                ItemHandlerHelper.insertItemStacked(this.outputs, extra.stack().copy(), false);
            }
        }
        if (recipe.oxygen() > 0) {
            this.oxygen.fill(new FluidStack(ModFluids.OXYGEN, recipe.oxygen()), IFluidHandler.FluidAction.EXECUTE);
        }
        if (water) {
            this.deuterium.fill(new FluidStack(ModFluids.DEUTERIUM, ElectrolyzerBlockEntity.deuteriumIn(level)), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void push(ServerLevel level) {
        if (this.oxygen.isEmpty() && this.deuterium.isEmpty() && isEmpty(this.outputs)) {
            return;
        }
        ElectrolysisHallBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof ItemHatchBlockEntity hatch) {
                hatch.push(level, inventory -> ItemHatchBlockEntity.move(this.outputs, inventory, STACKS) > 0);
            } else if (pos.getY() > this.worldPosition.getY() && level.getBlockEntity(pos) instanceof FluidHatchBlockEntity hatch) {
                hatch.push(level, tankBehind(pos));
            }
        });
    }

    private static boolean isEmpty(IItemHandler items) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            if (!items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.electrolysis_hall.";
        if (this.recipe == null) {
            return Component.translatable(key + "empty");
        }
        if (!this.room) {
            return Component.translatable("message.rttc.kinetic.blocked");
        }
        if (this.terminals == 0) {
            return Component.translatable(key + "no_terminal");
        }
        return getBlockState().getValue(ElectrolysisHallBlock.LIT) ? Component.translatable(key + "running", Math.round(this.rate * 20 / 1000)) : Component.translatable(key + "no_power");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.bath).in(this.items, INPUT);
        for (int slot = INPUT + 1; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.done / ROUND).tank(this.oxygen).tank(this.deuterium);
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return WATTS / 20.0;
    }

    /** Liquids go in below. Above, the side of the roof decides. */
    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        if (!ElectrolysisHallBlock.PATTERN.isWall(this.worldPosition, facing(), hatch)) {
            return null;
        }
        BlockPos away = hatch.subtract(this.worldPosition);
        if (away.getY() == 0) {
            return this.inlet;
        }
        Direction left = facing().getClockWise(); // for someone looking at the front
        return away.getY() != ElectrolysisHallBlock.TO_ROOF ? null : away.getX() * left.getStepX() + away.getZ() * left.getStepZ() > 0 ? this.oxygenOutlet : this.deuteriumOutlet;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && ElectrolysisHallBlock.PATTERN.isWall(this.worldPosition, facing(), hatch) ? this.hatch : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putDouble("done", this.done);
        tag.put("bath", this.bath.writeToNBT(registries, new CompoundTag()));
        tag.put("oxygen", this.oxygen.writeToNBT(registries, new CompoundTag()));
        tag.put("deuterium", this.deuterium.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bath.readFromNBT(registries, tag.getCompound("bath"));
        if (tag.contains("items")) { // not what is sent to a client
            this.items.deserializeNBT(registries, tag.getCompound("items"));
            this.oxygen.readFromNBT(registries, tag.getCompound("oxygen"));
            this.deuterium.readFromNBT(registries, tag.getCompound("deuterium"));
            this.done = tag.getDouble("done");
            this.changed = true;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("bath", this.bath.writeToNBT(registries, new CompoundTag()));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
