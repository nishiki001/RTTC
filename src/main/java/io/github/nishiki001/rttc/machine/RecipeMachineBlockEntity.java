package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** One input, one output or more, and the work between them, for every machine that turns one item into another. What drives it is up to the machine. */
public abstract class RecipeMachineBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int INPUT = 0, OUTPUT = 1;
    private final int[] slots;

    /** What comes out, what else may come out, and how many items it takes. */
    protected record Made(ItemStack result, int needed, List<ProcessingRecipe.Extra> extras) {
        static final Made NOTHING = new Made(ItemStack.EMPTY, 1);

        /** Public, so that machines in other packages can make one. */
        public Made {}

        public Made(ItemStack result, int needed) {
            this(result, needed, List.of());
        }
    }

    private final double work;
    private final SoundEvent sound;
    private final NonNullList<ItemStack> items;
    private double progress;
    /** From the input being worked on; null if it must be looked up. */
    @Nullable
    private Made made;
    private boolean usingOther;
    @Nullable
    private RecipeManager foundIn;

    /** work is what one result takes, in whatever {@link #advance} counts. */
    protected RecipeMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, double work, SoundEvent sound) {
        this(type, pos, state, work, 1, sound);
    }

    /** outputs is how many different things a recipe can give. */
    protected RecipeMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, double work, int outputs, SoundEvent sound) {
        super(type, pos, state);
        this.items = NonNullList.withSize(OUTPUT + outputs, ItemStack.EMPTY);
        this.slots = IntStream.range(0, OUTPUT + outputs).toArray();
        this.work = work;
        this.sound = sound;
    }

    /** What it makes from this, if anything. Only asked when the input or the recipes have changed. */
    protected abstract Optional<Made> find(ItemStack stack);

    protected final <R extends Recipe<SingleRecipeInput>> Optional<Made> find(RecipeManager.CachedCheck<SingleRecipeInput, R> recipes, ItemStack stack) {
        return stack.isEmpty() || this.level == null ? Optional.empty() : recipes.getRecipeFor(new SingleRecipeInput(stack), this.level)
                .map(r -> new Made(r.value().getResultItem(this.level.registryAccess()), r.value() instanceof ProcessingRecipe p ? p.inputCount() : 1,
                        r.value() instanceof ProcessingRecipe p ? p.extras() : List.of()));
    }

    /** Another input than the slot, used only when the slot has no recipe. */
    protected Optional<Made> findOther() {
        return Optional.empty();
    }

    /** Takes the other input when a recipe from {@link #findOther} finishes. */
    protected void takeOther() {}

    /** To be called when the other input has changed. If there is no longer enough of it, the work on it is lost. */
    protected final void otherInputChanged() {
        if ((this.usingOther || this.items.get(INPUT).isEmpty()) && findOther().isEmpty()) {
            this.progress = 0;
        }
        this.made = null;
    }

    private Made made() {
        if (this.made == null || this.foundIn != this.level.getRecipeManager()) { // a reload makes a new one
            this.foundIn = this.level.getRecipeManager();
            Optional<Made> fromSlot = find(this.items.get(INPUT));
            if (fromSlot.isPresent()) {
                this.usingOther = false;
                this.made = fromSlot.get();
            } else {
                Optional<Made> other = findOther();
                this.usingOther = other.isPresent();
                this.made = other.orElse(Made.NOTHING);
            }
        }
        return this.made;
    }

    /** Whether there is something to do and room for what comes out. */
    protected final boolean canWork() {
        Made made = made();
        if (made == Made.NOTHING) {
            return false;
        }
        boolean hasInput = this.usingOther || !this.items.get(INPUT).isEmpty() && this.items.get(INPUT).getCount() >= made.needed;
        return hasInput && hasRoom();
    }

    /** Only if {@link #canWork}. */
    protected final void advance(double work) {
        this.progress += work;
        this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        if (this.progress >= this.work) {
            finish((ServerLevel) this.level);
        }
    }

    /** From 0 to 1. */
    protected final double progress() {
        return this.progress / this.work;
    }

    /** For what the recipe gives. */
    protected boolean hasRoom() {
        if (!fits(OUTPUT, made().result)) {
            return false;
        }
        List<ProcessingRecipe.Extra> extras = made().extras;
        for (int i = 0; i < extras.size(); i++) {
            if (!fits(OUTPUT + 1 + i, extras.get(i).stack())) {
                return false;
            }
        }
        return true;
    }

    private boolean fits(int slot, ItemStack next) {
        ItemStack there = this.items.get(slot);
        return there.isEmpty() || next.isEmpty() || (ItemStack.isSameItemSameComponents(there, next) && there.getCount() + next.getCount() <= there.getMaxStackSize());
    }

    private void put(int slot, ItemStack made) {
        if (made.isEmpty()) {
            return;
        }
        ItemStack there = this.items.get(slot);
        if (there.isEmpty()) {
            this.items.set(slot, made.copy());
        } else {
            there.grow(made.getCount());
        }
    }

    /** Called when one item from the slot has been finished. */
    protected void finished(ServerLevel level, ItemStack input) {}

    private void finish(ServerLevel level) {
        Made made = made();
        boolean other = this.usingOther;
        ItemStack input = this.items.get(INPUT), done = other ? ItemStack.EMPTY : input.copyWithCount(1);
        if (!done.isEmpty()) {
            Vec3 top = Vec3.atBottomCenterOf(this.worldPosition.above());
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, done), top.x, top.y + 0.1, top.z, 8, 0.2, 0.05, 0.2, 0.05);
        }
        level.playSound(null, this.worldPosition, this.sound, SoundSource.BLOCKS, 0.5F, 1.0F);
        this.progress = Math.min(this.progress - this.work, this.work); // a fast one is done in the middle of a tick
        if (other) {
            takeOther();
        } else {
            input.shrink(made.needed);
            if (input.isEmpty()) {
                this.progress = 0;
                this.made = null;
            }
            finished(level, done);
        }
        put(OUTPUT, made.result);
        for (int i = 0; i < made.extras.size(); i++) {
            if (level.random.nextFloat() < made.extras.get(i).chance()) {
                put(OUTPUT + 1 + i, made.extras.get(i).stack());
            }
        }
        setChanged();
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
        this.made = null;
        if (!this.usingOther && this.items.get(INPUT).isEmpty()) {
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
        return this.slots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= OUTPUT;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putDouble("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.progress = tag.getDouble("progress");
        this.made = null;
        this.usingOther = false;
    }
}
