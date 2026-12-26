package io.github.nishiki001.rttc.content.geothermal;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Lowers its pipes one by one until they meet a heat exchanger. Then it works once a second, and only as much as somebody takes. */
public class GeothermalWellBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, EnergyHatchOwner, Described {
    private int energyHatches;
    /** In mB of steam a second, for each percent of heat: 1600 with lava on all sides, for one turbine. */
    public static final int STEAM = 8;
    /** Of its pump, in W, whatever it makes. */
    public static final int WATTS = 5000;
    private static final int LOWER_INTERVAL = 10, SECOND = 20, LOOK_INTERVAL = 100;
    private static final int WATER_CAPACITY = 4 * FluidType.BUCKET_VOLUME, STEAM_CAPACITY = 16 * FluidType.BUCKET_VOLUME;

    public final InputSlot pipes = new InputSlot(this, stack -> stack.is(ModItems.WELL_PIPE));
    final SavedTank water = new SavedTank(this, WATER_CAPACITY, f -> f.is(FluidTags.WATER));
    final SavedTank steam = new SavedTank(this, STEAM_CAPACITY, f -> f.is(ModFluids.STEAM));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.steam);
    private final MultiblockWatch watch = new MultiblockWatch(GeothermalWellBlock.PATTERN, this::findEnergyHatches);
    /** How many pipes there are below the derrick. */
    private int depth;
    /** Whether they reach the exchanger. */
    private boolean connected;
    private boolean raising;
    /** Of the exchanger, in percent. */
    private int heat;
    /** Why the next pipe can't go down, or empty. */
    private String stuck = "";

    public GeothermalWellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GEOTHERMAL_WELL.get(), pos, state, new EnergyStore(2 * WATTS, WATTS / 20.0));
    }

    int depth() {
        return this.depth;
    }

    boolean isConnected() {
        return this.connected;
    }

    int heat() {
        return this.heat;
    }

    /** Where the lowest pipe is, or the next one would be. */
    private BlockPos below(int depth) {
        return GeothermalWellBlock.middle(getBlockState(), this.worldPosition).below(depth);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        int time = Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), LOOK_INTERVAL);
        if (time % LOWER_INTERVAL != 0) {
            return;
        }
        boolean moving = this.raising ? this.depth > 0 : !this.connected;
        if (!moving && time % SECOND != 0) {
            return;
        }
        boolean works = false;
        if (this.watch.whileRunning(level, this.worldPosition, getBlockState().getValue(GeothermalWellBlock.FACING)) == MultiblockPattern.Status.FORMED) {
            if (this.raising) {
                raise(level);
            } else if (!this.connected) {
                lower(level);
            } else {
                if (time == 0) {
                    lookDown(level);
                }
                works = this.connected && pump(level);
            }
            if (!this.steam.isEmpty() && level.getBlockEntity(GeothermalWellBlock.steamHatch(getBlockState(), this.worldPosition)) instanceof FluidHatchBlockEntity hatch) {
                hatch.push(level, this.steam);
            }
        }
        if (getBlockState().getValue(GeothermalWellBlock.LIT) != works && time % SECOND == 0) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(GeothermalWellBlock.LIT, works));
        }
    }

    /** One pipe further, through air and liquids. Those that are there already are only counted. */
    private void lower(ServerLevel level) {
        BlockPos pos = below(this.depth + 1);
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return;
        }
        while (chunk.getBlockState(pos).is(ModBlocks.WELL_PIPE)) {
            this.depth++;
            pos = pos.below();
        }
        BlockState state = chunk.getBlockState(pos);
        if (state.is(ModBlocks.HEAT_EXCHANGER)) {
            this.connected = HeatExchangerBlock.PATTERN.status(level, pos, state.getValue(HeatExchangerBlock.FACING)) == MultiblockPattern.Status.FORMED;
            this.stuck = this.connected ? "" : "exchanger";
            this.heat = this.connected ? HeatExchangerBlock.heat(level, pos) : 0;
            if (this.connected) {
                level.playSound(null, this.worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 0.6F);
            }
        } else if (level.isOutsideBuildHeight(pos) || !state.canBeReplaced() && !(state.getBlock() instanceof LiquidBlock)) {
            this.stuck = "blocked";
        } else if (this.pipes.stack().isEmpty()) {
            this.stuck = "no_pipes";
        } else if (Digging.place(level, pos, ModBlocks.WELL_PIPE.get().defaultBlockState())) {
            this.pipes.use(1);
            this.depth++;
            this.stuck = "";
            level.playSound(null, this.worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7F, 0.7F);
        } else {
            this.stuck = "blocked";
        }
        setChanged();
    }

    /** The lowest one comes back into the slot. */
    private void raise(ServerLevel level) {
        this.connected = false;
        this.heat = 0;
        BlockPos pos = below(this.depth);
        ItemStack stack = this.pipes.stack();
        if (this.depth == 0 || BlockNetworks.loadedChunk(level, pos) == null) {
            return;
        }
        if (level.getBlockState(pos).is(ModBlocks.WELL_PIPE)) {
            if (stack.getCount() >= ModItems.WELL_PIPE.get().getDefaultMaxStackSize()) {
                this.stuck = "full";
                return;
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            this.pipes.setStackInSlot(0, new ItemStack(ModItems.WELL_PIPE.get(), stack.getCount() + 1));
            level.playSound(null, this.worldPosition, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.7F, 0.7F);
        }
        this.stuck = "";
        this.depth--;
        setChanged();
    }

    /** Whether everything down there is still in its place, and how hot it is. All of it is in one chunk, but for the exchanger's edge. */
    private void lookDown(ServerLevel level) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, below(0));
        if (chunk == null) {
            return;
        }
        for (int i = 1; i <= this.depth; i++) {
            if (!chunk.getBlockState(below(i)).is(ModBlocks.WELL_PIPE)) {
                this.depth = i - 1;
                this.connected = false;
                break;
            }
        }
        BlockPos pos = below(this.depth + 1);
        BlockState state = chunk.getBlockState(pos);
        this.connected &= state.is(ModBlocks.HEAT_EXCHANGER)
                && HeatExchangerBlock.PATTERN.status(level, pos, state.getValue(HeatExchangerBlock.FACING)) != MultiblockPattern.Status.INCOMPLETE;
        this.heat = this.connected ? HeatExchangerBlock.heat(level, pos) : 0;
        setChanged();
    }

    private void findEnergyHatches() {
        this.energyHatches = EnergyHatchBlockEntity.connectAll(this.level, GeothermalWellBlock.PATTERN, this.worldPosition, getBlockState().getValue(GeothermalWellBlock.FACING), this);
    }

    /** A second of work. Returns whether it made something. */
    private boolean pump(ServerLevel level) {
        int water = Math.min(this.water.getFluidAmount(), Math.min(this.steam.getSpace(), this.heat * STEAM) / ReactorBlockEntity.STEAM);
        if (water <= 0 || this.energy.energy() < WATTS) {
            return false;
        }
        this.energy.use(WATTS);
        this.water.drain(water, IFluidHandler.FluidAction.EXECUTE);
        this.steam.fill(new FluidStack(ModFluids.STEAM, water * ReactorBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    /** The button. */
    void lowerOrRaise() {
        this.raising = !this.raising;
        this.stuck = "";
        setChanged();
    }

    @Override
    public Component describe() {
        String key = "message.rttc.geothermal_well.";
        if (!this.stuck.isEmpty()) {
            return Component.translatable(key + this.stuck, below(this.depth + 1).getY());
        }
        if (this.raising) {
            return Component.translatable(key + (this.depth == 0 ? "raised" : "raising"), this.depth);
        }
        if (!this.connected) {
            return Component.translatable(key + "lowering", this.depth);
        }
        return this.heat == 0 ? Component.translatable(key + "cold") : Component.translatable(key + (this.steam.getSpace() < ReactorBlockEntity.STEAM ? "idle"
                : this.water.isEmpty() ? "no_water" : this.energy.energy() < WATTS && !getBlockState().getValue(GeothermalWellBlock.LIT) ? "no_power" : "running"), this.heat * STEAM, this.heat);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(GeothermalWellBlock.waterHatch(getBlockState(), this.worldPosition)) ? this.inlet
                : hatch.equals(GeothermalWellBlock.steamHatch(getBlockState(), this.worldPosition)) ? this.outlet : null;
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.water).tank(this.steam).in(this.pipes, 0);
        panel.button(() -> Component.translatable("gui.rttc.geothermal_well." + (this.raising ? "lower" : "raise")), player -> lowerOrRaise());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("steam", this.steam.writeToNBT(registries, new CompoundTag()));
        tag.put("pipes", this.pipes.serializeNBT(registries));
        tag.putInt("depth", this.depth);
        tag.putBoolean("connected", this.connected);
        tag.putBoolean("raising", this.raising);
        tag.putInt("heat", this.heat);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.steam.readFromNBT(registries, tag.getCompound("steam"));
        this.pipes.deserializeNBT(registries, tag.getCompound("pipes"));
        this.depth = tag.getInt("depth");
        this.connected = tag.getBoolean("connected");
        this.raising = tag.getBoolean("raising");
        this.heat = tag.getInt("heat");
    }
}
