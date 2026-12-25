package io.github.nishiki001.rttc.content.pocket;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** The test server has no pocket dimension, so the rooms are far away in the overworld. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class PocketRoomTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static PocketRoomBlockEntity place(GameTestHelper h, BlockPos pos, @Nullable ItemStack from) {
        h.setBlock(pos, ModBlocks.POCKET_ROOM.get());
        PocketRoomBlockEntity block = h.getBlockEntity(pos);
        if (from != null) {
            block.applyComponentsFromItemStack(from);
        }
        return block;
    }

    private static RoomPortBlockEntity port(PocketRooms.Room room, ServerLevel level, Direction side) {
        int half = PocketRooms.OUTSIDE / 2;
        return (RoomPortBlockEntity) level.getBlockEntity(room.corner().offset(half, half, half).relative(side, half));
    }

    /** Items, liquids and power that go in at a side are at the port in the wall that faces the same way, and nowhere else. */
    @GameTest(template = "empty", batch = "pocket_rooms")
    public static void sidesLeadInside(GameTestHelper h) {
        PocketRoomBlockEntity block = place(h, AT, null);
        PocketRooms.Room room = block.room();
        ServerLevel level = h.getLevel();
        room.build(level);
        IItemHandler west = level.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT), Direction.WEST);
        h.assertTrue(west.insertItem(4, new ItemStack(Items.IRON_INGOT, 5), false).isEmpty(), "takes iron");
        level.getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(AT), Direction.UP).fill(new FluidStack(Fluids.WATER, 700), IFluidHandler.FluidAction.EXECUTE);
        for (Direction side : Direction.values()) {
            RoomPortBlockEntity port = port(room, level, side);
            h.assertTrue(port.items().getStackInSlot(4).getCount() == (side == Direction.WEST ? 5 : 0) && port.tank().getFluidInTank(0).getAmount() == (side == Direction.UP ? 700 : 0), "each side for itself, " + side);
        }
        PocketRooms rooms = PocketRooms.of(level.getServer());
        rooms.setDirty(false);
        port(room, level, Direction.WEST).items().extractItem(4, 5, false);
        h.assertTrue(rooms.isDirty(), "and that is saved");
        rooms.setDirty(false);
        port(room, level, Direction.UP).tank().drain(100, IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(rooms.isDirty(), "a liquid, too");
        h.assertTrue(west.getStackInSlot(4).isEmpty(), "taken out on the inside");
        block.port.give(300, 0);
        h.assertTrue(port(room, level, Direction.EAST).port.available() == 300 && port(room, level, Direction.EAST).port.wanted() == 0 && block.port.available() == 0, "power goes in and not out");
        h.succeed();
    }

    /** Closed all around, with six ports, a way out, and light for whoever stands in it. */
    @GameTest(template = "empty", batch = "pocket_rooms")
    public static void roomIsClosed(GameTestHelper h) {
        PocketRooms.Room room = place(h, AT, null).room();
        ServerLevel level = h.getLevel();
        room.build(level);
        BlockPos corner = room.corner();
        int air = 0, ports = 0, exits = 0, walls = 0;
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(PocketRooms.OUTSIDE - 1, PocketRooms.OUTSIDE - 1, PocketRooms.OUTSIDE - 1))) {
            BlockState state = level.getBlockState(pos);
            air += state.isAir() ? 1 : 0;
            ports += state.is(ModBlocks.ROOM_PORT) ? 1 : 0;
            exits += state.is(ModBlocks.ROOM_EXIT) ? 1 : 0;
            walls += state.is(ModBlocks.POCKET_WALL) ? 1 : 0;
            h.assertTrue(state.isAir() || state.getDestroySpeed(level, pos) < 0, "unbreakable");
        }
        h.assertTrue(air == 729 && ports == 6 && exits == 1 && walls == 1331 - 729 - 7, "has " + air + ", " + ports + ", " + exits + ", " + walls);
        h.assertTrue(level.noCollision(EntityType.PLAYER.getDimensions().makeBoundingBox(room.entrance())) && new ChunkPos(corner).equals(new ChunkPos(corner.offset(10, 0, 10))), "room to stand, and all of it in one chunk");
        level.setBlockAndUpdate(BlockPos.containing(room.entrance()), Blocks.CHEST.defaultBlockState());
        room.build(level);
        h.assertTrue(level.getBlockState(BlockPos.containing(room.entrance())).is(Blocks.CHEST), "is only built once");
        h.succeed();
    }

    /** With the item, and only one block at a time leads into it. */
    @GameTest(template = "empty", batch = "pocket_rooms")
    public static void roomMovesWithBlock(GameTestHelper h) {
        PocketRoomBlockEntity block = place(h, AT, null);
        PocketRooms.Room room = block.room();
        room.side(Direction.NORTH).items.setStackInSlot(0, new ItemStack(Items.DIAMOND, 3));
        ItemStack item = Block.getDrops(h.getBlockState(AT), h.getLevel(), h.absolutePos(AT), block).getFirst();
        h.assertTrue(item.get(ModDataComponents.POCKET_ROOM) == room.number, "the item knows its room");
        PocketRoomBlockEntity copy = place(h, AT.east(2), item);
        h.assertTrue(copy.room() == null && copy.items(Direction.NORTH) == null, "not while the other one stands");
        h.setBlock(AT, Blocks.AIR);
        h.assertTrue(copy.room() == room && copy.items(Direction.NORTH).getStackInSlot(0).getCount() == 3, "the same room with what was in it");
        h.assertTrue(GlobalPos.of(h.getLevel().dimension(), h.absolutePos(AT.east(2))).equals(room.owner()), "and the way out leads to the new place");
        h.assertTrue(place(h, AT, null).room() != room, "a new block has a new room");
        CompoundTag saved = PocketRooms.of(h.getLevel().getServer()).save(new CompoundTag(), h.getLevel().registryAccess());
        PocketRooms again = PocketRooms.load(saved, h.getLevel().registryAccess());
        PocketRooms.Room loaded = again.get(room.number);
        h.assertTrue(loaded.side(Direction.NORTH).items.getStackInSlot(0).getCount() == 3 && room.owner().equals(loaded.owner()), "and is saved");
        h.succeed();
    }

    /** Power from a cable outside drives what stands inside, though nobody is there. The chunk loads in real time, while ticks fly by. */
    @GameTest(template = "empty", batch = "pocket_rooms_run", timeoutTicks = 4000)
    public static void roomRunsWithoutPlayer(GameTestHelper h) {
        PocketRoomBlockEntity block = place(h, AT, null);
        PocketRooms.Room room = block.room();
        ServerLevel level = h.getLevel();
        room.build(level);
        room.energy.set(PocketRooms.WATTS);
        BlockPos beside = room.corner().offset(PocketRooms.OUTSIDE / 2, PocketRooms.OUTSIDE / 2, 1);
        level.setBlockAndUpdate(beside, ModBlocks.COPPER_CABLE.get().defaultBlockState());
        level.setBlockAndUpdate(beside.south(), ModBlocks.ACCUMULATOR.get().defaultBlockState());
        level.setBlockAndUpdate(beside, Block.updateFromNeighbourShapes(level.getBlockState(beside), level, beside));
        h.succeedWhen(() -> {
            if (h.getTick() % 20 == 0) {
                room.keepLoaded(level); // as the block does
            }
            h.assertTrue(level.shouldTickBlocksAt(ChunkPos.asLong(beside)), "is loaded");
            h.assertTrue(level.getBlockEntity(beside.south()) instanceof AccumulatorBlockEntity battery && battery.port.available() >= 100, "charges a battery at the port");
        });
    }
}
