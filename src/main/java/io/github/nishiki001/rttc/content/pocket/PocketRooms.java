package io.github.nishiki001.rttc.content.pocket;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * All rooms that are inside a block, in a dimension of their own. What goes through the six sides waits here and not in the blocks:
 * so nobody has to reach over into another dimension, and two rooms can't pass something to each other without end.
 */
public final class PocketRooms extends SavedData {
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, RTTC.id("pocket"));
    /** Of the inside, and with its walls: all of it in one chunk. */
    public static final int INSIDE = 9, OUTSIDE = INSIDE + 2;
    /** For each side of the block: slots, and mB. */
    public static final int SLOTS = 9, TANK = 4 * FluidType.BUCKET_VOLUME;
    /** Enough for a workshop, but not for a power station. */
    public static final int WATTS = 8000;
    /** In blocks: the lowest floor, in chunks from one room to the next, and where in its chunk a room begins. */
    private static final int BOTTOM = 32, APART = 16, IN_CHUNK = 2, IN_A_ROW = 256, MIDDLE = OUTSIDE / 2;
    private static final String FILE = "rttc_pocket_rooms";
    private static final Factory<PocketRooms> FACTORY = new Factory<>(PocketRooms::new, PocketRooms::load);

    /** What waits behind one side. */
    final class Side {
        final ItemStackHandler items = new ItemStackHandler(SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                setDirty();
            }
        };
        final FluidTank tank = new FluidTank(TANK) {
            @Override
            protected void onContentsChanged() {
                setDirty();
            }
        };
    }

    final class Room {
        final int number;
        final EnergyStore energy = new EnergyStore(2 * WATTS, WATTS / 20.0);
        private final Side[] sides = new Side[Direction.values().length];
        /** The one block that leads into it, or null while that is an item, and where it stood last. */
        @Nullable
        private GlobalPos owner, last;
        private boolean built;

        private Room(int number) {
            this.number = number;
            for (int i = 0; i < this.sides.length; i++) {
                this.sides[i] = new Side();
            }
        }

        Side side(Direction side) {
            return this.sides[side.ordinal()];
        }

        @Nullable
        GlobalPos owner() {
            return this.owner;
        }

        void setOwner(@Nullable GlobalPos owner) {
            this.owner = owner;
            this.last = owner == null ? this.last : owner;
            setDirty();
        }

        /** The corner of its walls with the lowest coordinates. */
        BlockPos corner() {
            return new BlockPos((this.number % IN_A_ROW * APART << 4) + IN_CHUNK, BOTTOM, (this.number / IN_A_ROW * APART << 4) + IN_CHUNK);
        }

        Vec3 entrance() {
            return Vec3.atBottomCenterOf(corner().offset(MIDDLE, 1, OUTSIDE - 3));
        }

        /** Walls all around, a port in the middle of each, and the way out. */
        void build(ServerLevel level) {
            if (this.built) {
                return;
            }
            BlockPos corner = corner();
            for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(OUTSIDE - 1, OUTSIDE - 1, OUTSIDE - 1))) {
                int x = pos.getX() - corner.getX(), y = pos.getY() - corner.getY(), z = pos.getZ() - corner.getZ();
                boolean wall = Math.min(x, Math.min(y, z)) == 0 || Math.max(x, Math.max(y, z)) == OUTSIDE - 1;
                level.setBlock(pos, wall ? ModBlocks.POCKET_WALL.get().defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            for (Direction side : Direction.values()) {
                level.setBlock(corner.offset(MIDDLE, MIDDLE, MIDDLE).relative(side, MIDDLE), ModBlocks.ROOM_PORT.get().defaultBlockState().setValue(RoomPortBlock.FACING, side), Block.UPDATE_CLIENTS);
            }
            level.setBlock(corner.offset(MIDDLE, 2, OUTSIDE - 1), ModBlocks.ROOM_EXIT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            this.built = true;
            setDirty();
        }

        /** Keeps it going for a few seconds. */
        void keepLoaded(ServerLevel level) {
            ChunkPos chunk = new ChunkPos(corner());
            level.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk, true);
            level.resetEmptyTime(); // or nothing would move there after 15 seconds without a player
        }
    }

    /** In ticks: how often a block asks for its room, and how long that lasts. It ends by itself, also when the game crashes. */
    static final int REFRESH = 80;
    private static final TicketType<ChunkPos> TICKET = TicketType.create("rttc:pocket_room", Comparator.comparingLong(ChunkPos::toLong), 2 * REFRESH);

    private final List<Room> rooms = new ArrayList<>();

    private PocketRooms() {}

    static PocketRooms of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** Where the rooms are. The test server only knows vanilla's dimensions. */
    static ServerLevel world(MinecraftServer server) {
        ServerLevel own = server.getLevel(LEVEL);
        return own != null ? own : server.overworld();
    }

    Room add() {
        Room room = new Room(this.rooms.size());
        this.rooms.add(room);
        setDirty();
        return room;
    }

    @Nullable
    Room get(int number) {
        return number >= 0 && number < this.rooms.size() ? this.rooms.get(number) : null;
    }

    /** The one that this place is in. */
    @Nullable
    static Room at(ServerLevel level, BlockPos pos) {
        int x = pos.getX() >> 4, z = pos.getZ() >> 4;
        if (level != world(level.getServer()) || x < 0 || z < 0 || x % APART != 0 || z % APART != 0 || x / APART >= IN_A_ROW || pos.getY() < BOTTOM || pos.getY() >= BOTTOM + OUTSIDE) {
            return null;
        }
        return of(level.getServer()).get(x / APART + z / APART * IN_A_ROW);
    }

    /** Beside its block, or where that stood last, or, if there is no such place any more, wherever they would wake up. */
    static void leave(ServerPlayer player) {
        Room room = at(player.serverLevel(), player.blockPosition());
        GlobalPos to = room == null ? null : room.owner != null ? room.owner : room.last;
        ServerLevel level = to == null ? null : player.server.getLevel(to.dimension());
        if (level == null) {
            player.stopRiding();
            player.changeDimension(player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING));
        } else {
            Moon.go(player, level, Moon.spot(level, to.pos()));
        }
    }

    /** Pearls and chorus fruit would end behind the walls. */
    public static void onTeleport(EntityTeleportEvent event) {
        if (event.getEntity().level().dimension() == LEVEL && !(event instanceof EntityTeleportEvent.TeleportCommand) && !(event instanceof EntityTeleportEvent.SpreadPlayersCommand)) {
            event.setCanceled(true);
        }
    }

    static PocketRooms load(CompoundTag tag, HolderLookup.Provider registries) {
        PocketRooms all = new PocketRooms();
        for (Tag each : tag.getList("rooms", Tag.TAG_COMPOUND)) {
            CompoundTag from = (CompoundTag) each;
            Room room = all.add();
            room.built = from.getBoolean("built");
            room.energy.load(from);
            room.owner = place(from, "owner");
            room.last = place(from, "last");
            for (Direction side : Direction.values()) {
                CompoundTag waits = from.getCompound(side.getSerializedName());
                room.side(side).items.deserializeNBT(registries, waits.getCompound("items"));
                room.side(side).tank.readFromNBT(registries, waits.getCompound("tank"));
            }
        }
        all.setDirty(false);
        return all;
    }

    @Nullable
    private static GlobalPos place(CompoundTag tag, String key) {
        return tag.contains(key) ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get(key)).result().orElse(null) : null;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Room room : this.rooms) {
            CompoundTag to = new CompoundTag();
            to.putBoolean("built", room.built);
            room.energy.save(to);
            if (room.owner != null) {
                to.put("owner", GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, room.owner).getOrThrow());
            }
            if (room.last != null) {
                to.put("last", GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, room.last).getOrThrow());
            }
            for (Direction side : Direction.values()) {
                CompoundTag waits = new CompoundTag();
                waits.put("items", room.side(side).items.serializeNBT(registries));
                waits.put("tank", room.side(side).tank.writeToNBT(registries, new CompoundTag()));
                to.put(side.getSerializedName(), waits);
            }
            list.add(to);
        }
        tag.put("rooms", list);
        return tag;
    }
}
