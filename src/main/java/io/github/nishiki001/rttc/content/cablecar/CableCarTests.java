package io.github.nishiki001.rttc.content.cablecar;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.machine.Carrier;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** High up over the other tests, and gone afterwards. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CableCarTests {
    private static final BlockPos START = new BlockPos(3, 60, 3), PYLON = new BlockPos(15, 63, 5), END = new BlockPos(27, 60, 3);

    private CableCarTests() {}

    private static String tie(GameTestHelper h, BlockPos from, BlockPos to) {
        ItemStack rope = new ItemStack(ModItems.STEEL_ROPE.get());
        RopeItem.tie(h.getLevel(), rope, h.getBlockEntity(from), false);
        return RopeItem.tie(h.getLevel(), rope, h.getBlockEntity(to), false);
    }

    /** The line is longer than the test, and a cabin stands still where nothing is loaded. It stays so: other tests may stand in the same chunks. */
    private static void keepLoaded(GameTestHelper h) {
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(START.offset(-3, 0, -3))), new ChunkPos(h.absolutePos(END.offset(3, 0, 4)))).forEach(chunk -> {
            h.getLevel().setChunkForced(chunk.x, chunk.z, true);
            h.getLevel().getChunk(chunk.x, chunk.z);
        });
    }

    /** Two stations with a platform below each and a pylon between them. */
    private static CableCarStationBlockEntity build(GameTestHelper h) {
        keepLoaded(h);
        for (BlockPos station : new BlockPos[] {START, END}) {
            BlockPos.betweenClosed(station.offset(-3, -3, -3), station.offset(3, -3, 3)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
            h.setBlock(station, ModBlocks.CABLE_CAR_STATION.get());
        }
        h.setBlock(PYLON, ModBlocks.CABLE_PYLON.get());
        for (BlockPos end : new BlockPos[] {START, END}) {
            String tied = tie(h, PYLON, end);
            h.assertTrue(tied.equals("tied"), "should be tied, is " + tied);
        }
        return h.getBlockEntity(START);
    }

    private static void power(GameTestHelper h) {
        BlockPos boiler = START.west(2);
        h.setBlock(START.west(), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        h.setBlock(boiler, ModBlocks.BOILER.get());
        var tag = h.getBlockEntity(boiler).saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", 2000);
        h.getBlockEntity(boiler).loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static void clear(GameTestHelper h) {
        BlockPos.betweenClosed(START.offset(-3, -3, -3), END.offset(3, 5, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        h.getLevel().getEntities((Entity) null, h.getBounds().move(0, 60, 0).inflate(40, 8, 8), entity -> !(entity instanceof Player)).forEach(Entity::discard);
    }

    /** Four get in, no more. It goes over the pylon and leaves them on the other platform. */
    @GameTest(template = "empty", batch = "cable_car_pylon", timeoutTicks = 2000)
    public static void cableCarGoesOverAPylon(GameTestHelper h) {
        CableCarStationBlockEntity station = build(h);
        power(h);
        Cow[] cows = new Cow[5];
        CableCar[] other = new CableCar[1];
        double[] fastest = new double[1];
        for (int i = 0; i < cows.length; i++) {
            cows[i] = h.spawnWithNoFreeWill(EntityType.COW, START.offset(i - 2, -2, -2));
        }
        h.startSequence().thenWaitUntil(() -> {
            other[0] = h.<CableCarStationBlockEntity>getBlockEntity(END).waiting();
            h.assertTrue(station.waiting() != null && other[0] != null, "one should wait at each end");
        }).thenExecute(() -> {
            CableCar car = station.waiting();
            h.assertTrue(station.demand() == 0, "an empty one should wait");
            for (int i = 0; i < 4; i++) {
                h.assertTrue(car.board(cows[i]), "room for cow " + i);
            }
            h.assertFalse(car.board(cows[4]), "but not for a fifth");
            h.assertTrue(station.demand() == CableCarStationBlockEntity.POWER, "needs power now");
            h.startSequence().thenWaitUntil(() -> h.assertTrue(station.waiting() != car, "should leave")).thenExecute(() -> car.speed = 0.001) // as if the wheel had only just begun to turn
                    .thenWaitUntil(() -> h.assertTrue(h.relativeVec(car.position()).y > START.getY() - 0.5 && station.waiting() != car, "should go up, is at " + h.relativeVec(car.position()) + (car.stuck ? ", stuck" : ""))).thenWaitUntil(() -> {
                fastest[0] = Math.max(fastest[0], car.speed);
                h.assertTrue(!cows[0].isPassenger(), "should have arrived, is at " + h.relativeVec(car.position()));
                for (int i = 0; i < 4; i++) {
                    Vec3 place = h.relativeVec(cows[i].position());
                    h.assertTrue(place.distanceTo(END.below(2).getBottomCenter()) < 5 && cows[i].getHealth() == cows[i].getMaxHealth(), "cow " + i + " should be there, is at " + place);
                }
                CableCarStationBlockEntity end = h.getBlockEntity(END);
                h.assertTrue(station.demand() == 0 && end.waiting() == car && station.waiting() == other[0] && other[0] != null && !other[0].isRemoved(), "the two have changed places");
                h.assertTrue(fastest[0] > 0.1, "should have become as fast as the wheel, was at " + fastest[0]);
                h.assertTrue(h.getLevel().getEntitiesOfClass(CableCar.class, h.getBounds().move(0, 60, 0).inflate(40, 8, 8)).size() == 2, "and there are no others");
            }).thenExecute(() -> clear(h)).thenSucceed();
        });
    }

    /** Without power it waits; whoever logs out is back on the platform; without its rope it lets everybody out. */
    @GameTest(template = "empty", batch = "cable_car_power", timeoutTicks = 300)
    public static void cableCarWithoutPower(GameTestHelper h) {
        CableCarStationBlockEntity station = build(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        Vec3 before = h.absoluteVec(START.offset(1, -2, 1).getBottomCenter());
        player.setPos(before);
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, START.offset(-1, -2, 1));
        h.runAfterDelay(30, () -> {
            CableCar car = station.waiting();
            h.assertTrue(car.board(player) && car.board(cow), "both get in");
            h.runAfterDelay(CableCar.WAIT + 30, () -> {
                h.assertTrue(station.waiting() == car && player.getVehicle() == car, "still waits");
                Carrier.onLogout(new PlayerEvent.PlayerLoggedOutEvent(player));
                h.assertTrue(!player.isPassenger() && player.position().equals(before) && cow.getVehicle() == car, "back on the platform, and the cow stays");
                h.setBlock(PYLON, Blocks.AIR);
                h.assertTrue(car.isRemoved() && !cow.isPassenger() && station.others().isEmpty() && station.waiting() == null, "no rope, no cabin");
                h.runAfterDelay(25, () -> {
                    h.assertTrue(station.waiting() == null, "and no new one");
                    clear(h);
                    h.succeed();
                });
            });
        });
    }

    /** Over 30 pylons, up and down and round bends, with land loaded only around the cabin, as for somebody who rides in it. */
    @GameTest(template = "empty", batch = "long_cable_car", timeoutTicks = 60000)
    public static void cableCarGoesVeryFar(GameTestHelper h) {
        int pylons = 30, span = 55, view = 5;
        ServerLevel level = h.getLevel();
        List<BlockPos> posts = new ArrayList<>();
        for (int i = 0; i <= pylons + 1; i++) {
            boolean end = i == 0 || i == pylons + 1;
            posts.add(new BlockPos(3 + i * span, 60 + (end ? 0 : 10 + i % 4 * 7), 8000 + (end ? 0 : i % 2 * 15)));
        }
        Set<ChunkPos> loaded = new HashSet<>();
        for (int i = 0; i < posts.size(); i++) {
            BlockPos post = posts.get(i);
            boolean end = i == 0 || i == pylons + 1;
            if (end) {
                BlockPos.betweenClosed(post.offset(-3, -3, -3), post.offset(3, -3, 3)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
            }
            h.setBlock(post, end ? ModBlocks.CABLE_CAR_STATION.get() : ModBlocks.CABLE_PYLON.get());
            if (i > 0) {
                String tied = tie(h, posts.get(i - 1), post);
                h.assertTrue(tied.equals("tied"), "span " + i + " should be tied, is " + tied);
            }
        }
        BlockPos start = posts.getFirst(), last = posts.getLast();
        h.setBlock(start.west(), ModBlocks.MOTOR.get().defaultBlockState().setValue(DirectionalMachineBlock.FACING, Direction.EAST));
        look(h, loaded, h.absolutePos(start), view);
        Cow[] cow = new Cow[1];
        CableCar[] car = new CableCar[1];
        long[] times = new long[2];
        int[] alone = new int[1];
        h.startSequence()
                .thenWaitUntil(() -> {
                    h.assertTrue(level.isPositionEntityTicking(h.absolutePos(start)) && h.<CableCarStationBlockEntity>getBlockEntity(start).waiting() != null, "a cabin should wait");
                    car[0] = h.<CableCarStationBlockEntity>getBlockEntity(start).waiting();
                    h.assertTrue(level.getEntity(car[0].getUUID()) == car[0], "known");
                })
                .thenExecute(() -> {
                    cow[0] = h.spawnWithNoFreeWill(EntityType.COW, start.offset(0, -2, -2));
                    h.assertTrue(car[0].board(cow[0]), "gets in");
                    times[0] = h.getTick();
                })
                .thenWaitUntil(() -> {
                    if (h.getTick() - times[0] < CableCar.WAIT + 20) {
                        MotorBlockEntity motor = h.getBlockEntity(start.west());
                        motor.energy.set(motor.energy.capacity());
                    }
                    if (!car[0].isRemoved()) {
                        look(h, loaded, car[0].blockPosition(), view);
                    }
                    ChunkPos home = new ChunkPos(h.absolutePos(start));
                    alone[0] += level.getChunkSource().getChunkNow(home.x, home.z) == null ? 1 : 0;
                    h.assertTrue(!cow[0].isPassenger(), "still on its way at " + h.relativeVec(car[0].position()));
                })
                .thenExecute(() -> {
                    Vec3 place = h.relativeVec(cow[0].position());
                    h.assertTrue(place.distanceTo(last.below(2).getBottomCenter()) < 5 && cow[0].getHealth() == cow[0].getMaxHealth(), "should be at the other end, is at " + place);
                    h.assertTrue(alone[0] > 500, "nobody should need the first station any more, was gone for " + alone[0]);
                    cow[0].discard();
                    posts.forEach(post -> h.setBlock(post, Blocks.AIR));
                    h.setBlock(start.west(), Blocks.AIR);
                    for (BlockPos end : List.of(start, last)) {
                        BlockPos.betweenClosed(end.offset(-3, -3, -3), end.offset(3, -3, 3)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
                    }
                    loaded.forEach(c -> level.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }

    /** Only the land around that place is loaded now. */
    private static void look(GameTestHelper h, Set<ChunkPos> loaded, BlockPos at, int view) {
        ChunkPos middle = new ChunkPos(at);
        ChunkPos.rangeClosed(middle, view).filter(loaded::add).forEach(c -> h.getLevel().setChunkForced(c.x, c.z, true));
        loaded.removeIf(c -> c.getChessboardDistance(middle) > view && h.getLevel().setChunkForced(c.x, c.z, false));
    }

    @GameTest(template = "empty")
    public static void cableCarRopesHaveRules(GameTestHelper h) {
        h.setBlock(START, ModBlocks.CABLE_CAR_STATION.get());
        h.setBlock(PYLON, ModBlocks.CABLE_PYLON.get());
        BlockPos close = START.south(4), steep = START.offset(8, 12, 0), back = START.offset(1, 3, 7);
        for (BlockPos pos : new BlockPos[] {close, steep, back}) {
            h.setBlock(pos, ModBlocks.CABLE_PYLON.get());
        }
        h.assertTrue(tie(h, START, close).equals("too_close"), "too close");
        h.assertTrue(tie(h, START, steep).equals("too_steep"), "too steep");
        BlockPos wall = START.offset(6, 0, 2);
        h.setBlock(wall, Blocks.STONE);
        h.assertTrue(tie(h, START, PYLON).equals("in_the_way"), "a cabin would hit the wall");
        h.setBlock(wall, Blocks.AIR);
        String tied = tie(h, START, PYLON);
        h.assertTrue(tied.equals("tied"), "should be tied, is " + tied);
        h.assertTrue(tie(h, PYLON, back).equals("too_sharp"), "not back again");
        h.assertTrue(tie(h, close, START).equals("full"), "one rope at a station");
        for (BlockPos pos : new BlockPos[] {close, steep, back, PYLON, START}) {
            h.setBlock(pos, Blocks.AIR);
        }
        clear(h);
        h.assertEntityNotPresent(ModEntities.CABLE_CAR.get());
        h.succeed();
    }
}
