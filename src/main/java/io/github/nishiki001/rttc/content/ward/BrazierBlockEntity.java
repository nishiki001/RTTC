package io.github.nishiki001.rttc.content.ward;

import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Burns one sulphur after the other. With a redstone signal it goes out and keeps what is left. */
public class BrazierBlockEntity extends BlockEntity implements ElectricBlock.Ticking, Panelled, Described {
    /** What one sulphur lasts, in seconds. */
    static final int SECONDS = 600;
    private static final int INTERVAL = 20;

    public final InputSlot fuel = new InputSlot(this, stack -> stack.is(ModItems.SULPHUR));
    /** Of the sulphur that burns now, in seconds. */
    private int left;

    public BrazierBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BRAZIER.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            second();
        }
    }

    void second() {
        boolean on = !this.level.hasNeighborSignal(this.worldPosition) && (this.left > 0 || !this.fuel.stack().isEmpty());
        if (on) {
            if (this.left == 0) {
                this.fuel.use(1);
                this.left = SECONDS;
            }
            this.left--;
            setChanged();
        }
        if (on != isLit()) {
            SpawnWards.SMOKE.set(this.level, this.worldPosition, on);
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(BrazierBlock.LIT, on));
        }
    }

    private boolean isLit() {
        return getBlockState().getValue(BrazierBlock.LIT);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel && isLit()) {
            SpawnWards.SMOKE.set(this.level, this.worldPosition, true);
        }
    }

    @Override
    public void setRemoved() { // also when the chunk unloads
        if (this.level instanceof ServerLevel) {
            SpawnWards.SMOKE.set(this.level, this.worldPosition, false);
        }
        super.setRemoved();
    }

    @Override
    public Component describe() {
        int minutes = Mth.positiveCeilDiv(this.left + SECONDS * this.fuel.stack().getCount(), 60);
        return Component.translatable("message.rttc.brazier." + (isLit() ? "on" : minutes == 0 ? "empty" : "stopped"), SpawnWards.SMOKE.radius, minutes);
    }

    @Override
    public void panel(Panel panel) {
        panel.in(this.fuel, 0).progress(() -> this.left / (double) SECONDS).gauge(Panel.Look.ENERGY, () -> (this.left + SECONDS * this.fuel.stack().getCount()) / (65.0 * SECONDS), this::describe);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("fuel", this.fuel.serializeNBT(registries));
        tag.putInt("left", this.left);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fuel.deserializeNBT(registries, tag.getCompound("fuel"));
        this.left = tag.getInt("left");
    }
}
