package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.electric.ElectricProcessorBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Splits items or liquids into what they are made of: metals that no fire gets out of them, and oxygen. Out of water it can keep the deuterium instead. Never
 * both, or two gases would get into the same pipe.
 */
public class ElectrolyzerBlockEntity extends ElectricProcessorBlockEntity implements Panelled, Described {
    public static final int WATTS = 2000, TICKS = 200, OUTPUTS = 2;
    public static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME;
    private static final int INTERVAL = 20;
    /** In mB out of a bucket of water. That of Mars really is about five times as rich. */
    public static final int DEUTERIUM = 20, DEUTERIUM_ON_MARS = 5 * DEUTERIUM;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectrolyzingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTROLYZING.get());
    final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.OXYGEN) || f.is(ModFluids.DEUTERIUM));
    final SavedTank liquid = new SavedTank(this, CAPACITY, this::acceptsFluid) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            otherInputChanged();
        }
    };
    public final IFluidHandler fluids = new Tanks();
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    @Nullable
    private Map<Fluid, ElectrolyzingRecipe> fluidRecipes;
    @Nullable
    private RecipeManager fluidRecipesIn;
    private boolean keepsDeuterium;

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER.get(), pos, state, Voltage.LOW, WATTS, TICKS, OUTPUTS, SoundEvents.BREWING_STAND_BREW);
    }

    private Map<Fluid, ElectrolyzingRecipe> fluidRecipes() {
        if (this.level == null) {
            return Map.of();
        }
        RecipeManager manager = this.level.getRecipeManager();
        if (this.fluidRecipes == null || this.fluidRecipesIn != manager) {
            Map<Fluid, ElectrolyzingRecipe> byFluid = new HashMap<>();
            for (RecipeHolder<ElectrolyzingRecipe> holder : manager.getAllRecipesFor(ModRecipes.ELECTROLYZING.get())) {
                FluidStack input = holder.value().fluidInput();
                if (!input.isEmpty()) {
                    byFluid.putIfAbsent(input.getFluid(), holder.value());
                }
            }
            this.fluidRecipes = byFluid;
            this.fluidRecipesIn = manager;
        }
        return this.fluidRecipes;
    }

    private boolean acceptsFluid(FluidStack stack) {
        return !stack.isEmpty() && fluidRecipes().containsKey(stack.getFluid());
    }

    @Nullable
    private ElectrolyzingRecipe fluidRecipe() {
        return this.liquid.isEmpty() ? null : fluidRecipes().get(this.liquid.getFluid().getFluid());
    }

    /** What it doesn't keep any more escapes. */
    void keepDeuterium(boolean deuterium) {
        this.keepsDeuterium = deuterium;
        this.tank.setFluid(FluidStack.EMPTY);
        setChanged();
    }

    @Override
    public IFluidHandler bucketTank() {
        return this.fluids;
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }

    @Override
    protected Optional<Made> findOther() {
        ElectrolyzingRecipe recipe = fluidRecipe();
        return recipe != null && this.liquid.getFluidAmount() >= recipe.fluidInput().getAmount() ? Optional.of(new Made(recipe.getResultItem(this.level.registryAccess()), 0, recipe.extras())) : Optional.empty();
    }

    @Override
    protected void takeOther() {
        ElectrolyzingRecipe recipe = fluidRecipe();
        if (recipe != null) {
            this.liquid.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
            addGas(recipe);
        }
    }

    @Override
    protected void finished(ServerLevel level, ItemStack input) {
        this.recipes.getRecipeFor(new SingleRecipeInput(input), level).ifPresent(recipe -> addGas(recipe.value()));
    }

    /** What has no room escapes. */
    private void addGas(ElectrolyzingRecipe recipe) {
        if (this.keepsDeuterium && recipe.fluidInput().is(Fluids.WATER)) {
            this.tank.fill(new FluidStack(ModFluids.DEUTERIUM, Planet.of(this.level) == Planet.MARS ? DEUTERIUM_ON_MARS : DEUTERIUM), IFluidHandler.FluidAction.EXECUTE);
        } else if (recipe.oxygen() > 0) {
            this.tank.fill(new FluidStack(ModFluids.OXYGEN, recipe.oxygen()), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    public void serverTick() {
        super.serverTick();
        if (!this.tank.isEmpty() && Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            this.tank.push((ServerLevel) this.level, this.tanks);
        }
    }

    @Override
    public Component describe() {
        return !isWorking() ? Component.translatable("gui.rttc.electric.idle", WATTS)
                : this.port.received() == 0 ? Component.translatable("gui.rttc.electric.no_power", WATTS)
                : Component.translatable("gui.rttc.electric.power", this.port.received(), WATTS, (int) Math.round(this.port.loss() * 100));
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.ENERGY, () -> (double) this.port.received() / WATTS, this::describe)
                .tank(this.liquid)
                .tank(this.tank)
                .machine(this, this::progress)
                .button(() -> Component.translatable("gui.rttc.electrolyzer." + (this.keepsDeuterium ? "deuterium" : "oxygen")), player -> keepDeuterium(!this.keepsDeuterium));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("deuterium", this.keepsDeuterium);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.put("liquid", this.liquid.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.keepsDeuterium = tag.getBoolean("deuterium");
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.liquid.readFromNBT(registries, tag.getCompound("liquid"));
    }

    /** Liquid goes in, gas comes out, on every side. */
    private final class Tanks implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int slot) {
            return slot == 0 ? ElectrolyzerBlockEntity.this.liquid.getFluid() : ElectrolyzerBlockEntity.this.tank.getFluid();
        }

        @Override
        public int getTankCapacity(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int slot, FluidStack stack) {
            return slot == 0 && ElectrolyzerBlockEntity.this.liquid.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return ElectrolyzerBlockEntity.this.liquid.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return ElectrolyzerBlockEntity.this.tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return ElectrolyzerBlockEntity.this.tank.drain(maxDrain, action);
        }
    }
}
