package io.github.nishiki001.rttc.multiblock;

import com.google.common.collect.Sets;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** The shared system, on a lopsided shape so a mirrored or wrongly turned pattern fails. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MultiblockTests {
    private static final String EMPTY = "empty";
    private static final MultiblockPattern LOPSIDED = MultiblockPattern.builder()
            .layer("G. ", "SCS")
            .layer("   ", "  G")
            .controller('C').block('S', () -> Blocks.STONE).block('G', () -> Blocks.GLASS).clear('.')
            .build();

    private MultiblockTests() {}

    @GameTest(template = EMPTY)
    public static void patternTurnsWithTheController(GameTestHelper h) {
        BlockPos controller = new BlockPos(3, 2, 3);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Direction back = facing.getOpposite(), right = back.getClockWise();
            BlockPos backLeft = controller.relative(back).relative(right.getOpposite());
            h.setBlock(backLeft, Blocks.GLASS);
            h.setBlock(controller.relative(right), Blocks.STONE);
            h.setBlock(controller.relative(right.getOpposite()), Blocks.STONE);
            h.setBlock(controller.relative(right).above(), Blocks.GLASS);
            BlockPos at = h.absolutePos(controller);
            // the test may be placed rotated, so turn the facing along with it
            Direction worldFacing = Direction.getNearest(h.absolutePos(controller.relative(facing)).subtract(at).getCenter().subtract(0.5, 0.5, 0.5));
            h.assertTrue(LOPSIDED.status(h.getLevel(), at, worldFacing) == MultiblockPattern.Status.FORMED, "should be formed facing " + facing);
            h.assertTrue(LOPSIDED.status(h.getLevel(), at, worldFacing.getClockWise()) == MultiblockPattern.Status.INCOMPLETE, "turned away " + facing);
            h.setBlock(controller.relative(back), Blocks.WATER);
            h.setBlock(backLeft, Blocks.AIR);
            var wrong = LOPSIDED.problems(h.getLevel(), at, worldFacing).stream().map(MultiblockPattern.Problem::pos).toList();
            h.assertTrue(wrong.size() == 2 && wrong.containsAll(List.of(h.absolutePos(backLeft), h.absolutePos(controller.relative(back)))),
                    "should report exactly the two wrong places, was " + wrong);
            for (BlockPos p : BlockPos.betweenClosed(controller.offset(-1, 0, -1), controller.offset(1, 1, 1))) {
                h.setBlock(p, Blocks.AIR);
            }
        }
        h.succeed();
    }

    /** Green and waxed copper is still copper, but cut copper is another block. */
    @GameTest(template = EMPTY)
    public static void copperMayWeather(GameTestHelper h) {
        MultiblockPattern pattern = MultiblockPattern.builder().layer("C").layer("B").controller('C').block('B', () -> Blocks.COPPER_BLOCK).build();
        BlockPos at = new BlockPos(2, 2, 2);
        for (Block copper : List.of(Blocks.COPPER_BLOCK, Blocks.EXPOSED_COPPER, Blocks.WEATHERED_COPPER, Blocks.OXIDIZED_COPPER, Blocks.WAXED_COPPER_BLOCK,
                Blocks.WAXED_EXPOSED_COPPER, Blocks.WAXED_WEATHERED_COPPER, Blocks.WAXED_OXIDIZED_COPPER)) {
            h.setBlock(at.above(), copper);
            h.assertTrue(pattern.status(h.getLevel(), h.absolutePos(at), Direction.NORTH) == MultiblockPattern.Status.FORMED, copper + " should do");
        }
        h.setBlock(at.above(), Blocks.CUT_COPPER);
        h.assertTrue(pattern.status(h.getLevel(), h.absolutePos(at), Direction.NORTH) == MultiblockPattern.Status.INCOMPLETE, "cut copper shouldn't");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void unloadedAndTooHighAreHandled(GameTestHelper h) {
        Level level = h.getLevel();
        BlockPos faraway = new BlockPos(20_000_000, 64, 20_000_000);
        h.assertTrue(LOPSIDED.status(level, faraway, Direction.NORTH) == MultiblockPattern.Status.UNLOADED, "unloaded chunks should be reported");
        h.assertFalse(level.hasChunk(faraway.getX() >> 4, faraway.getZ() >> 4), "checking must not load chunks");
        BlockPos top = h.absolutePos(new BlockPos(3, 2, 3)).atY(level.getMaxBuildHeight() - 1);
        h.assertTrue(LOPSIDED.problems(level, top, Direction.NORTH).size() == 4, "blocks above the world should count as missing");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void brokenPatternsAreRejected(GameTestHelper h) {
        for (MultiblockPattern.Builder bad : List.of(
                MultiblockPattern.builder().layer("SS").controller('C').block('S', () -> Blocks.STONE),
                MultiblockPattern.builder().layer("CC").controller('C'),
                MultiblockPattern.builder().layer("CX").controller('C'),
                MultiblockPattern.builder().layer("C ").layer("   ").controller('C'))) {
            try {
                bad.build();
            } catch (IllegalStateException expected) {
                continue;
            }
            h.fail("a broken pattern was accepted");
        }
        h.succeed();
    }

    /** Every real multiblock, also ones added later. */
    @GameTest(template = EMPTY)
    public static void multiblocksFitTheirJeiPage(GameTestHelper h) {
        int found = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof MultiblockController controller) {
                found++;
                for (MultiblockPattern size : controller.sizes()) {
                    var materials = Sets.union(Sets.union(size.materials().keySet(), size.alternatives()), size.options());
                    h.assertTrue(materials.size() <= MultiblockController.MAX_MATERIALS, block + " takes too many kinds of block: " + materials);
                    materials.forEach(m -> h.assertTrue(m.asItem() != Items.AIR, block + " takes " + m + ", which has no item"));
                }
                h.assertTrue(block.asItem() != Items.AIR, block + " has no item");
            }
        }
        h.assertTrue(found > 0, "the bloomery should be found");
        h.succeed();
    }

    /** The first two have no hatches, the last one only looks for them once it runs. */
    private static final Set<String> WITHOUT = Set.of("bloomery", "crucible", "cultivator");

    /** What is behind each place of its walls, with a number for each inventory and tank so that they can be told apart. */
    private static List<String> behind(GameTestHelper h, HatchedMultiblock machine, MultiblockPattern size, BlockPos at, Direction facing) {
        List<String> all = new ArrayList<>();
        Map<Object, Integer> numbers = new IdentityHashMap<>();
        size.forEach(h.absolutePos(at), facing, (pos, part) -> {
            IFluidHandler tank = machine.tankBehind(pos);
            IItemHandler items = machine.itemsBehind(pos);
            all.add((tank == null ? "-" : numbers.computeIfAbsent(tank, key -> numbers.size()) + ":" + tank.getTanks() + "x" + tank.getTankCapacity(0)) + " "
                    + (items == null ? "-" : numbers.computeIfAbsent(items, key -> numbers.size()) + ":" + items.getSlots()));
        });
        return all;
    }

    /** Every real multiblock with hatches: each of them leads to the same inside, wherever its front looks. */
    @GameTest(template = "empty", batch = "hatches", timeoutTicks = 400)
    public static void hatchesTurnWithTheController(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 45, 3);
        List<String> wrong = new ArrayList<>(), none = new ArrayList<>();
        int found = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof MultiblockController controller) || !block.defaultBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                continue;
            }
            MultiblockPattern size = controller.multiblock();
            List<String> north = null;
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                size.forEach(h.absolutePos(at), facing, (pos, part) -> h.getLevel().setBlock(pos, part.block() == null ? Blocks.AIR.defaultBlockState() : part.block().get().defaultBlockState(), Block.UPDATE_CLIENTS));
                h.setBlock(at, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
                if (h.getLevel().getBlockEntity(h.absolutePos(at)) instanceof HatchedMultiblock machine) {
                    List<String> now = behind(h, machine, size, at, facing);
                    if (north == null) {
                        north = now;
                        found++;
                        if (!WITHOUT.contains(BuiltInRegistries.BLOCK.getKey(block).getPath()) && now.stream().allMatch("- -"::equals)) {
                            none.add(block.toString());
                        }
                    } else if (!now.equals(north)) {
                        wrong.add(block + " facing " + facing);
                    }
                }
                size.forEach(h.absolutePos(at), facing, (pos, part) -> h.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
                h.setBlock(at, Blocks.AIR);
            }
        }
        h.assertTrue(wrong.isEmpty() && none.isEmpty(), "differ: " + wrong + ", nothing behind any: " + none + " of " + found);
        h.succeed();
    }

    /** A hatch looks like the wall that it is in, whichever was there first, and follows when that changes. */
    @GameTest(template = "empty")
    public static void hatchesLookLikeTheirWall(GameTestHelper h) {
        BlockPos hatch = new BlockPos(3, 2, 3);
        for (Block block : List.of(ModBlocks.ENERGY_HATCH.get(), ModBlocks.FLUID_HATCH.get(), ModBlocks.ITEM_HATCH.get())) {
            h.setBlock(hatch, block);
            HatchWall own = h.getBlockState(hatch).getValue(HatchWall.WALL);
            for (HatchWall wall : HatchWall.values()) {
                h.setBlock(hatch.east(), wall.block());
                h.setBlock(hatch.west(), wall.block());
                h.setBlock(hatch.above(), Blocks.STONE);
                h.assertBlockProperty(hatch, HatchWall.WALL, wall);
            }
            h.setBlock(hatch.above(), ModBlocks.MACHINE_CASING.get()); // one against two
            h.assertBlockProperty(hatch, HatchWall.WALL, HatchWall.WHITE_CONCRETE);
            h.setBlock(hatch.west(), Blocks.AIR);
            h.setBlock(hatch.east(), Blocks.AIR);
            h.assertBlockProperty(hatch, HatchWall.WALL, HatchWall.MACHINE_CASING);
            h.setBlock(hatch.above(), Blocks.AIR);
            h.assertBlockProperty(hatch, HatchWall.WALL, HatchWall.MACHINE_CASING);
            h.assertTrue(own != HatchWall.WHITE_CONCRETE, "metal by itself");
            h.setBlock(hatch, Blocks.AIR);
        }
        h.succeed();
    }
}
