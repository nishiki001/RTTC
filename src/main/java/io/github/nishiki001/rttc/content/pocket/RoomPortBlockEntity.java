package io.github.nishiki001.rttc.content.pocket;

import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The inside of one side of a pocket room's block. What it shows waits in {@link PocketRooms}. */
public class RoomPortBlockEntity extends BlockEntity implements ElectricBlock.Ticking, Panelled, Described {
    public final RoomPower port = new RoomPower(this, ElectricPort.Role.SOURCE, this::room);
    private final Outlets outlets = new Outlets(this);
    @Nullable
    private PocketRooms.Room room;

    public RoomPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROOM_PORT.get(), pos, state);
    }

    @Nullable
    private PocketRooms.Room room() {
        if (this.room == null && this.level instanceof ServerLevel level) {
            this.room = PocketRooms.at(level, this.worldPosition);
        }
        return this.room;
    }

    @Nullable
    private PocketRooms.Side side() {
        PocketRooms.Room room = room();
        return room == null ? null : room.side(getBlockState().getValue(RoomPortBlock.FACING));
    }

    @Nullable
    public IItemHandler items() {
        return side() == null ? null : side().items;
    }

    @Nullable
    public IFluidHandler tank() {
        return side() == null ? null : side().tank;
    }

    @Override
    public void serverTick() {
        if (room() != null && room().energy.energy() > 0) {
            this.outlets.run();
        }
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.room_port", Component.translatable("gui.rttc.side." + getBlockState().getValue(RoomPortBlock.FACING).getSerializedName()));
    }

    @Override
    public void panel(Panel panel) {
        PocketRooms.Side side = side();
        ItemStackHandler items = side == null ? new ItemStackHandler(PocketRooms.SLOTS) : side.items; // the client doesn't know them
        panel.energy(() -> room() == null ? new EnergyStore(1, 1) : room().energy).tank(side == null ? new FluidTank(PocketRooms.TANK) : side.tank);
        for (int slot = 0; slot < PocketRooms.SLOTS; slot++) {
            panel.in(items, slot);
        }
    }
}
