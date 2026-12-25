package io.github.nishiki001.rttc.content.leaching;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Sulphur and water become acid by themselves. Each raw ore takes some acid and some energy. */
public class LeachingPlantBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 20_000, TICKS = 20;
    /** In J, for one ore. */
    public static final int ROUND = WATTS * TICKS / SECOND;
    /** In mB, of water and of acid. */
    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;
    /** In mB: acid from one sulphur and as much water, and what one ore takes. */
    public static final int BATCH = 1000, DOSE = 250;
    static final int ORE = 0, SULPHUR = 1, OUT = 2, SLOTS = 5;
    private static final int BUBBLING = 40;
    /** In how many steps clients see the acid. */
    private static final int LEVELS = 16;
    /** Of the rake, in degrees a tick. */
    private static final float TURN = 1.5F;

    private final RecipeManager.CachedCheck<SingleRecipeInput, LeachingRecipe> recipes = RecipeManager.createCheck(ModRecipes.LEACHING.get());
    public final SavedTank water = new SavedTank(this, CAPACITY, fluid -> fluid.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            contentsChanged();
        }
    };
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water);
    private int acid;
    /** What clients last heard of it, and there, whether all of it stands. */
    private int shown;
    private boolean stands;
    /** On the client: where the rake is, and when it was there. */
    private float turned;
    private long seen;

    public LeachingPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LEACHING_PLANT.get(), pos, state, LeachingPlantBlock.PATTERN, WATTS, OUT, SLOTS - OUT);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        return slot == SULPHUR ? stack.is(ModItems.SULPHUR) : recipe(stack) != null;
    }

    @Nullable
    private LeachingRecipe recipe(ItemStack stack) {
        return stack.isEmpty() || this.level == null ? null : this.recipes.getRecipeFor(new SingleRecipeInput(stack), this.level).map(RecipeHolder::value).orElse(null);
    }

    int acid() {
        return this.acid;
    }

    /** On the client. */
    public boolean stands() {
        return this.stands;
    }

    /** From 0 to 1. */
    public float full() {
        return (float) this.acid / CAPACITY;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        int batches = Math.min(Math.min((CAPACITY - this.acid) / BATCH, this.water.getFluidAmount() / BATCH), this.items.getStackInSlot(SULPHUR).getCount());
        if (batches > 0) {
            this.acid += batches * BATCH;
            this.water.drain(batches * BATCH, IFluidHandler.FluidAction.EXECUTE);
            this.items.extractItem(SULPHUR, batches, false);
        }
        LeachingRecipe recipe = recipe(this.items.getStackInSlot(ORE));
        return recipe != null && this.acid >= DOSE && ItemHandlerHelper.insertItemStacked(this.outputs, result(level, recipe), true).isEmpty();
    }

    private static ItemStack result(ServerLevel level, LeachingRecipe recipe) {
        return recipe.getResultItem(level.registryAccess()).copy();
    }

    @Override
    protected double round() {
        return ROUND;
    }

    @Override
    protected void finish(ServerLevel level) {
        LeachingRecipe recipe = recipe(this.items.getStackInSlot(ORE));
        if (recipe != null) {
            this.acid -= DOSE;
            ItemHandlerHelper.insertItemStacked(this.outputs, result(level, recipe), false);
            this.items.extractItem(ORE, 1, false);
        }
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            int look = isWhole() ? Mth.ceil(full() * LEVELS) + 1 : 0;
            if (look != this.shown) {
                this.shown = look;
                show();
            }
        }
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % BUBBLING == 0) {
            level.playSound(null, this.worldPosition.relative(facing().getOpposite(), LeachingPlantBlock.TO_MIDDLE).above(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.8F, 0.6F);
        }
    }

    /** On the client: of the rake, in degrees. It stops where it is. */
    public float turned(float partialTick) {
        long now = this.level.getGameTime();
        if (isLit()) {
            this.turned = (this.turned + Math.min(now - this.seen, SECOND) * TURN) % 360;
        }
        this.seen = now;
        return this.turned + (isLit() ? partialTick * TURN : 0);
    }

    @Override
    public Component describe() {
        String key = "message.rttc.leaching_plant";
        if (this.items.getStackInSlot(ORE).isEmpty()) {
            return Component.translatable(key + ".empty");
        }
        return this.acid < DOSE ? Component.translatable(key + (this.water.getFluidAmount() < BATCH ? ".no_water" : ".no_sulphur")) : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        // plant oil is as yellow as the acid
        panel.tank(this.water).fluid(ModFluids.PLANT_OIL.source, this::full, () -> Component.translatable("gui.rttc.leaching_plant.acid", this.acid, CAPACITY)).in(this.items, ORE).in(this.items, SULPHUR);
        for (int slot = OUT; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.done / ROUND);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isWall(hatch) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.putInt("acid", this.acid);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.acid = Mth.clamp(tag.getInt("acid"), 0, CAPACITY);
        this.stands = tag.getBoolean("stands");
        if (tag.contains("water")) { // not what is sent to a client
            this.water.readFromNBT(registries, tag.getCompound("water"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("acid", this.acid);
        tag.putBoolean("stands", isWhole());
        return tag;
    }
}
