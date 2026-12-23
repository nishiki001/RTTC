package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Turns one item into another with electricity. With less power than it wants it works slower. It only takes power while it works. */
public abstract class ElectricProcessorBlockEntity extends RecipeMachineBlockEntity implements MenuProvider, ElectricBlock.Ticking {
    static final int DATA_PROGRESS = 0, DATA_RECEIVED = 1, DATA_LOSS = 3, DATA_WORKING = 4, DATA_POWER = 5, DATA_SIZE = 7;
    /** Only 16 bits of a number get to the client, so the watts are sent in two parts, the lower one first. */
    static final int DATA_BITS = 15;
    /** How long it looks busy after it last was, so that it doesn't flicker. */
    private static final int GLOW = 10;

    private final int watts;
    private final EnergyStore energy;
    public final StorePort port;
    private boolean working;
    private long litUntil;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> (int) (progress() * 1000);
                case DATA_RECEIVED -> port.received() & (1 << DATA_BITS) - 1;
                case DATA_RECEIVED + 1 -> port.received() >> DATA_BITS;
                case DATA_LOSS -> (int) Math.round(port.loss() * 100);
                case DATA_WORKING -> working ? 1 : 0;
                case DATA_POWER -> watts & (1 << DATA_BITS) - 1;
                default -> watts >> DATA_BITS;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    /** ticks is how long one result takes with full power. */
    protected ElectricProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Voltage voltage, int watts, int ticks, SoundEvent sound) {
        this(type, pos, state, voltage, watts, ticks, 1, sound);
    }

    /** outputs is how many different things a recipe can give: 1 or 2. */
    protected ElectricProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Voltage voltage, int watts, int ticks, int outputs, SoundEvent sound) {
        super(type, pos, state, watts / 20.0 * ticks, outputs, sound);
        this.watts = watts;
        this.energy = new EnergyStore(watts / 20.0 * 2, watts / 20.0);
        this.energy.setOpen(false);
        this.port = new StorePort(this, ElectricPort.Role.MACHINE, voltage, this.energy, true);
    }

    @Override
    public void serverTick() {
        this.working = canWork();
        this.energy.setOpen(this.working);
        long now = this.level.getGameTime();
        if (this.working) {
            double used = this.energy.use(this.watts / 20.0);
            if (used > 0) {
                this.litUntil = now + GLOW;
                advance(used);
            }
        }
        boolean lit = now < this.litUntil;
        if (getBlockState().getValue(ElectricMachineBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(ElectricMachineBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    protected final boolean isWorking() {
        return this.working;
    }

    /** Tank that buckets fill or empty on right-click, if any. */
    @Nullable
    public IFluidHandler bucketTank() {
        return null;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ElectricMenu(id, inventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
    }
}
