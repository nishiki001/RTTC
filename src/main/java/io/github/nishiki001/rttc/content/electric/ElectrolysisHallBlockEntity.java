package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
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
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Does what twenty {@link ElectrolyzerBlockEntity electrolyzers} do, for the same energy each time. Out of water it keeps both gases, because each has a side
 * of the roof for itself: oxygen over the gold on the left, deuterium over the steel on the right.
 */
public class ElectrolysisHallBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 20 * ElectrolyzerBlockEntity.WATTS;
    /** In J, for one round: what the small one uses. */
    public static final int ROUND = ElectrolyzerBlockEntity.WATTS * ElectrolyzerBlockEntity.TICKS / 20;
    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;
    static final int INPUT = 0, SLOTS = 4;
    private static final int BUBBLING = 40;
    /** Of the bath, in how many steps clients see it. */
    private static final int LEVELS = 16;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectrolyzingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTROLYZING.get());
    private final ElectrolyzingFluids fluidRecipes = new ElectrolyzingFluids();
    public final SavedTank bath = new Tank(f -> this.fluidRecipes.get(this.level, f) != null);
    public final SavedTank oxygen = new Tank(f -> f.is(ModFluids.OXYGEN)), deuterium = new Tank(f -> f.is(ModFluids.DEUTERIUM));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.bath), oxygenOutlet = TankAccess.drainOnly(this.oxygen), deuteriumOutlet = TankAccess.drainOnly(this.deuterium);
    @Nullable
    private ElectrolyzingRecipe recipe;
    /** What clients last heard of the bath. */
    private int shown;

    private final class Tank extends SavedTank {
        private Tank(Predicate<FluidStack> fluid) {
            super(ElectrolysisHallBlockEntity.this, CAPACITY, fluid);
        }

        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            contentsChanged();
        }
    }

    public ElectrolysisHallBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYSIS_HALL.get(), pos, state, ElectrolysisHallBlock.PATTERN, WATTS, INPUT + 1, SLOTS - INPUT - 1);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return recipe(stack) != null;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        this.recipe = findRecipe();
        return this.recipe != null && hasRoom(this.recipe);
    }

    @Override
    protected double round() {
        return ROUND;
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            int look = BuiltInRegistries.FLUID.getId(this.bath.getFluid().getFluid()) * (LEVELS + 1) + Math.ceilDiv(this.bath.getFluidAmount() * LEVELS, CAPACITY);
            if (look != this.shown) {
                this.shown = look;
                level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % BUBBLING == 0) {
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

    @Override
    protected void finish(ServerLevel level) {
        ElectrolyzingRecipe recipe = this.recipe;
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

    @Override
    protected void push(ServerLevel level, BlockPos pos) {
        if (pos.getY() > this.worldPosition.getY() && level.getBlockEntity(pos) instanceof FluidHatchBlockEntity hatch) {
            hatch.push(level, tankBehind(pos));
        }
    }

    @Override
    public Component describe() {
        String key = "message.rttc.electrolysis_hall";
        return this.recipe == null ? Component.translatable(key + ".empty") : describeWork(key);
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

    /** Liquids go in below. Above, the side of the roof decides. */
    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        if (!isWall(hatch)) {
            return null;
        }
        BlockPos away = hatch.subtract(this.worldPosition);
        if (away.getY() == 0) {
            return this.inlet;
        }
        Direction left = facing().getClockWise(); // for someone looking at the front
        return away.getY() != ElectrolysisHallBlock.TO_ROOF ? null : away.getX() * left.getStepX() + away.getZ() * left.getStepZ() > 0 ? this.oxygenOutlet : this.deuteriumOutlet;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("bath", this.bath.writeToNBT(registries, new CompoundTag()));
        tag.put("oxygen", this.oxygen.writeToNBT(registries, new CompoundTag()));
        tag.put("deuterium", this.deuterium.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bath.readFromNBT(registries, tag.getCompound("bath"));
        if (tag.contains("items")) { // not what is sent to a client
            this.oxygen.readFromNBT(registries, tag.getCompound("oxygen"));
            this.deuterium.readFromNBT(registries, tag.getCompound("deuterium"));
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
