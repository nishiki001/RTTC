package io.github.nishiki001.rttc.content.pocket;

import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Lets power into a room, or out of its store on the inside. */
final class RoomPower extends StorePort {
    private final BlockEntity owner;
    private final Supplier<PocketRooms.Room> room;

    RoomPower(BlockEntity owner, Role role, Supplier<PocketRooms.Room> room) {
        super(owner, role, Voltage.LOW, null, false, PocketRooms.WATTS / 20.0);
        this.owner = owner;
        this.room = room;
    }

    @Nullable
    @Override
    public EnergyStore store() {
        PocketRooms.Room room = this.room.get();
        return room == null ? null : room.energy;
    }

    /** It only falls off: with a bang the whole room would be lost. */
    @Override
    public void overvoltage() {
        this.owner.getLevel().destroyBlock(this.owner.getBlockPos(), true);
    }
}
