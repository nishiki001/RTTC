package io.github.nishiki001.rttc.kinetic;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** One input, one output and the work between them, for every {@link ProcessorBlock}. A machine only adds its recipes and numbers. */
public abstract class ProcessorBlockEntity<R extends ProcessingRecipe> extends BlockEntity implements KineticMachine, WorldlyContainer {
    public static final int INPUT = 0, OUTPUT = 1;
    private static final int[] SLOTS = {INPUT, OUTPUT};
    private static final int EJECT_INTERVAL = 8; // like a hopper

    private final int power, ticks, minSpeed;
    private final SoundEvent sound;
    private final RecipeManager.CachedCheck<SingleRecipeInput, R> recipes;
    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private int progress;
    private int ejectIn;
    private long lastTick;
    private boolean tooSlow;
    /** The result of the item being worked on; empty if there is no recipe, null if it must be looked up. */
    @Nullable
    private ItemStack result;
    private int needed = 1; // of the input, for that result
    @Nullable
    private RecipeManager foundIn;
    @Nullable
    private BlockCapabilityCache<IItemHandler, Direction> front;

    /** For machines that work at any speed. */
    protected ProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, SoundEvent sound) {
        this(type, pos, state, recipes, power, ticks, 1, sound);
    }

    /** power in Nm; ticks for one result at 1 rad/s; minSpeed in rad/s, below which it does nothing. */
    protected ProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, int minSpeed,
            SoundEvent sound) {
        super(type, pos, state);
        this.recipes = RecipeManager.createCheck(recipes);
        this.power = power;
        this.ticks = ticks;
        this.minSpeed = minSpeed;
        this.sound = sound;
    }

    /** Always, because it always turns; unless it is too slow to work at all. */
    @Override
    public int demand() {
        return !this.tooSlow && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.power : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component problem() {
        if (this.tooSlow) {
            return Component.translatable("message.rttc.kinetic.too_slow", this.minSpeed);
        }
        return this.items.get(OUTPUT).isEmpty() || hasRoom() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    void serverTick() {
        this.lastTick = this.level.getGameTime();
        if (!this.items.get(OUTPUT).isEmpty() && --this.ejectIn <= 0) {
            this.ejectIn = EJECT_INTERVAL;
            eject((ServerLevel) this.level);
        }
        if (this.minSpeed > 1) {
            KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
            int speed = network == null ? 0 : network.sourceSpeed();
            this.tooSlow = speed > 0 && speed < this.minSpeed;
        }
        if (this.tooSlow || this.items.get(INPUT).isEmpty() || result().isEmpty() || this.items.get(INPUT).getCount() < this.needed || !hasRoom()) {
            return;
        }
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        if (speed > 0) {
            this.progress += speed;
            this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
            if (this.progress >= this.ticks) {
                finish((ServerLevel) this.level);
            }
        }
    }

    private ItemStack result() {
        if (this.result == null || this.foundIn != this.level.getRecipeManager()) { // a reload makes a new one
            this.foundIn = this.level.getRecipeManager();
            Optional<RecipeHolder<R>> recipe = find(this.items.get(INPUT));
            this.result = recipe.map(r -> r.value().getResultItem(this.level.registryAccess())).orElse(ItemStack.EMPTY);
            this.needed = recipe.map(r -> r.value().inputCount()).orElse(1);
        }
        return this.result;
    }

    private Optional<RecipeHolder<R>> find(ItemStack stack) {
        return stack.isEmpty() || this.level == null ? Optional.empty() : this.recipes.getRecipeFor(new SingleRecipeInput(stack), this.level);
    }

    private boolean hasRoom() {
        ItemStack output = this.items.get(OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        ItemStack next = result();
        return next.isEmpty() || (ItemStack.isSameItemSameComponents(output, next) && output.getCount() + next.getCount() <= output.getMaxStackSize());
    }

    private void finish(ServerLevel level) {
        ItemStack input = this.items.get(INPUT), output = this.items.get(OUTPUT), made = result().copy();
        Vec3 top = Vec3.atBottomCenterOf(this.worldPosition.above());
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, input.copyWithCount(1)), top.x, top.y + 0.1, top.z, 8, 0.2, 0.05, 0.2, 0.05);
        level.playSound(null, this.worldPosition, this.sound, SoundSource.BLOCKS, 0.5F, 1.0F);
        this.progress = 0;
        input.shrink(this.needed);
        if (output.isEmpty()) {
            this.items.set(OUTPUT, made);
        } else {
            output.grow(made.getCount());
        }
        setChanged();
    }

    /** Into the inventory in front, or out into the open. */
    private void eject(ServerLevel level) {
        Direction facing = getBlockState().getValue(ProcessorBlock.FACING);
        BlockPos target = this.worldPosition.relative(facing);
        if (KineticNetworks.loadedChunk(level, target) == null) {
            return;
        }
        if (this.front == null || this.front.context() != facing.getOpposite()) {
            this.front = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, level, target, facing.getOpposite(), () -> !isRemoved(), () -> {});
        }
        ItemStack output = this.items.get(OUTPUT);
        IItemHandler inventory = this.front.getCapability();
        if (inventory != null) {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(inventory, output.copy(), false);
            if (rest.getCount() != output.getCount()) {
                this.items.set(OUTPUT, rest);
                setChanged();
            }
        } else if (!level.getBlockState(target).isFaceSturdy(level, target, facing.getOpposite())) {
            this.items.set(OUTPUT, ItemStack.EMPTY);
            DefaultDispenseItemBehavior.spawnItem(level, output, 2, facing, Vec3.atCenterOf(this.worldPosition).relative(facing, 0.7));
            setChanged();
        }
    }

    /** Whether there is a recipe for it. */
    public boolean accepts(ItemStack stack) {
        return find(stack).isPresent();
    }

    /** Puts in what fits and returns the rest. */
    public ItemStack insert(ItemStack stack) {
        ItemStack input = this.items.get(INPUT);
        if (!input.isEmpty() && !ItemStack.isSameItemSameComponents(input, stack)) {
            return stack;
        }
        int moved = Math.min(stack.getCount(), stack.getMaxStackSize() - input.getCount());
        if (moved <= 0) {
            return stack;
        }
        setItem(INPUT, stack.copyWithCount(input.getCount() + moved));
        return stack.copyWithCount(stack.getCount() - moved);
    }

    private void inputChanged() {
        this.result = null;
        if (this.items.get(INPUT).isEmpty()) {
            this.progress = 0;
        }
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            changed(slot);
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = ContainerHelper.takeItem(this.items, slot);
        if (slot == INPUT) {
            inputChanged();
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == INPUT && !ItemStack.isSameItemSameComponents(stack, this.items.get(INPUT))) {
            this.progress = 0;
        }
        this.items.set(slot, stack);
        changed(slot);
    }

    private void changed(int slot) {
        if (slot == INPUT) {
            inputChanged();
        }
        setChanged();
    }

    @Override
    public void clearContent() {
        this.items.clear();
        inputChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == INPUT && accepts(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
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
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.progress = tag.getInt("progress");
        this.result = null;
    }
}
