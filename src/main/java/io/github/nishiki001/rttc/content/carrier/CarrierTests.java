package io.github.nishiki001.rttc.content.carrier;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import io.github.nishiki001.rttc.registry.SavingTests;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CarrierTests {
    private static final String EMPTY = "empty";
    private static final BlockPos MOTOR = new BlockPos(2, 3, 3), FRAME = MOTOR.south();

    private CarrierTests() {}

    /** It points east along a rail, and has one frame. */
    private static CarrierMotorBlockEntity motor(GameTestHelper h) {
        h.setBlock(MOTOR, ModBlocks.CARRIER_MOTOR.get().defaultBlockState().setValue(CarrierMotorBlock.FACING, Direction.EAST));
        h.setBlock(FRAME, ModBlocks.CARRIER_FRAME.get());
        for (int x = 0; x < 6; x++) {
            h.setBlock(MOTOR.north().east(x), ModBlocks.CARRIER_RAIL.get().defaultBlockState().setValue(CarrierRailBlock.AXIS, Direction.Axis.X));
        }
        CarrierMotorBlockEntity motor = h.getBlockEntity(MOTOR);
        motor.energy.set(motor.energy.capacity());
        return motor;
    }

    private static boolean step(GameTestHelper h, BlockPos motor) {
        CarrierMotorBlockEntity entity = h.getBlockEntity(motor);
        return entity.step(h.getLevel(), entity.getBlockState().getValue(CarrierMotorBlock.FACING));
    }

    /** A barrel with something in it, a double chest by one half, and a door by one half. Nothing drops. */
    @GameTest(template = EMPTY, batch = "carrier_contents")
    public static void frameCarriesMachinesWithContents(GameTestHelper h) {
        motor(h);
        h.setBlock(FRAME.south(), Blocks.BARREL);
        h.<BarrelBlockEntity>getBlockEntity(FRAME.south()).setItem(5, new ItemStack(Items.DIAMOND, 7));
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
        h.setBlock(FRAME.above(), chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        BlockPos second = FRAME.above().relative(ChestBlock.getConnectedDirection(h.getBlockState(FRAME.above())));
        h.setBlock(second, chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        h.<ChestBlockEntity>getBlockEntity(second).setItem(0, new ItemStack(Items.EMERALD, 3));
        double before = h.<CarrierMotorBlockEntity>getBlockEntity(MOTOR).energy.energy();
        h.assertTrue(step(h, MOTOR) && step(h, MOTOR.east()), "two steps");
        BlockPos at = MOTOR.east(2);
        h.assertTrue(h.<BarrelBlockEntity>getBlockEntity(FRAME.south().east(2)).getItem(5).getCount() == 7, "the diamonds came along");
        h.assertTrue(h.<ChestBlockEntity>getBlockEntity(second.east(2)).getItem(0).getCount() == 3, "and the other half of the chest");
        h.assertTrue(h.getBlockState(MOTOR).isAir() && h.getBlockState(FRAME.south()).isAir() && h.getBlockState(second).isAir() || second.east(2).equals(FRAME.above()), "nothing stays behind");
        h.assertTrue(h.<CarrierMotorBlockEntity>getBlockEntity(at).energy.energy() == before - 2 * 5 * CarrierMotorBlockEntity.JOULES, "five blocks, two steps");
        h.assertTrue(h.getEntities(EntityType.ITEM).isEmpty(), "nothing drops");
        h.succeed();
    }

    /** Stone in the way, or something that can't move, and nothing happens at all. The ground stays where it is, and flowers give way. */
    @GameTest(template = EMPTY, batch = "carrier_obstacles")
    public static void frameStopsAtObstacles(GameTestHelper h) {
        motor(h);
        h.setBlock(FRAME.below(), Blocks.STONE);
        h.setBlock(FRAME.east(), Blocks.BRICKS);
        h.setBlock(FRAME.east(2), Blocks.STONE);
        Carried carried = Carried.find(h.getLevel(), h.absolutePos(MOTOR), Direction.EAST);
        h.assertTrue(carried.blocks().size() == 3 && carried.obstacle().equals(new Carried.Obstacle(Carried.Problem.IN_THE_WAY, h.absolutePos(FRAME.east(2)))), "not " + carried.obstacle());
        h.assertTrue(!step(h, MOTOR) && h.getBlockState(FRAME).is(ModBlocks.CARRIER_FRAME), "stays");
        h.setBlock(FRAME.east(2).below(), Blocks.GRASS_BLOCK);
        h.setBlock(FRAME.east(2), Blocks.POPPY);
        h.setBlock(FRAME.above(), ModBlocks.WORLD_ANCHOR.get());
        carried = Carried.find(h.getLevel(), h.absolutePos(MOTOR), Direction.EAST);
        h.assertTrue(carried.obstacle().problem() == Carried.Problem.STUCK, "an anchor holds");
        h.setBlock(FRAME.above(), Blocks.AIR);
        h.assertTrue(step(h, MOTOR), "the flower gives way");
        h.assertTrue(h.getBlockState(FRAME.below()).is(Blocks.STONE) && h.getBlockState(FRAME.east(2)).is(Blocks.BRICKS), "and the ground stays");
        h.<CarrierMotorBlockEntity>getBlockEntity(MOTOR.east()).energy.set(5);
        h.assertFalse(step(h, MOTOR.east()), "not without power");
        h.succeed();
    }

    /** No step without a rail beside it that goes the same way, and none beyond its end. The rail stays. */
    @GameTest(template = EMPTY, batch = "carrier_rail")
    public static void motorNeedsARail(GameTestHelper h) {
        motor(h);
        BlockPos rail = MOTOR.north();
        BlockState across = ModBlocks.CARRIER_RAIL.get().defaultBlockState().setValue(CarrierRailBlock.AXIS, Direction.Axis.Z);
        BlockState along = h.getBlockState(rail);
        h.setBlock(rail, across);
        h.assertTrue(problem(h, MOTOR) == Carried.Problem.NO_RAIL && !step(h, MOTOR), "that rail goes elsewhere");
        h.setBlock(rail, along);
        h.setBlock(rail.east(2), Blocks.AIR);
        h.assertTrue(step(h, MOTOR), "to the end");
        h.assertTrue(problem(h, MOTOR.east()) == Carried.Problem.END_OF_RAIL && !step(h, MOTOR.east()), "and not further");
        h.assertTrue(h.getBlockState(rail).equals(along) && h.getBlockState(rail.east()).equals(along), "the rail stays");
        h.setBlock(rail.east(2), along);
        h.assertTrue(step(h, MOTOR.east()), "it goes on");
        h.succeed();
    }

    private static Carried.Problem problem(GameTestHelper h, BlockPos motor) {
        return Carried.find(h.getLevel(), h.absolutePos(motor), Direction.EAST).obstacle().problem();
    }

    /** With a lever on it, it goes until something stops it. What a button has planned still happens, and a pig comes along. */
    @GameTest(template = EMPTY, batch = "carrier_signal", timeoutTicks = 200)
    public static void motorGoesWhileItHasASignal(GameTestHelper h) {
        motor(h);
        h.setBlock(FRAME.south(), Blocks.OAK_PLANKS);
        h.setBlock(FRAME.above(), Blocks.STONE_BUTTON.defaultBlockState().setValue(ButtonBlock.FACE, AttachFace.FLOOR));
        h.pressButton(FRAME.above());
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, FRAME.south().above());
        h.setBlock(MOTOR.above(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR));
        h.setBlock(MOTOR.east(4), Blocks.BEDROCK);
        h.runAfterDelay(4, () -> h.pullLever(MOTOR.above()));
        h.runAfterDelay(8, () -> h.assertTrue(h.getBlockState(FRAME.east().above()).getValue(ButtonBlock.POWERED), "the button came along, still pressed"));
        h.runAfterDelay(100, () -> {
            h.assertTrue(h.getBlockState(MOTOR.east(3)).is(ModBlocks.CARRIER_MOTOR), "it went up to the bedrock");
            BlockState button = h.getBlockState(FRAME.east(3).above());
            h.assertTrue(button.is(Blocks.STONE_BUTTON) && !button.getValue(ButtonBlock.POWERED), "the button has jumped out");
            double pigAt = pig.getX() - h.absolutePos(MOTOR).getX();
            h.assertTrue(pigAt > 3 && pigAt < 4 && pig.getY() >= h.absolutePos(FRAME).getY() + 0.9, "the pig rode along, to " + pigAt);
            h.succeed();
        });
    }

    /** One motor is enough for a gate: there with a signal, back without one. Another one that pulls the other way stops both. */
    @GameTest(template = EMPTY, batch = "carrier_back", timeoutTicks = 300)
    public static void motorComesBack(GameTestHelper h) {
        motor(h).comeBack(true);
        h.setBlock(MOTOR.west(), Blocks.STONE);
        h.setBlock(MOTOR.east(4), Blocks.STONE);
        BlockPos lever = MOTOR.above(), other = FRAME.south();
        h.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR));
        h.runAfterDelay(4, () -> h.pullLever(lever));
        h.runAfterDelay(90, () -> {
            h.assertBlockPresent(ModBlocks.CARRIER_MOTOR.get(), MOTOR.east(3));
            h.setBlock(other.east(3), ModBlocks.CARRIER_MOTOR.get().defaultBlockState().setValue(CarrierMotorBlock.FACING, Direction.WEST));
            h.setBlock(other.east(3).above(), Blocks.REDSTONE_BLOCK);
            h.assertTrue(problem(h, MOTOR.east(3)) == Carried.Problem.AGAINST, "two that pull against each other");
        });
        h.runAfterDelay(140, () -> {
            h.assertBlockPresent(ModBlocks.CARRIER_MOTOR.get(), MOTOR.east(3));
            h.setBlock(other.east(3).above(), Blocks.AIR);
            h.setBlock(other.east(3), Blocks.AIR);
            h.pullLever(lever.east(3));
        });
        h.runAfterDelay(230, () -> {
            h.assertBlockPresent(ModBlocks.CARRIER_MOTOR.get(), MOTOR);
            h.succeed();
        });
    }

    /** A cable that goes along lets go of the old neighbour, and finds the next one. */
    @GameTest(template = EMPTY, batch = "carrier_cable")
    public static void cablesConnectAgain(GameTestHelper h) {
        motor(h);
        BlockPos cable = FRAME.south();
        h.setBlock(cable.south(), ModBlocks.COPPER_CABLE.get());
        h.setBlock(cable, ModBlocks.COPPER_CABLE.get().defaultBlockState());
        h.setBlock(cable.south().east(2), ModBlocks.COPPER_CABLE.get());
        BooleanProperty south = PipeBlock.PROPERTY_BY_DIRECTION.get(Direction.SOUTH), north = PipeBlock.PROPERTY_BY_DIRECTION.get(Direction.NORTH);
        h.assertTrue(h.getBlockState(cable.south()).getValue(north), "connected at first");
        step(h, MOTOR);
        h.assertTrue(!h.getBlockState(cable.east()).getValue(south) && !h.getBlockState(cable.south()).getValue(north), "both let go");
        step(h, MOTOR.east());
        h.assertTrue(h.getBlockState(cable.east(2)).getValue(south) && h.getBlockState(cable.south().east(2)).getValue(north), "and found the next one");
        h.succeed();
    }

    /** As many as it can carry, and not one more. */
    @GameTest(template = EMPTY, batch = "carrier_most", timeoutTicks = 200)
    public static void carriesFiveHundredBlocks(GameTestHelper h) {
        BlockPos motor = new BlockPos(0, 20, 0);
        BlockPos.betweenClosed(motor, motor.offset(7, 7, 7)).forEach(pos -> h.setBlock(pos, pos.getX() % 2 == 0 ? ModBlocks.CARRIER_FRAME.get() : Blocks.BARREL));
        h.setBlock(motor, ModBlocks.CARRIER_MOTOR.get().defaultBlockState().setValue(CarrierMotorBlock.FACING, Direction.UP));
        BlockPos.betweenClosed(motor.offset(1, 0, 0), motor.offset(7, 0, 0)).forEach(pos -> h.setBlock(pos, ModBlocks.CARRIER_FRAME.get()));
        h.<CarrierMotorBlockEntity>getBlockEntity(motor).energy.set(20_000);
        for (int y = 0; y < 5; y++) {
            h.setBlock(motor.north().above(y), ModBlocks.CARRIER_RAIL.get());
        }
        for (int i = 0; i < 3; i++) {
            h.assertTrue(step(h, motor.above(i)), "should carry 512");
        }
        BlockPos extra = motor.offset(0, 11, 0);
        h.setBlock(extra, Blocks.BRICKS);
        h.assertTrue(Carried.find(h.getLevel(), h.absolutePos(motor.above(3)), Direction.UP).obstacle().problem() == Carried.Problem.TOO_MANY, "513 are too many");
        BlockPos.betweenClosed(motor.north(), motor.offset(7, 11, 7)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        h.succeed();
    }

    /** Dust, a repeater and a torch on top of frames tell their neighbours when they are placed. By then all must have the frame below them again. */
    @GameTest(template = EMPTY, batch = "carrier_redstone")
    public static void redstoneStaysOnTheFrames(GameTestHelper h) {
        motor(h);
        List<Block> parts = List.of(Blocks.REDSTONE_WIRE, Blocks.REPEATER, Blocks.REDSTONE_TORCH, Blocks.COMPARATOR);
        for (int way = 0; way < parts.size(); way++) {
            h.setBlock(FRAME.south(way / 2).east(way % 2), ModBlocks.CARRIER_FRAME.get());
            h.setBlock(FRAME.south(way / 2).east(way % 2).above(), parts.get(way));
        }
        h.setBlock(FRAME.below(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(step(h, MOTOR) && step(h, MOTOR.east()), "two steps");
        for (int way = 0; way < parts.size(); way++) {
            h.assertBlockPresent(parts.get(way), FRAME.south(way / 2).east(way % 2 + 2).above());
        }
        h.assertTrue(h.getEntities(EntityType.ITEM).isEmpty(), "nothing drops");
        h.succeed();
    }

    /** A comparator that stands still sees a full barrel come, and go. */
    @GameTest(template = EMPTY, batch = "carrier_comparator")
    public static void comparatorsNoticeWhatPasses(GameTestHelper h) {
        motor(h);
        BlockPos barrel = FRAME.south(), comparator = barrel.south().east();
        h.setBlock(barrel, Blocks.BARREL);
        for (int slot = 0; slot < 27; slot++) {
            h.<BarrelBlockEntity>getBlockEntity(barrel).setItem(slot, new ItemStack(Items.STICK, 64));
        }
        h.setBlock(comparator.below(), Blocks.STONE);
        h.setBlock(comparator, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.NORTH));
        h.assertTrue(step(h, MOTOR), "a step");
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(comparator, ComparatorBlock.POWERED, true);
            h.assertTrue(step(h, MOTOR.east()), "one more");
        });
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(comparator, ComparatorBlock.POWERED, false);
            h.succeed();
        });
    }

    /** Every block there is, also those of later: it is carried as it was, with what is in it, or it refuses. Nothing drops, and nothing breaks. */
    @GameTest(template = EMPTY, batch = "carrier_every_block", timeoutTicks = 400)
    public static void everyBlockComesAlongWhole(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        int carried = 0;
        BlockPos on = FRAME.above(), to = on.east();
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockPos.betweenClosed(MOTOR.offset(-1, -1, -1), MOTOR.offset(3, 3, 3)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.getEntities(EntityType.ITEM).forEach(Entity::discard);
            motor(h);
            BlockState state = block.defaultBlockState();
            if (state.isAir() || state.is(ModTags.CARRIERS_LET_GO) || state.canBeReplaced() || state.is(ModBlocks.CARRIER_MOTOR)) {
                continue;
            }
            try {
                h.setBlock(on, state);
                state = h.getBlockState(on);
                if (!state.canSurvive(h.getLevel(), h.absolutePos(on)) || !Block.updateFromNeighbourShapes(state, h.getLevel(), h.absolutePos(on)).is(block)) {
                    continue; // half a door, or a torch without a wall
                }
                BlockEntity machine = h.getLevel().getBlockEntity(h.absolutePos(on));
                if (machine != null) {
                    SavingTests.contents(machine, true);
                }
                CompoundTag before = machine == null ? null : machine.saveWithoutMetadata(h.getLevel().registryAccess());
                h.getEntities(EntityType.ITEM).forEach(Entity::discard);
                if (step(h, MOTOR)) {
                    carried++;
                    BlockEntity moved = h.getLevel().getBlockEntity(h.absolutePos(to));
                    CompoundTag after = moved == null ? null : moved.saveWithoutMetadata(h.getLevel().registryAccess());
                    if (!h.getBlockState(to).is(block)) {
                        wrong.add(block + " became " + h.getBlockState(to));
                    } else if (!Objects.equals(before, after)) {
                        wrong.add(block + ": " + before + " became " + after);
                    } else if (!h.getEntities(EntityType.ITEM).isEmpty()) {
                        wrong.add(block + " dropped something");
                    } else if (!h.getBlockState(on).isAir()) {
                        wrong.add(block + " left " + h.getBlockState(on));
                    }
                }
            } catch (RuntimeException | IllegalAccessException problem) {
                wrong.add(block + ": " + problem);
            }
        }
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.assertTrue(carried > 1000, "only " + carried + " can be carried");
        h.succeed();
    }
}
