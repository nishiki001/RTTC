package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.Locale;
import java.util.Optional;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** Bakes one item at a time, see {@link CokingRecipe}. It needs no fuel: the gas out of the coal burns. Creosote it has no room for burns too. */
public class CokeOvenBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, Described {
    public static final int INPUT = 0, OUTPUT = 1;
    public static final int TICKS = 600; // 30 s
    public static final int CAPACITY = 8 * FluidType.BUCKET_VOLUME;

    private final MultiblockWatch watch = new MultiblockWatch(CokeOvenBlock.PATTERN);
    private final RecipeManager.CachedCheck<SingleRecipeInput, CokingRecipe> recipes = RecipeManager.createCheck(ModRecipes.COKING.get());
    private int progress;

    public final FluidTank tank = new FluidTank(CAPACITY, f -> f.is(ModFluids.CREOSOTE.source)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler outlet = TankAccess.drainOnly(this.tank);

    /** From outside, things go into the input and come out of the output. */
    public final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && recipe(stack).isPresent();
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUTPUT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public CokeOvenBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COKE_OVEN.get(), pos, state);
    }

    private Optional<RecipeHolder<CokingRecipe>> recipe(ItemStack stack) {
        return stack.isEmpty() || this.level == null ? Optional.empty() : this.recipes.getRecipeFor(new SingleRecipeInput(stack), this.level);
    }

    void serverTick() {
        ItemStack input = this.items.getStackInSlot(INPUT);
        CokingRecipe recipe = input.isEmpty() ? null : recipe(input).map(RecipeHolder::value).orElse(null);
        boolean lit = recipe != null && hasRoom(recipe.result())
                && this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(CokeOvenBlock.FACING)) == MultiblockPattern.Status.FORMED;
        if (lit) {
            if (++this.progress >= TICKS) {
                this.progress = 0;
                ItemStack output = this.items.getStackInSlot(OUTPUT);
                ItemStack made = output.isEmpty() ? recipe.result().copy() : output.copyWithCount(output.getCount() + recipe.result().getCount());
                this.items.setStackInSlot(OUTPUT, made);
                this.items.setStackInSlot(INPUT, input.copyWithCount(input.getCount() - 1));
                this.tank.fill(new FluidStack(ModFluids.CREOSOTE.source, recipe.creosote()), IFluidHandler.FluidAction.EXECUTE);
            }
            this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        }
        if (getBlockState().getValue(CokeOvenBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(CokeOvenBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    private boolean hasRoom(ItemStack result) {
        ItemStack output = this.items.getStackInSlot(OUTPUT);
        return output.isEmpty() || ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(CokeOvenBlock.hatch(getBlockState(), this.worldPosition)) ? this.outlet : null;
    }

    @Override
    public Component describe() {
        ItemStack input = this.items.getStackInSlot(INPUT);
        String buckets = String.format(Locale.ROOT, "%.2f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME);
        return input.isEmpty() ? Component.translatable("message.rttc.coke_oven.empty", buckets, CAPACITY / FluidType.BUCKET_VOLUME)
                : Component.translatable("message.rttc.coke_oven.working", 100 * this.progress / TICKS, input.getCount(), input.getHoverName(), buckets,
                        CAPACITY / FluidType.BUCKET_VOLUME);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        this.tank.writeToNBT(registries, tag);
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        this.tank.readFromNBT(registries, tag);
        this.progress = tag.getInt("progress");
    }

    @Override
    public void panel(Panel panel) {
        panel.in(this.items, INPUT).progress(() -> (double) this.progress / TICKS).out(this.items, OUTPUT).tank(this.tank);
    }
}
