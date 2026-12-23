package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Goes through a piece of the world place by place and changes a few blocks a second, with blocks from the inventories around it. */
public abstract class AreaMachineBlockEntity extends ElectricBlockEntity implements Described {
    /** What came of one place. ACTED costs energy; after WAIT it tries the same place again a second later. */
    protected enum Step { NEXT, ACTED, WAIT, DONE }

    /** What it waits for. */
    protected enum Wait { NOTHING, BLOCKS, SPACE }

    /** For 8 blocks in a second. */
    public static final int WATTS = 4000;
    /** In J, to dig or place one. */
    public static final int BLOCK = 500;
    private static final int LOOK = 64, REST = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    protected final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);
    protected int next, changed;
    protected boolean done;
    protected Wait waits = Wait.NOTHING;
    private int rest;

    protected AreaMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, new EnergyStore(BLOCK * 4, WATTS / 20.0));
    }

    /** All it goes through; null if it doesn't know yet. */
    @Nullable
    public abstract BoundingBox area();

    /** How many steps there are in the area. */
    protected abstract long steps(BoundingBox area);

    /** Does what is to do at one place. */
    protected abstract Step step(ServerLevel level, BoundingBox area, int number);

    /** Every second while it knows no area. */
    protected void lookForWork(ServerLevel level) {}

    protected boolean isBlocked() {
        return false;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        BoundingBox area = this.done ? null : area();
        boolean works = area != null && !getBlockState().getValue(AreaMachineBlock.POWERED) && !isBlocked();
        this.energy.setOpen(works);
        if (works && this.energy.energy() >= BLOCK && --this.rest <= 0) {
            work(level, area);
        } else if (area == null && !this.done && --this.rest <= 0) {
            this.rest = REST;
            lookForWork(level);
        }
    }

    /** The next place where there is something to do, if it is within reach. */
    private void work(ServerLevel level, BoundingBox area) {
        this.waits = Wait.NOTHING;
        level.blockEntityChanged(this.worldPosition);
        for (int i = 0; i < LOOK; i++) {
            Step step = step(level, area, this.next);
            if (step == Step.DONE) {
                this.done = true;
                show();
                return;
            }
            if (step == Step.WAIT) {
                this.rest = REST;
                return;
            }
            this.next++;
            if (step == Step.ACTED) {
                this.energy.use(BLOCK);
                this.changed++;
                return;
            }
        }
    }

    /** Whether nobody stands there. If somebody does, that is what it waits for. */
    protected boolean isFree(ServerLevel level, BlockPos pos, BlockState block) {
        if (level.isUnobstructed(block, pos, CollisionContext.empty())) {
            return true;
        }
        this.waits = Wait.SPACE;
        return false;
    }

    protected void restart() {
        this.next = 0;
        this.changed = 0;
        this.done = false;
        this.waits = Wait.NOTHING;
        show();
    }

    /** What it is doing, when it knows its area. */
    protected Component doing(BoundingBox area) {
        return this.done ? Component.translatable("message.rttc.filler.done", this.changed)
                : getBlockState().getValue(AreaMachineBlock.POWERED) ? Component.translatable("message.rttc.filler.stopped")
                : isBlocked() ? Component.translatable("message.rttc.kinetic.blocked")
                : this.waits == Wait.BLOCKS ? Component.translatable("message.rttc.filler.no_blocks")
                : this.waits == Wait.SPACE ? Component.translatable("message.rttc.filler.no_space")
                : this.port.received() > 0 ? Component.translatable("message.rttc.filler.working", Math.min(100, 100L * this.next / steps(area)))
                : Component.translatable("message.rttc.filler.no_power");
    }

    public boolean isDone() {
        return this.done;
    }

    protected void show() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** What the box around the area needs, for the clients as well. */
    protected void saveArea(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("done", this.done);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveArea(tag, registries);
        tag.putInt("next", this.next);
        tag.putInt("blocks", this.changed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.done = tag.getBoolean("done");
        this.next = Math.max(0, tag.getInt("next"));
        this.changed = tag.getInt("blocks");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveArea(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
