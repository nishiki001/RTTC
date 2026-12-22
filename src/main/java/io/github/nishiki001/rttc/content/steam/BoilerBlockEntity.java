package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.FillOnly;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps steam under pressure. The fire only burns while there is room for more, so a boiler whose steam nobody uses costs nothing.
 * It makes enough for two users at once; more of them drain it.
 */
public class BoilerBlockEntity extends BlockEntity {
    /** Steam is counted in ticks of one user. */
    public static final int FULL = 2000, READY = FULL / 2, STEAM_PER_TICK = 2;
    /** One tick of one user as a fluid, in mB. */
    public static final int MB = 5;
    /** Every so many ticks it pushes at most so much steam out of its top. */
    private static final int PUSH_INTERVAL = 10, PUSH = 200;
    /** The fire goes out when it is full and starts again when this much is missing. */
    private static final int REKINDLE = 400;
    public static final int BUCKETS = 4;
    /** A bucket lasts 2.5 minutes of fire. */
    private static final int WATER_INTERVAL = 30, WATER = 10;

    private int steam, burning, boiled;
    private boolean heating = true;
    private boolean pressure; // from READY until it is empty, for all users alike

    public final FluidTank tank = new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** For pipes. */
    public final IFluidHandler water = new FillOnly(this.tank);
    private final Neighbours<IFluidHandler> neighbours = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    /** Coal goes in and stays in. */
    public final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModTags.BOILER_FUEL) && stack.getBurnTime(RecipeType.SMELTING) > 0;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public BoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOILER.get(), pos, state);
    }

    /** The boiler at this place, or null, also if it is so far away that it stands still; never loads anything. */
    @Nullable
    public static BoilerBlockEntity at(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && level.shouldTickBlocksAt(pos)
                && chunk.getBlockEntity(pos) instanceof BoilerBlockEntity boiler ? boiler : null;
    }

    /** Whether it has steam to give. Once empty, it first has to build up pressure again, or too many users would only make it stutter. */
    public boolean hasPressure() {
        return this.pressure;
    }

    /** One tick's worth for one user. */
    public boolean takeSteam() {
        if (!this.pressure) {
            return false;
        }
        this.pressure = --this.steam > 0;
        this.level.blockEntityChanged(this.worldPosition);
        return true;
    }

    void serverTick() {
        if (this.steam >= FULL) {
            this.heating = false;
        } else if (this.steam <= FULL - REKINDLE) {
            this.heating = true;
        }
        boolean lit = this.heating && this.tank.getFluidAmount() >= WATER && (this.burning > 0 || refuel());
        if (lit) {
            this.burning--;
            this.steam = Math.min(FULL, this.steam + STEAM_PER_TICK);
            if (++this.boiled >= WATER_INTERVAL) {
                this.boiled = 0;
                this.tank.drain(WATER, IFluidHandler.FluidAction.EXECUTE);
            }
            this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        }
        this.pressure |= this.steam >= READY;
        if (this.pressure && Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), PUSH_INTERVAL) == 0) {
            push((ServerLevel) this.level);
        }
        if (getBlockState().getValue(BoilerBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(BoilerBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    /** Into what is on top of it: a pipe or a tank. */
    private void push(ServerLevel level) {
        IFluidHandler above = this.neighbours.at(level, Direction.UP);
        if (above != null) {
            FluidStack offered = new FluidStack(ModFluids.STEAM, Math.min(this.steam, PUSH) * MB);
            int used = Mth.positiveCeilDiv(above.fill(offered, IFluidHandler.FluidAction.EXECUTE), MB);
            if (used > 0) {
                this.steam -= used;
                this.pressure = this.steam > 0;
                level.blockEntityChanged(this.worldPosition);
            }
        }
    }

    private boolean refuel() {
        ItemStack coal = this.fuel.getStackInSlot(0);
        if (coal.isEmpty()) {
            return false;
        }
        this.burning = coal.getBurnTime(RecipeType.SMELTING);
        this.fuel.setStackInSlot(0, coal.copyWithCount(coal.getCount() - 1));
        return this.burning > 0;
    }

    Component status() {
        Object[] numbers = {100 * this.steam / FULL, String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS,
                this.fuel.getStackInSlot(0).getCount()};
        String key = this.tank.getFluidAmount() < WATER ? "no_water" : this.burning <= 0 && this.fuel.getStackInSlot(0).isEmpty() ? "no_fuel" : "status";
        return Component.translatable("message.rttc.boiler." + key, numbers);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("fuel", this.fuel.serializeNBT(registries));
        this.tank.writeToNBT(registries, tag);
        tag.putInt("steam", this.steam);
        tag.putInt("burning", this.burning);
        tag.putInt("boiled", this.boiled);
        tag.putBoolean("heating", this.heating);
        tag.putBoolean("pressure", this.pressure);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fuel.deserializeNBT(registries, tag.getCompound("fuel"));
        this.tank.readFromNBT(registries, tag);
        this.steam = tag.getInt("steam");
        this.burning = tag.getInt("burning");
        this.boiled = tag.getInt("boiled");
        this.heating = !tag.contains("heating") || tag.getBoolean("heating");
        this.pressure = this.steam >= READY || this.steam > 0 && tag.getBoolean("pressure");
    }
}
