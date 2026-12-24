package io.github.nishiki001.rttc.content.radio;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers the frequency: three dyes, as four bits each. Never ticks. */
public class RadioBlockEntity extends BlockEntity implements Described {
    private static final int BITS = 4, MASK = 15;

    private int frequency;

    public RadioBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RADIO.get(), pos, state);
    }

    public DyeColor colour(int knob) {
        return colour(this.frequency, knob);
    }

    private static DyeColor colour(int frequency, int knob) {
        return DyeColor.byId(frequency >> BITS * knob & MASK);
    }

    /** The names of all three. */
    static Component[] colours(int frequency) {
        Component[] colours = new Component[RadioBlock.KNOBS];
        for (int i = 0; i < colours.length; i++) {
            colours[i] = Component.translatable("color.minecraft." + colour(frequency, i).getName());
        }
        return colours;
    }

    int frequency() {
        return this.frequency;
    }

    void setColour(ServerLevel level, int knob, DyeColor colour) {
        silence(level);
        this.frequency = this.frequency & ~(MASK << BITS * knob) | colour.getId() << BITS * knob;
        join(level);
        setChanged();
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** Off the air, before it changes or goes. */
    void silence(ServerLevel level) {
        RadioWaves waves = RadioWaves.of(level);
        waves.forget(this.worldPosition, this.frequency);
        if (getBlockState().getValue(RadioBlock.SENDS)) {
            waves.send(level, this.worldPosition, this.frequency, 0);
        }
    }

    /** On the air. What it then sends or hears it finds out in a tick. */
    void join(ServerLevel level) {
        if (!getBlockState().getValue(RadioBlock.SENDS)) {
            RadioWaves.of(level).listen(this.worldPosition, this.frequency);
        }
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), 1);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel server) {
            join(server);
        }
    }

    /** Also when its chunk unloads; a transmitter then stays on the air. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel server) {
            RadioWaves.of(server).forget(this.worldPosition, this.frequency);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("frequency", this.frequency);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.frequency = tag.getInt("frequency");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The colours are in the chunk's mesh. */
    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        super.onDataPacket(connection, packet, registries);
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
    }

    @Override
    public Component describe() {
        return Component.translatable(getBlockState().getValue(RadioBlock.SENDS) ? "message.rttc.radio.sends" : "message.rttc.radio.receives", (Object[]) colours(this.frequency));
    }
}
