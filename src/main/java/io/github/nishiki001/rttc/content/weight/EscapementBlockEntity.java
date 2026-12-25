package io.github.nishiki001.rttc.content.weight;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** A source as strong as the weight is heavy, that only uses what its machines take. Once the weight is down, it waits until some of it is wound up again. A redstone signal stops it. */
public class EscapementBlockEntity extends BlockEntity implements KineticMachine {
    /** Of what the drum can hold. */
    private static final double AGAIN = 0.1;
    private static final int CHECK = 4, SOUND = 20;

    private boolean running, stopped;
    private int torque;
    private long lastTick;

    public EscapementBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESCAPEMENT.get(), pos, state);
    }

    @Nullable
    private WeightDrumBlockEntity drum() {
        BlockPos behind = this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite());
        LevelChunk chunk = KineticNetworks.loadedChunk((ServerLevel) this.level, behind);
        return chunk != null && chunk.getBlockEntity(behind) instanceof WeightDrumBlockEntity drum ? drum : null;
    }

    @Override
    public int supply() {
        return this.running && !this.stopped && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.torque : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component problem() {
        WeightDrumBlockEntity drum = drum();
        return this.stopped ? Component.translatable("message.rttc.kinetic.signal") : drum == null ? Component.translatable("message.rttc.escapement.no_drum")
                : drum.problem() != null ? drum.problem() : this.running ? null : Component.translatable("message.rttc.escapement.down");
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if ((this.lastTick + this.worldPosition.asLong()) % CHECK == 0) {
            this.stopped = level.hasNeighborSignal(this.worldPosition);
        }
        WeightDrumBlockEntity drum = drum();
        this.torque = drum == null ? 0 : drum.torque();
        boolean wound = drum != null && drum.capacity() > 0 && drum.joules() > (this.running ? 0 : AGAIN * drum.capacity());
        if (wound != this.running) {
            this.running = wound;
            setChanged();
        }
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        if (network != null && network.isTurning() && network.demand() > 0 && supply() > 0) { // asking also tells the shafts when it stops
            drum.release((double) network.demand() * supply() / network.supply() * network.speed() / 20); // its part of the work
            if (this.lastTick % SOUND == 0) {
                level.playSound(null, this.worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.2F, this.lastTick % (2 * SOUND) == 0 ? 0.7F : 0.9F);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("running", this.running);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.running = tag.getBoolean("running");
    }
}
