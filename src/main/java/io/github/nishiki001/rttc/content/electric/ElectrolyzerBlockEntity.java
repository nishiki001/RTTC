package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricProcessorBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Splits things into what they are made of: metals that no fire gets out of them, and oxygen. */
public class ElectrolyzerBlockEntity extends ElectricProcessorBlockEntity implements Panelled, Described {
    public static final int WATTS = 2000, TICKS = 200;
    public static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME;
    private static final int INTERVAL = 20;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ElectrolyzingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ELECTROLYZING.get());
    final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.OXYGEN));
    public final IFluidHandler outlet = TankAccess.drainOnly(this.tank);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROLYZER.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.BREWING_STAND_BREW);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }

    @Override
    protected void finished(ServerLevel level, ItemStack input) {
        this.recipes.getRecipeFor(new SingleRecipeInput(input), level).ifPresent(recipe -> {
            int oxygen = recipe.value().oxygen();
            if (oxygen > 0) {
                this.tank.fill(new FluidStack(ModFluids.OXYGEN, oxygen), IFluidHandler.FluidAction.EXECUTE);
            }
        });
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
                .tank(this.tank)
                .machine(this, this::progress);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
    }
}
