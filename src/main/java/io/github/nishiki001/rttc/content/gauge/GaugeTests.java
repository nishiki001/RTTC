package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.machine.WallBoardBlock;
import java.util.List;
import javax.annotation.Nullable;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.network.chat.Component;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.GlobalPos;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GaugeTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BLOCK = new BlockPos(3, 1, 3), GAUGE = BLOCK.south();

    private GaugeTests() {}

    private static void hang(GameTestHelper h, int mark) {
        h.setBlock(GAUGE, ModBlocks.GAUGE.get().defaultBlockState().setValue(GaugeBlock.FACING, Direction.SOUTH).setValue(GaugeBlock.MARK, mark));
    }

    private static void fill(GameTestHelper h, int slots) {
        ChestBlockEntity chest = h.getBlockEntity(BLOCK);
        for (int i = 0; i < 27; i++) {
            chest.setItem(i, i < slots ? new ItemStack(Items.STONE, 64) : ItemStack.EMPTY);
        }
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void gaugeShowsHowFullAChestIs(GameTestHelper h) {
        h.setBlock(BLOCK, Blocks.CHEST);
        hang(h, 0);
        BlockPos wire = GAUGE.south();
        h.setBlock(wire.below(), Blocks.STONE);
        h.setBlock(wire, Blocks.REDSTONE_WIRE);
        h.runAfterDelay(13, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 0);
            fill(h, 14);
        });
        h.runAfterDelay(26, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 8);
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 8);
            h.assertTrue(h.getLevel().getBestNeighborSignal(h.absolutePos(BLOCK)) == 0, "should not power what it hangs on");
            fill(h, 27);
        });
        h.runAfterDelay(39, () -> {
            h.assertBlockProperty(GAUGE, GaugeBlock.LEVEL, 15);
            h.setBlock(BLOCK, Blocks.AIR);
            h.assertBlockNotPresent(ModBlocks.GAUGE.get(), GAUGE);
            h.killAllEntities();
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void gaugeWithAMarkIsASwitch(GameTestHelper h) {
        h.setBlock(BLOCK, Blocks.CHEST);
        hang(h, 2);
        fill(h, 12);
        BlockPos wire = GAUGE.south();
        h.setBlock(wire.below(), Blocks.STONE);
        h.setBlock(wire, Blocks.REDSTONE_WIRE);
        h.runAfterDelay(13, () -> {
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 0);
            fill(h, 14);
        });
        h.runAfterDelay(26, () -> {
            h.assertBlockProperty(wire, RedStoneWireBlock.POWER, 15);
            h.succeed();
        });
    }

    /** Each kind of machine tells it something, and a stone nothing. */
    @GameTest(template = EMPTY)
    public static void gaugeReadsMachines(GameTestHelper h) {
        h.setBlock(BLOCK, ModBlocks.ACCUMULATOR.get());
        StorePort port = (StorePort) h.getLevel().getCapability(ElectricPort.CAPABILITY, h.absolutePos(BLOCK), Direction.SOUTH);
        port.store().set(port.store().capacity() / 2);
        expect(h, 0.5, "accumulator");
        h.setBlock(BLOCK, ModBlocks.BOILER.get());
        expect(h, 0, "boiler");
        h.setBlock(BLOCK, ModBlocks.REACTOR.get());
        expect(h, 0, "reactor");
        h.setBlock(BLOCK, ModBlocks.WATER_WHEEL.get());
        expect(h, 0, "water wheel");
        h.setBlock(BLOCK, ModBlocks.COPPER_CABLE.get());
        expect(h, 0, "cable");
        h.setBlock(BLOCK, ModBlocks.FLUID_PIPE.get());
        expect(h, -1, "fluid pipe");
        h.setBlock(BLOCK, Blocks.STONE);
        expect(h, -1, "stone");
        h.assertTrue(Reading.level(0) == 0 && Reading.level(0.001) == 1 && Reading.level(0.999) == 14 && Reading.level(1) == 15, "scale");
        for (int signal = 2; signal <= 15; signal++) {
            h.assertTrue(Reading.level((signal - 1) / 14.0) == signal, "like a comparator at " + signal);
        }
        for (double mark = 0.25; mark <= 1; mark += 0.25) {
            h.assertTrue(Reading.level(mark - 0.001) < Reading.level(mark), "nothing below a mark counts: " + mark);
        }
        h.succeed();
    }

    private static void expect(GameTestHelper h, double part, String what) {
        Reading reading = Reading.of(h.getLevel(), h.absolutePos(BLOCK), Direction.SOUTH);
        h.assertTrue(part < 0 ? reading == null : reading != null && Math.abs(reading.part() - part) < 0.01, what + ": " + reading);
    }

    /** One on the chest, one on a wall that is linked to it. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void displayBoardsShowNearAndFar(GameTestHelper h) {
        BlockPos wall = new BlockPos(6, 2, 6), far = wall.north();
        h.setBlock(BLOCK, Blocks.CHEST);
        h.setBlock(wall, Blocks.STONE);
        fill(h, 27);
        h.setBlock(GAUGE, ModBlocks.DISPLAY_BOARD.get().defaultBlockState().setValue(GaugeBlock.FACING, Direction.SOUTH));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DISPLAY_BOARD.get(), 2));
        player.setShiftKeyDown(true);
        click(h, player, BLOCK, Direction.UP);
        h.assertTrue(player.getMainHandItem().has(ModDataComponents.LINK) && player.getMainHandItem().getCount() == 2, "should remember the chest");
        click(h, player, wall, Direction.NORTH);
        h.assertBlockPresent(ModBlocks.DISPLAY_BOARD.get(), far);
        h.assertFalse(player.getMainHandItem().has(ModDataComponents.LINK), "the next one starts anew");
        h.runAfterDelay(15, () -> {
            h.assertTrue(percent(h, GAUGE) == 100 && percent(h, far) == 100, "both should show 100, show " + percent(h, GAUGE) + " and " + percent(h, far));
            h.setBlock(BLOCK, Blocks.STONE);
        });
        h.runAfterDelay(30, () -> {
            h.assertTrue(percent(h, far) == DisplayBoardBlockEntity.NOTHING, "nothing to measure any more");
            h.succeed();
        });
    }

    /** One without a link joins the one beside it, one that hangs on something to measure doesn't, and when the first is gone the next one draws. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void displayBoardsJoin(GameTestHelper h) {
        BlockPos chest = new BlockPos(1, 2, 1), first = new BlockPos(4, 2, 5), second = first.west(), third = second.west();
        BlockPos.betweenClosed(1, 2, 6, 4, 2, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(third.south(), Blocks.CHEST);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DISPLAY_BOARD.get(), 3));
        player.setShiftKeyDown(true);
        click(h, player, chest, Direction.UP);
        click(h, player, first.south(), Direction.NORTH);
        player.setShiftKeyDown(false);
        click(h, player, second.south(), Direction.NORTH);
        h.setBlock(third, ModBlocks.DISPLAY_BOARD.get().defaultBlockState().setValue(GaugeBlock.FACING, Direction.NORTH));
        h.runAfterDelay(15, () -> {
            h.assertTrue(new WallBoardBlock.Size(2, 1).equals(size(h, first)) && size(h, second) == null, "two are one, not " + size(h, first) + " and " + size(h, second));
            h.assertTrue(new WallBoardBlock.Size(1, 1).equals(size(h, third)), "the one on the other chest stays alone, not " + size(h, third));
            h.setBlock(first, Blocks.AIR);
            h.runAfterDelay(15, () -> {
                h.assertTrue(new WallBoardBlock.Size(1, 1).equals(size(h, second)) && percent(h, second) == 0, "the second should draw now, " + size(h, second) + ", " + percent(h, second));
                h.succeed();
            });
        });
    }

    @Nullable
    private static WallBoardBlock.Size size(GameTestHelper h, BlockPos board) {
        return ((DisplayBoardBlockEntity) h.getBlockEntity(board)).size();
    }

    /** Letters turn past others and end at the right one, and those that stay the same don't move. */
    @GameTest(template = EMPTY)
    public static void flapsTurn(GameTestHelper h) {
        Flaps flaps = new Flaps();
        h.assertTrue(flaps.show(List.of("HOME 9"), 100) == 0, "a new board doesn't turn");
        h.assertTrue(flaps.show(List.of("HALT 8"), 200) == 4, "four letters change");
        Flaps.Row row = flaps.rows().getFirst();
        h.assertTrue(row.turned(0, 200) < 0 && row.letter(0, -1) == 'H', "the first stays");
        h.assertTrue(row.turned(1, 200) == 0 && row.letter(1, 0) == 'O', "begins with the old one");
        h.assertTrue(row.turned(5, 200 + Flaps.TURN) < 0 && row.letter(5, -1) == '8', "a digit needs one turn");
        for (int i = 0; i < row.length(); i++) {
            h.assertTrue(row.turned(i, 200 + 6 * Flaps.TURN) < 0 && row.letter(i, -1) == "HALT 8".charAt(i), "all of them end");
        }
        h.assertTrue(flaps.show(List.of("HALT 8", "MORE"), 300) == 0 && flaps.rows().size() == 2, "a larger one is new");
        h.succeed();
    }

    private static int percent(GameTestHelper h, BlockPos board) {
        return ((DisplayBoardBlockEntity) h.getBlockEntity(board)).percent();
    }

    private static void click(GameTestHelper h, Player player, BlockPos pos, Direction side) {
        BlockPos at = h.absolutePos(pos);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).relative(side, 0.5), side, at, false)));
    }

    @GameTest(template = EMPTY)
    public static void displayBoardRefusesFarLinks(GameTestHelper h) {
        h.setBlock(BLOCK, Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        for (GlobalPos link : new GlobalPos[] {GlobalPos.of(h.getLevel().dimension(), h.absolutePos(BLOCK).east(DisplayBoardItem.REACH + 5)), GlobalPos.of(Level.NETHER, h.absolutePos(BLOCK))}) {
            ItemStack stack = new ItemStack(ModItems.DISPLAY_BOARD.get());
            stack.set(ModDataComponents.LINK, link);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            click(h, player, BLOCK, Direction.SOUTH);
            h.assertBlockPresent(Blocks.AIR, GAUGE);
            h.assertTrue(stack.getCount() == 1 && !stack.has(ModDataComponents.LINK), "should forget it and stay in the hand");
        }
        h.succeed();
    }

    /** Nine become one, whichever comes last, a tenth stays small, and without one of them all are small again. */
    @GameTest(template = "empty")
    public static void stationClocksJoin(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 5, 5, 5, 5).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        var clock = ModBlocks.STATION_CLOCK.get().defaultBlockState().setValue(StationClockBlock.FACING, Direction.NORTH);
        BlockPos last = new BlockPos(3, 2, 4);
        BlockPos.betweenClosed(2, 2, 4, 4, 4, 4).forEach(pos -> {
            if (!pos.equals(last)) {
                h.setBlock(pos, clock);
            }
        });
        h.setBlock(new BlockPos(1, 2, 4), clock);
        h.assertBlockProperty(new BlockPos(3, 3, 4), StationClockBlock.PART, StationClockBlock.SMALL);
        h.setBlock(last, clock);
        // who looks at it looks south, so east is left
        h.assertBlockProperty(new BlockPos(4, 4, 4), StationClockBlock.PART, 1);
        h.assertBlockProperty(new BlockPos(3, 3, 4), StationClockBlock.PART, StationClockBlock.MIDDLE);
        h.assertBlockProperty(new BlockPos(2, 2, 4), StationClockBlock.PART, 9);
        h.assertBlockProperty(new BlockPos(1, 2, 4), StationClockBlock.PART, StationClockBlock.SMALL);
        h.setBlock(new BlockPos(4, 4, 5), Blocks.AIR); // the wall behind the first
        h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 4, 4));
        BlockPos.betweenClosed(2, 2, 4, 3, 4, 4).forEach(pos -> h.assertBlockProperty(pos, StationClockBlock.PART, StationClockBlock.SMALL));
        h.assertTrue(StationClockBlock.hours(0) == 6 && StationClockBlock.hours(6000) == 12 && StationClockBlock.hours(24000 * 5 + 18500) == 0.5F, "the time");
        h.succeed();
    }

    /** Counts from the first look on, whole stacks. */
    @GameTest(template = "empty")
    public static void gaugeCountsWhatGoesThroughAPipe(GameTestHelper h) {
        BlockPos pipe = new BlockPos(3, 2, 3);
        h.setBlock(pipe, ModBlocks.ITEM_PIPES.get(PipeMaterial.STONE).get());
        var entrance = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pipe), Direction.UP);
        entrance.insertItem(0, new ItemStack(Items.COBBLESTONE, 5), false);
        h.assertTrue(Reading.of(h.getLevel(), h.absolutePos(pipe)).part() == 0, "nobody asked before");
        entrance.insertItem(0, new ItemStack(Items.COBBLESTONE, 30), false);
        entrance.insertItem(0, new ItemStack(Items.COBBLESTONE, 30), false);
        h.assertTrue(Reading.of(h.getLevel(), h.absolutePos(pipe)).equals(new Reading(0.05, "60/m", Component.translatable("message.rttc.gauge.pipe", 60))), "60 items, not " + Reading.of(h.getLevel(), h.absolutePos(pipe)));
        h.succeed();
    }

    /** Six strokes when a new quarter of the day begins, twelve at noon, and none when it has only just begun to look. */
    @GameTest(template = "empty")
    public static void towerBellStrikesTheHours(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 3, 3);
        h.setBlock(pos, ModBlocks.TOWER_BELL.get().defaultBlockState().setValue(TowerBellBlock.STRIKES, true));
        TowerBellBlockEntity bell = h.getBlockEntity(pos);
        h.assertTrue(strokes(bell, 5) == 0, "has only just begun to look");
        h.assertTrue(strokes(bell, 6) == 6, "dawn");
        h.assertTrue(strokes(bell, 9) == 0, "nothing at nine");
        h.assertTrue(strokes(bell, 12) == 12, "noon");
        h.assertTrue(strokes(bell, 18) == 6, "evening");
        h.assertTrue(strokes(bell, 0) == 12, "midnight");
        bell.startOver();
        h.assertTrue(strokes(bell, 6) == 0, "starts over");
        h.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(pos, TowerBellBlock.POWERED, true);
        h.succeed();
    }

    /** Three calls when a part of the day begins, but none at midnight, and a pulse through the wall with each. */
    @GameTest(template = "empty")
    public static void cuckooCallsThreeTimesADay(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3), lamp = new BlockPos(3, 2, 5);
        h.setBlock(pos.south(), Blocks.STONE);
        h.setBlock(lamp, Blocks.REDSTONE_LAMP);
        h.setBlock(pos, ModBlocks.CUCKOO_CLOCK.get().defaultBlockState()); // looks north
        CuckooClockBlockEntity clock = h.getBlockEntity(pos);
        h.assertTrue(calls(clock, 5000) == 0, "has only just begun to look");
        h.assertTrue(calls(clock, 6100) == 3, "noon");
        h.assertTrue(calls(clock, 12000) == 0, "too early for bed");
        clock.look(12600);
        h.assertBlockProperty(lamp, RedstoneLampBlock.LIT, true);
        h.assertTrue(calls(clock, 12600) == 2, "dusk");
        h.assertBlockProperty(pos, CuckooClockBlock.OPEN, false);
        h.assertTrue(calls(clock, 18100) == 0, "midnight");
        h.assertTrue(calls(clock, 24000) == 3, "dawn");
        clock.look(30100);
        h.setBlock(pos, Blocks.AIR); // with the bird out
        h.succeedWhen(() -> h.assertBlockProperty(lamp, RedstoneLampBlock.LIT, false));
    }

    private static int calls(CuckooClockBlockEntity clock, long time) {
        int calls = 0;
        for (int i = 0; i < 10; i++) {
            boolean before = clock.getBlockState().getValue(CuckooClockBlock.OPEN);
            clock.look(time);
            calls += !before && clock.getBlockState().getValue(CuckooClockBlock.OPEN) ? 1 : 0;
        }
        return calls;
    }

    /** After twenty looks at the same hour. */
    private static int strokes(TowerBellBlockEntity bell, int hour) {
        int before = bell.rung();
        for (int i = 0; i < 20; i++) {
            bell.look(hour);
        }
        return bell.rung() - before;
    }
}
