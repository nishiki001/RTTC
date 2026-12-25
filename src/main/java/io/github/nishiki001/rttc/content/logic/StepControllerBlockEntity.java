package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps its program, also as an item. */
public class StepControllerBlockEntity extends BlockEntity implements MenuProvider {
    /** Between two looks at a signal, and at least for each step, so that no program runs in circles within a tick. */
    private static final int LOOK_INTERVAL = 2;

    private Program program = Program.EMPTY;
    /** Where it is, and since when. */
    private int step;
    private long since;

    public StepControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEP_CONTROLLER.get(), pos, state);
    }

    Program program() {
        return this.program;
    }

    void setProgram(ServerLevel level, Program program) {
        int before = sides();
        this.program = program;
        if (this.step >= program.length()) {
            this.step = 0;
            this.since = level.getGameTime();
        }
        setChanged();
        if (sides() != before) {
            level.updateNeighborsAt(this.worldPosition, getBlockState().getBlock());
        }
    }

    boolean isRunning() {
        return getBlockState().getValue(StepControllerBlock.LIT);
    }

    int step() {
        return this.step;
    }

    /** It always starts with the first step. */
    void turnOn(ServerLevel level, boolean on) {
        this.step = 0;
        this.since = level.getGameTime();
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(StepControllerBlock.LIT, on));
        setChanged();
    }

    private int sides() {
        return isRunning() ? this.program.steps().get(this.step).sides() : 0;
    }

    boolean isOn(int side) {
        return (sides() >> side & 1) != 0;
    }

    void run(ServerLevel level) {
        if (!isRunning()) {
            return;
        }
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), LOOK_INTERVAL);
        if (level.getGameTime() - this.since < LOOK_INTERVAL || !isOver(level)) {
            return;
        }
        int before = sides();
        this.step = (this.step + 1) % this.program.length();
        this.since = level.getGameTime();
        setChanged();
        if (sides() != before) {
            level.updateNeighborsAt(this.worldPosition, getBlockState().getBlock());
        }
    }

    private boolean isOver(ServerLevel level) {
        Program.Step now = this.program.steps().get(this.step);
        Direction front = getBlockState().getValue(StepControllerBlock.FACING);
        return switch (now.until()) {
            case TIME -> level.getGameTime() - this.since >= Program.ticks(now.time());
            case BELOW_ON -> hears(level, Direction.DOWN);
            case BELOW_OFF -> !hears(level, Direction.DOWN);
            case FRONT_ON -> hears(level, front);
            case FRONT_OFF -> !hears(level, front);
        };
    }

    private boolean hears(ServerLevel level, Direction side) {
        BlockPos from = this.worldPosition.relative(side);
        return BlockNetworks.loadedChunk(level, from) != null && level.hasSignal(from, side);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new StepControllerMenu(containerId, this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.program.equals(Program.EMPTY)) {
            components.set(ModDataComponents.PROGRAM.get(), this.program);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.program = components.getOrDefault(ModDataComponents.PROGRAM.get(), Program.EMPTY);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("program");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("program", Program.CODEC.encodeStart(NbtOps.INSTANCE, this.program).getOrThrow());
        tag.putInt("step", this.step);
        tag.putLong("since", this.since);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.program = Program.CODEC.parse(NbtOps.INSTANCE, tag.get("program")).result().orElse(Program.EMPTY);
        this.step = Math.clamp(tag.getInt("step"), 0, this.program.length() - 1);
        this.since = tag.getLong("since");
    }
}
