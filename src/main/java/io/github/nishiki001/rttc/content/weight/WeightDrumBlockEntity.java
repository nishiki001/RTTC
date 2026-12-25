package io.github.nishiki001.rttc.content.weight;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Takes what the machines on its shafts leave over and lifts its weight with it. How much it holds depends on the weight and on how deep the shaft is. */
public class WeightDrumBlockEntity extends BlockEntity implements Panelled, KineticMachine {
    /** In Nm: the most it takes from its shafts. */
    static final int TAKES = 1600;
    /** For each stone in the weight: the Nm it gives, and the joules for every block that it sinks. */
    static final int TORQUE = 15, JOULES = 200;
    static final int DEEPEST = 64;
    private static final int LAYER = 9, LOOK = 100, SHOW = 10;
    private static final double SMOOTH = 0.15;

    final ItemStackHandler weight = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return Heaviness.of(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            WeightDrumBlockEntity.this.changed = true;
        }
    };
    private double joules;
    /** Free blocks below it, or -1 before the first look. */
    private int depth = -1;
    private boolean changed;
    private double shown;
    private double sunk, lastSunk; // on the client

    public WeightDrumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WEIGHT_DRUM.get(), pos, state);
    }

    /** How many stones it is worth. */
    private int stones() {
        ItemStack stack = this.weight.getStackInSlot(0);
        return stack.getCount() * Heaviness.of(stack);
    }

    /** In Nm, for the escapement. */
    int torque() {
        return stones() * TORQUE;
    }

    double joules() {
        return this.joules;
    }

    double capacity() {
        return (double) stones() * JOULES * way();
    }

    /** How far the weight can sink. */
    private int way() {
        return Math.max(0, this.depth - Mth.positiveCeilDiv(this.weight.getStackInSlot(0).getCount(), LAYER));
    }

    /** How far below the top it hangs. */
    private double height() {
        double capacity = capacity();
        return capacity == 0 ? 0 : way() * (1 - this.joules / capacity);
    }

    /** The weight sinks and does this much work. */
    void release(double work) {
        this.joules = Math.max(0, this.joules - work);
        this.level.blockEntityChanged(this.worldPosition);
    }

    @Override
    public int takes() {
        return this.joules < capacity() ? TAKES : 0;
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + HashCommon.mix(this.worldPosition.asLong());
        if (this.depth < 0 || Math.floorMod(time, LOOK) == 0) {
            look(level);
        }
        double capacity = capacity();
        if (this.joules > capacity) { // a smaller weight, or something in the shaft
            this.joules = capacity;
            setChanged();
        }
        if (this.joules < capacity) {
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            if (network != null && network.isTurning() && network.share() > 0) {
                this.joules = Math.min(capacity, this.joules + network.share() * TAKES * network.speed() / 20);
                level.blockEntityChanged(this.worldPosition);
            }
        }
        if (Math.floorMod(time, SHOW) == 0 && (this.changed || Math.abs(this.shown - height()) > 1 / 32.0)) {
            this.changed = false;
            this.shown = height();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Measures the shaft: three blocks wide and long. What isn't loaded stays as it was. */
    void look(ServerLevel level) {
        BlockPos pos = this.worldPosition;
        if (!level.hasChunksAt(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
            return;
        }
        int free = 0;
        while (free < DEEPEST && isOpen(level, pos.below(free + 1))) {
            free++;
        }
        this.changed |= free != this.depth;
        this.depth = free;
    }

    private static boolean isOpen(ServerLevel level, BlockPos middle) {
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) {
            BlockState state = level.getBlockState(pos);
            if (level.isOutsideBuildHeight(pos) || !state.getCollisionShape(level, pos).isEmpty() || !state.getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    void clientTick() {
        this.lastSunk = this.sunk;
        this.sunk += (this.shown - this.sunk) * SMOOTH;
    }

    /** For the renderer. */
    public double sunk(float partialTick) {
        return Mth.lerp(partialTick, this.lastSunk, this.sunk);
    }

    /** For the renderer. */
    public ItemStack hanging() {
        return this.weight.getStackInSlot(0);
    }

    private static String kilojoules(double joules) {
        return String.format(Locale.ROOT, "%.0f", joules / 1000);
    }

    @Nullable
    @Override
    public Component problem() {
        return stones() == 0 ? Component.translatable("message.rttc.weight_drum.no_weight") : way() == 0 ? Component.translatable("message.rttc.weight_drum.no_shaft") : null;
    }

    @Override
    public Component details() {
        return Component.translatable("message.rttc.weight_drum.holds", kilojoules(this.joules), kilojoules(capacity()), torque());
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).gauge(Panel.Look.ENERGY, () -> capacity() == 0 ? 0 : this.joules / capacity(), this::details).in(this.weight, 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("weight", this.weight.serializeNBT(registries));
        tag.putDouble("joules", this.joules);
        tag.putInt("depth", this.depth);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.weight.deserializeNBT(registries, tag.getCompound("weight"));
        this.joules = tag.getDouble("joules");
        this.depth = tag.contains("depth") ? tag.getInt("depth") : -1;
        this.changed = true;
        if (tag.contains("sunk")) { // from the server, for the client
            boolean first = this.shown == 0 && this.sunk == 0;
            this.shown = tag.getDouble("sunk");
            if (first) {
                this.sunk = this.lastSunk = this.shown;
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putDouble("sunk", height());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
