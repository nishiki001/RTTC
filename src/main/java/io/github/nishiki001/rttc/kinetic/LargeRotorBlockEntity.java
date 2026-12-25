package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Looks at its shape once a second and at what drives it less often. In between it only holds the shafts to what it found. */
public abstract class LargeRotorBlockEntity extends BlockEntity implements Panelled, KineticMachine {
    protected static final int UPDATE_INTERVAL = 10;
    private static final int SHAPE_INTERVAL = 20;

    private final MultiblockSizes sizes;
    private final int speed, lookInterval;
    /** On the client. */
    public final Spin spin;
    private int power;
    private boolean whole, looked;

    /** speed in rad/s; lookInterval in ticks, a multiple of 20. */
    protected LargeRotorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int speed, int lookInterval, float degreesPerTick) {
        super(type, pos, state);
        this.sizes = new MultiblockSizes(((LargeRotorBlock) state.getBlock()).sizes());
        this.speed = speed;
        this.lookInterval = lookInterval;
        this.spin = new Spin(degreesPerTick);
    }

    /** What drives it now, in Nm, or -1 if some of the surroundings aren't loaded, and it stays what it was. */
    protected abstract int look(ServerLevel level);

    /** After its shape changed, and after loading. */
    protected void shapeChanged(ServerLevel level) {}

    /** Every {@link #UPDATE_INTERVAL} ticks, on the server. */
    protected void onShafts(ServerLevel level, KineticNetwork network) {}

    /** While it turns, on the client. */
    protected void turning() {}

    protected Direction facing() {
        return getBlockState().getValue(FacingMachineBlock.FACING);
    }

    /** Which of the block's sizes stands there. */
    public int size() {
        return this.sizes.current();
    }

    public boolean isWhole() {
        return this.whole;
    }

    public BlockPos hub() {
        return ((LargeRotorBlock) getBlockState().getBlock()).hub(this.worldPosition, getBlockState(), size());
    }

    @Override
    public int supply() {
        return this.whole ? this.power : 0;
    }

    @Override
    public int speed() {
        return this.speed;
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()); // not all in the same tick
        if (Math.floorMod(time, SHAPE_INTERVAL) == 0) {
            lookAtShape(level);
            if (this.whole && (!this.looked || Math.floorMod(time, this.lookInterval) == 0)) {
                lookAround(level);
            }
        }
        if (Math.floorMod(time, UPDATE_INTERVAL) == 0) { // so that it turns even when nothing uses the power
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            if (network != null) {
                network.update();
                onShafts(level, network);
            }
        }
    }

    public void lookAtShape(ServerLevel level) {
        int before = size();
        MultiblockPattern.Status status = this.sizes.look(level, this.worldPosition, facing());
        if (status == MultiblockPattern.Status.UNLOADED) {
            return; // nobody knows, so it stays what it was
        }
        boolean whole = status == MultiblockPattern.Status.FORMED;
        if (size() != before || this.whole != whole) {
            this.whole = whole;
            this.looked = false;
            this.power = 0;
            setChanged();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        shapeChanged(level);
    }

    public void lookAround(ServerLevel level) {
        int power = look(level);
        if (power >= 0) {
            this.looked = true;
            if (this.power != power) {
                this.power = power;
                level.blockEntityChanged(this.worldPosition); // only to be saved
            }
        }
    }

    void clientTick() {
        boolean turning = this.whole && getBlockState().getValue(KineticPart.TURNING);
        this.spin.tick(turning);
        if (turning) {
            turning();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", this.power); // so that shafts don't stop for a moment after loading
        tag.putInt("size", size());
        tag.putBoolean("whole", this.whole);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.power = tag.getInt("power");
        this.sizes.setCurrent(tag.getInt("size"));
        this.whole = tag.getBoolean("whole");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this);
    }
}
