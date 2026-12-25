package io.github.nishiki001.rttc.content.pocket;

import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Only knows which room it leads into. That goes on as long as this block is loaded. */
public class PocketRoomBlockEntity extends BlockEntity implements ElectricBlock.Ticking, Described {
    public final RoomPower port = new RoomPower(this, ElectricPort.Role.MACHINE, this::room);
    /** Which room, or -1 before anybody needed one. */
    private int number = -1;
    /** Found once, because pipes and cables ask often. */
    @Nullable
    private PocketRooms.Room room;

    public PocketRoomBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POCKET_ROOM.get(), pos, state);
    }

    /** Its room, or null if another block leads into it already. */
    @Nullable
    PocketRooms.Room room() {
        if (!(this.level instanceof ServerLevel level) || isRemoved()) {
            return null;
        }
        GlobalPos here = GlobalPos.of(level.dimension(), this.worldPosition);
        if (this.room != null && here.equals(this.room.owner())) {
            return this.room;
        }
        PocketRooms rooms = PocketRooms.of(level.getServer());
        PocketRooms.Room found = rooms.get(this.number);
        if (found == null) {
            found = rooms.add();
            this.number = found.number;
            setChanged();
        }
        if (!here.equals(found.owner())) {
            if (found.owner() != null && isTaken(level.getServer(), found.owner())) {
                return null;
            }
            found.setOwner(here);
        }
        this.room = found;
        return found;
    }

    /** What isn't loaded may still be there. */
    private boolean isTaken(MinecraftServer server, GlobalPos owner) {
        ServerLevel there = server.getLevel(owner.dimension());
        LevelChunk chunk = there == null ? null : BlockNetworks.loadedChunk(there, owner.pos());
        return there != null && (chunk == null || chunk.getBlockEntity(owner.pos()) instanceof PocketRoomBlockEntity other && other.number == this.number);
    }

    @Nullable
    public IItemHandler items(@Nullable Direction side) {
        PocketRooms.Room room = side == null ? null : room();
        return room == null ? null : room.side(side).items;
    }

    @Nullable
    public IFluidHandler tank(@Nullable Direction side) {
        PocketRooms.Room room = side == null ? null : room();
        return room == null ? null : room.side(side).tank;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), PocketRooms.REFRESH) == 0) {
            PocketRooms.Room room = room();
            if (room != null) {
                room.keepLoaded(PocketRooms.world(level.getServer()));
                PocketRooms.of(level.getServer()).setDirty(); // its power goes up and down without a word
            }
        }
    }

    void enter(ServerPlayer player) {
        PocketRooms.Room room = room();
        if (room == null) {
            player.displayClientMessage(describe(), true);
            return;
        }
        ServerLevel inside = PocketRooms.world(player.server);
        room.build(inside);
        room.keepLoaded(inside);
        Moon.go(player, inside, room.entrance());
        inside.playSound(null, player.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.7F, 1);
    }

    /** The block is gone; whoever places the item has the room. */
    void leave() {
        PocketRooms.Room room = room();
        if (room != null) {
            room.setOwner(null);
        }
    }

    @Override
    public Component describe() {
        PocketRooms.Room room = room();
        return room == null ? Component.translatable("message.rttc.pocket_room.elsewhere")
                : Component.translatable("message.rttc.pocket_room.leads", room.number + 1, (int) (100 * room.energy.energy() / room.energy.capacity()));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.number = input.getOrDefault(ModDataComponents.POCKET_ROOM, -1);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.number >= 0) {
            components.set(ModDataComponents.POCKET_ROOM, this.number);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("room");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("room", this.number);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.number = tag.contains("room") ? tag.getInt("room") : -1;
    }
}
