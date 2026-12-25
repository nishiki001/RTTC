package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.RoadCar;
import io.github.nishiki001.rttc.content.road.Trailer;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Far from the others: a gate is larger than the place of a test. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WarpGateTests {
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE, ENERGY = 20_000_000;

    private WarpGateTests() {}

    /** A whole one, with a floor 13 blocks to each side. Its chunks stay loaded until {@link #remove}. */
    private static WarpGateBlockEntity gate(ServerLevel level, BlockPos at, Direction facing) {
        chunks(at).forEach(c -> level.setChunkForced(c.x, c.z, true));
        BlockPos.betweenClosed(at.offset(-13, 0, -13), at.offset(13, 10, 13)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET));
        BlockPos.betweenClosed(at.offset(-13, -1, -13), at.offset(13, -1, 13)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), QUIET));
        WarpGateBlock.PATTERN.forEach(at, facing, (pos, part) -> level.setBlock(pos, part.block() == null ? Blocks.AIR.defaultBlockState() : part.block().get().defaultBlockState(), QUIET));
        level.setBlock(at, ModBlocks.WARP_GATE.get().defaultBlockState().setValue(WarpGateBlock.FACING, facing), QUIET);
        return (WarpGateBlockEntity) level.getBlockEntity(at);
    }

    private static Stream<ChunkPos> chunks(BlockPos at) {
        return ChunkPos.rangeClosed(new ChunkPos(at), 2);
    }

    private static void remove(ServerLevel level, BlockPos at) {
        level.setBlock(at, Blocks.AIR.defaultBlockState(), QUIET);
        level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(30), e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
        chunks(at).forEach(c -> level.setChunkForced(c.x, c.z, false));
    }

    /** By hand, as a player does it: the click must not end at the gate's screen. */
    private static void link(ServerPlayer player, BlockPos... gates) {
        ItemStack tool = ModItems.LINKING_TOOL.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        for (BlockPos gate : gates) {
            player.gameMode.useItemOn(player, player.serverLevel(), tool, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(gate), Direction.NORTH, gate, false));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static Vec3 middle(WarpGateBlockEntity gate) {
        return WarpGateBlock.middle(gate.getBlockPos(), gate.getBlockState().getValue(WarpGateBlock.FACING));
    }

    /** In blocks in front of it; behind it is less than 0. */
    private static double ahead(WarpGateBlockEntity gate, Entity entity) {
        return entity.position().subtract(middle(gate)).dot(Vec3.atLowerCornerOf(gate.getBlockState().getValue(WarpGateBlock.FACING).getNormal()));
    }

    private static Pig pig(ServerLevel level, Vec3 at) {
        Pig pig = EntityType.PIG.create(level);
        pig.setNoAi(true);
        pig.moveTo(at.x, at.y, at.z, 0, 0);
        level.addFreshEntity(pig);
        return pig;
    }

    private static void done(GameTestHelper h, ServerPlayer player) {
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** It needs somebody near and power in one of the two; a car comes out with its driver and its trailer, turned with the gate. */
    @GameTest(template = "empty", batch = "warp_gate", timeoutTicks = 500)
    public static void warpGateIsADoor(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos a = h.absolutePos(BlockPos.ZERO).offset(0, 0, 9600).atY(60), b = a.offset(0, 0, 64);
        WarpGateBlockEntity from = gate(level, a, Direction.NORTH), to = gate(level, b, Direction.EAST);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        Vec3 before = middle(from).add(0, 0, -6);
        player.teleportTo(before.x, before.y, before.z);
        link(player, a, b);
        h.assertTrue(b.equals(from.target() == null ? null : from.target().pos()) && a.equals(to.target() == null ? null : to.target().pos()), "the tool should link them");
        h.runAfterDelay(60, () -> {
            h.assertTrue(!from.isOpen() && !to.isOpen(), "without power it should stay closed");
            to.energy.set(ENERGY);
            Pig waiting = pig(level, middle(from));
            h.runAfterDelay(60, () -> {
                h.assertTrue(from.isOpen() && to.isOpen(), "power in the other one should be enough");
                h.assertTrue(to.energy.energy() < ENERGY && from.energy.energy() == 0, "only one of them pays");
                double out = ahead(to, waiting);
                h.assertTrue(out > 1 && out < 4, "the pig should have come out at the front, is " + out + " ahead");
                RoadCar car = VehicleItem.at(ModEntities.ROAD_CAR.get(), level, middle(from).add(1, 0, -0.95), 0); // drives south, into its front
                Trailer trailer = VehicleItem.at(ModEntities.TRAILER.get(), level, car.position().add(0, 0, -2.9), 0);
                level.addFreshEntity(car);
                level.addFreshEntity(trailer);
                h.assertTrue("on".equals(trailer.toggle()), "should be hitched");
                player.startRiding(car, true);
                h.runAfterDelay(3, () -> {
                    double there = ahead(to, car);
                    h.assertTrue(there > 1 && there < 8 && player.getVehicle() == car, "the car should be there with its driver, is " + there + " ahead");
                    h.assertTrue(Math.abs(car.getYRot() - Direction.EAST.toYRot()) % 360 < 1, "it should look away from the gate, looks to " + car.getYRot());
                    h.assertTrue(Math.abs(car.getZ() - middle(to).z + 1) < 0.2, "and keep to its own left, is at " + (car.getZ() - middle(to).z));
                    h.assertTrue(trailer.distanceTo(car) < 4 && "off".equals(trailer.toggle()), "the trailer should still hang on it");
                    player.stopRiding();
                    player.teleportTo(before.x, before.y, before.z - 100);
                    h.runAfterDelay(60, () -> {
                        h.assertTrue(!from.isOpen() && !to.isOpen(), "with nobody near it should close");
                        remove(level, a);
                        remove(level, b);
                        done(h, player);
                    });
                });
            });
        });
    }

    /** To another dimension, with something in the way, with a hole in the ring, and when the other one is gone. */
    @GameTest(template = "empty", batch = "warp_gate_far", timeoutTicks = 700)
    public static void warpGateLeadsToOtherWorlds(GameTestHelper h) {
        ServerLevel level = h.getLevel(), nether = level.getServer().getLevel(Level.NETHER);
        BlockPos a = h.absolutePos(BlockPos.ZERO).offset(0, 0, 9600).atY(60), b = a.atY(70);
        WarpGateBlockEntity from = gate(level, a, Direction.NORTH), to = gate(nether, b, Direction.WEST);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        Vec3 before = middle(from).add(0, 0, -6);
        player.teleportTo(before.x, before.y, before.z);
        from.setTarget(GlobalPos.of(nether.dimension(), b));
        to.setTarget(GlobalPos.of(level.dimension(), a));
        from.energy.set(ENERGY);
        BlockPos wall = BlockPos.containing(middle(to)).west(2);
        BlockPos.betweenClosed(wall.offset(-1, 0, -5), wall.offset(0, 2, 5)).forEach(pos -> nether.setBlock(pos, Blocks.STONE.defaultBlockState(), QUIET));
        h.runAfterDelay(80, () -> {
            h.assertTrue(from.isOpen() && to.isOpen(), "should be open");
            Pig pig = pig(level, middle(from));
            h.runAfterDelay(10, () -> {
                h.assertTrue(!pig.isRemoved() && pig.position().closerThan(middle(from), 0.5), "a wall over there should keep it here");
                BlockPos.betweenClosed(wall.offset(-1, 0, -5), wall.offset(0, 2, 5)).forEach(pos -> nether.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET));
                h.runAfterDelay(10, () -> {
                    List<Pig> there = nether.getEntitiesOfClass(Pig.class, new AABB(b).inflate(12));
                    h.assertTrue(pig.isRemoved() && there.size() == 1 && ahead(to, there.getFirst()) > 1, "it should be in the Nether, there are " + there.size());
                    BlockPos shell = a.below();
                    level.setBlock(shell, Blocks.AIR.defaultBlockState(), QUIET);
                    h.runAfterDelay(60, () -> {
                        h.assertTrue(!from.isOpen() && !to.isOpen(), "with a hole in it, it should close");
                        level.setBlock(shell, ModBlocks.TITANIUM_SHELL.get().defaultBlockState(), QUIET);
                        nether.setBlock(b, Blocks.AIR.defaultBlockState(), QUIET);
                        h.runAfterDelay(140, () -> {
                            h.assertTrue(!from.isOpen() && from.target() == null, "it should forget one that is gone");
                            remove(level, a);
                            remove(nether, b);
                            done(h, player);
                        });
                    });
                });
            });
        });
    }

    @GameTest(template = "empty", batch = "recall_device")
    public static void recallDeviceBringsHome(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos a = h.absolutePos(BlockPos.ZERO).offset(0, 0, 9600).atY(60), shell = a.below();
        WarpGateBlockEntity gate = gate(level, a, Direction.NORTH);
        GlobalPos home = GlobalPos.of(level.dimension(), a);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 far = h.absoluteVec(new Vec3(4, 2, 4));
        player.teleportTo(far.x, far.y, far.z);
        ItemStack device = ModItems.RECALL_DEVICE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, device);
        device.use(level, player, InteractionHand.MAIN_HAND);
        h.assertFalse(player.isUsingItem(), "not before it knows where to");
        player.gameMode.useItemOn(player, level, device, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(a), Direction.NORTH, a, false));
        h.assertTrue(home.equals(device.get(ModDataComponents.LINK)), "should be linked, and not open the gate's screen");
        device.use(level, player, InteractionHand.MAIN_HAND);
        h.assertFalse(player.isUsingItem(), "not without power");
        EnergyItem.full(device);
        device.use(level, player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.isUsingItem(), "should work now");
        player.stopUsingItem();
        BlockState whole = level.getBlockState(shell);
        level.setBlock(shell, Blocks.AIR.defaultBlockState(), QUIET);
        h.assertTrue("message.rttc.warp_gate.blocked".equals(RecallDeviceItem.go(player, home)) && player.position().closerThan(far, 1), "not to a broken ring");
        level.setBlock(shell, whole, QUIET);
        h.assertTrue(RecallDeviceItem.go(player, home) == null && ahead(gate, player) > 1 && player.position().closerThan(middle(gate), 3), "home, is at " + player.position());
        remove(level, a);
        h.assertTrue("message.rttc.linking_tool.gone".equals(RecallDeviceItem.go(player, home)), "gone");
        done(h, player);
    }
}
