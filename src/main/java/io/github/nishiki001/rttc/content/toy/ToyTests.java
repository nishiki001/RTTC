package io.github.nishiki001.rttc.content.toy;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.toy.ToyRailsBlock.Track;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ToyTests {
    private static final String EMPTY = "empty";

    /** As a player lays them, who always looks the same way. */
    private static void lay(GameTestHelper h, Player player, int... xz) {
        for (int i = 0; i < xz.length; i += 2) {
            BlockPos pos = new BlockPos(xz[i], 2, xz[i + 1]);
            h.setBlock(pos.below(), Blocks.STONE);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(h.absolutePos(pos)), Direction.UP, h.absolutePos(pos), false);
            h.setBlock(pos, ModBlocks.TOY_RAILS.get().getStateForPlacement(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, ModItems.TOY_RAILS.toStack(), hit)));
        }
    }

    private static Track track(GameTestHelper h, int x, int z) {
        return h.getBlockState(new BlockPos(x, 2, z)).getValue(ToyRailsBlock.TRACK);
    }

    private static ToyLine line(GameTestHelper h, int x, int z) {
        return ToyLine.from(h.getLevel(), h.absolutePos(new BlockPos(x, 2, z)));
    }

    private static void use(GameTestHelper h, Player player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.useBlock(pos, player);
    }

    /** A ring laid one after the other joins, and a train goes round without a jump. */
    @GameTest(template = EMPTY)
    public static void toyRailsMakeARing(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        lay(h, player, 1, 1, 2, 1, 3, 1, 4, 1, 4, 2, 4, 3, 3, 3, 2, 3, 1, 3, 1, 2);
        h.assertTrue(track(h, 1, 1) == Track.SOUTH_EAST && track(h, 4, 1) == Track.SOUTH_WEST && track(h, 4, 3) == Track.NORTH_WEST && track(h, 1, 3) == Track.NORTH_EAST && track(h, 2, 1) == Track.EAST_WEST, "four curves");
        ToyLine line = line(h, 2, 1);
        h.assertTrue(line.isRing() && line.rails() == 10 && Math.abs(line.length() - 6 - Math.PI) < 1.0E-6, "a ring of ten, not " + line.rails());
        Vec3 last = line.at(0, 0, 1.5);
        for (double driven = 0.05; driven < 2 * line.length(); driven += 0.05) {
            Vec3 now = line.at(driven, 0, 1.5);
            h.assertTrue(Math.abs(now.distanceTo(last) - 0.05) < 0.002, "even steps, not " + now.distanceTo(last) + " after " + driven);
            last = now;
        }
        h.assertTrue(line.at(1, 0, 1.5).distanceTo(line.at(1 + line.length(), 0, 1.5)) < 1.0E-6, "round and round");
        h.succeed();
    }

    /** As many rails as a line can have, and two more. */
    @GameTest(template = EMPTY, batch = "toy_long", timeoutTicks = 400)
    public static void longestToyRing(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos corner = h.absolutePos(new BlockPos(0, 30, 3600));
        for (int wide : new int[] {65, 66}) { // of 64 x 64 blocks around, and of one more
            int high = 65;
            for (boolean lays : new boolean[] {true, false}) {
                for (int x = 0; x < wide; x++) {
                    for (int z = 0; z < high; z++) {
                        if (x > 0 && x < wide - 1 && z > 0 && z < high - 1) {
                            continue;
                        }
                        Track track = z == 0 ? x == 0 ? Track.SOUTH_EAST : x == wide - 1 ? Track.SOUTH_WEST : Track.EAST_WEST
                                : z == high - 1 ? x == 0 ? Track.NORTH_EAST : x == wide - 1 ? Track.NORTH_WEST : Track.EAST_WEST : Track.NORTH_SOUTH;
                        level.setBlock(corner.offset(x, 0, z), lays ? ModBlocks.TOY_RAILS.get().defaultBlockState().setValue(ToyRailsBlock.TRACK, track) : Blocks.AIR.defaultBlockState(),
                                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
                if (lays) {
                    ToyLine line = ToyLine.from(level, corner);
                    h.assertTrue(line.isRing() == (wide == 65) && line.rails() == ToyLine.LONGEST, wide + ": ring " + line.isRing() + ", rails " + line.rails());
                }
            }
        }
        h.succeed();
    }

    /** On a line with ends it turns back, and no car leaves the rails. Without rails below, they fall. */
    @GameTest(template = EMPTY)
    public static void toyTrainGoesUpAndDown(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        lay(h, player, 2, 2, 3, 2, 4, 2, 5, 2, 5, 3);
        ToyLine line = line(h, 4, 2);
        h.assertTrue(!line.isRing() && line.rails() == 5, "five rails, not " + line.rails());
        double most = 0;
        for (double driven = 0; driven < 30; driven += 0.1) {
            for (double behind : new double[] {0, 0.75, 1.5}) {
                Vec3 now = line.at(driven, behind, 1.5);
                h.assertTrue(h.getBlockState(BlockPos.containing(h.relativeVec(now))).is(ModBlocks.TOY_RAILS) || now.distanceTo(line.at(driven + 0.1, behind, 1.5)) < 0.11, "off the rails after " + driven);
            }
            most = Math.max(most, line.at(driven, 0, 1.5).distanceTo(line.at(0, 0, 1.5)));
        }
        h.assertTrue(most > 1.5, "should use all of the line, " + most);
        ToyLine tiny = line(h, 2, 2);
        h.assertTrue(tiny.rails() == 5, "the same from its end");
        lay(h, player, 1, 6);
        ToyLine one = line(h, 1, 6);
        h.assertTrue(one.rails() == 1 && one.at(5, 0, 1.5).distanceTo(one.at(9, 0, 1.5)) < 1.0E-6, "stands on a single one");
        h.setBlock(new BlockPos(3, 1, 2), Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 2));
        h.assertTrue(line(h, 4, 2).rails() == 3, "the line is shorter now");
        h.succeed();
    }

    /** An eight: over the crossing it goes straight on. */
    @GameTest(template = EMPTY)
    public static void toyRailsCross(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        lay(h, player, 3, 2, 3, 4, 2, 3, 4, 3, 3, 3);
        h.assertTrue(track(h, 3, 3) == Track.CROSS && track(h, 3, 2) == Track.NORTH_SOUTH && track(h, 2, 3) == Track.EAST_WEST, "a crossing");
        h.assertTrue(line(h, 3, 2).rails() == 3 && line(h, 2, 3).rails() == 3, "two lines");
        lay(h, player, 4, 2);
        lay(h, player, 2, 4);
        ToyLine line = line(h, 4, 2);
        h.assertTrue(line.isRing() && line.rails() == 8, "one eight, not " + line.rails() + " " + line.isRing());
        h.succeed();
    }

    /** Put on, painted, stopped by redstone, saved, and taken off again. */
    @GameTest(template = EMPTY)
    public static void toyTrainIsPutOnRails(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = new BlockPos(3, 2, 3);
        lay(h, player, 3, 3, 4, 3);
        h.assertTrue(h.getLevel().getBlockEntity(h.absolutePos(pos)) == null, "only a train needs one");
        use(h, player, pos, ModItems.TOY_TRAIN.toStack());
        ToyTrainBlockEntity train = h.getBlockEntity(pos);
        h.assertTrue(player.getMainHandItem().isEmpty() && train.colour() == DyeColor.RED, "on the rails");
        use(h, player, pos, new ItemStack(Items.BLUE_DYE));
        h.assertTrue(train.colour() == DyeColor.BLUE, "blue");
        h.runAfterDelay(10, () -> {
            h.assertTrue(Math.abs(train.driven(0) - 10 * ToyTrainBlockEntity.SPEED) < 0.08, "drives, is at " + train.driven(0));
            h.setBlock(pos.below(), Blocks.REDSTONE_BLOCK);
            double at = train.driven(0);
            h.runAfterDelay(10, () -> {
                h.assertTrue(train.driven(0.5F) == at, "redstone stops it");
                ToyTrainBlockEntity loaded = new ToyTrainBlockEntity(train.getBlockPos(), train.getBlockState());
                loaded.setLevel(h.getLevel());
                loaded.loadWithComponents(train.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
                h.assertTrue(loaded.driven(0) == at && loaded.colour() == DyeColor.BLUE, "is saved");
                h.setBlock(pos.below(), Blocks.STONE);
                h.runAfterDelay(5, () -> {
                    h.assertTrue(train.driven(0) > at && train.driven(0) < at + 1, "goes on from there");
                    player.setShiftKeyDown(true);
                    use(h, player, pos, ItemStack.EMPTY);
                    ItemStack item = player.getMainHandItem();
                    h.assertTrue(item.is(ModItems.TOY_TRAIN) && item.get(DataComponents.BASE_COLOR) == DyeColor.BLUE, "blue in the hand, not " + item);
                    h.assertTrue(h.getLevel().getBlockEntity(h.absolutePos(pos)) == null && !h.getBlockState(pos).getValue(ToyRailsBlock.TRAIN), "gone from the rails");
                    player.setShiftKeyDown(false);
                    use(h, player, pos, item);
                    h.setBlock(pos.below(), Blocks.AIR);
                    h.assertItemEntityCountIs(ModItems.TOY_TRAIN.get(), pos, 2, 1);
                    h.succeed();
                });
            });
        });
    }
}
