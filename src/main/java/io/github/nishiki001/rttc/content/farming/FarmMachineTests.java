package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The harvester and the tree saw. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FarmMachineTests {
    private static final String EMPTY = "empty";

    private FarmMachineTests() {}

    /** The machine, with a steam engine on its east side. */
    private static void machine(GameTestHelper h, BlockPos pos, Block block, Direction facing) {
        h.setBlock(pos, block.defaultBlockState().setValue(FacingMachineBlock.FACING, facing));
        h.setBlock(pos.east(), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.WEST));
        h.setBlock(pos.east(2), ModBlocks.BOILER.get());
        BlockEntity boiler = h.getBlockEntity(pos.east(2));
        var tag = boiler.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", 2000);
        boiler.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static void wheat(GameTestHelper h, BlockPos pos, int age) {
        h.setBlock(pos.below(), Blocks.FARMLAND);
        h.setBlock(pos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age));
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void harvesterCutsAndReplants(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 4), ripe = new BlockPos(0, 2, 1), young = new BlockPos(3, 2, 3), cane = new BlockPos(1, 2, 5), melon = new BlockPos(5, 2, 6);
        wheat(h, ripe, 7);
        wheat(h, young, 3);
        h.setBlock(cane.below(2), Blocks.DIRT);
        h.setBlock(cane.below(2).west(), Blocks.WATER);
        h.setBlock(cane.below(), Blocks.SUGAR_CANE);
        h.setBlock(cane, Blocks.SUGAR_CANE);
        h.setBlock(melon.below(), Blocks.DIRT);
        h.setBlock(melon, Blocks.MELON);
        h.setBlock(at.north(), Blocks.CHEST);
        machine(h, at, ModBlocks.HARVESTER.get(), Direction.NORTH);
        ChestBlockEntity chest = h.getBlockEntity(at.north());
        h.runAfterDelay(110, () -> {
            h.assertBlockProperty(ripe, CropBlock.AGE, age -> age < 7, "should be planted again");
            h.assertBlockProperty(young, CropBlock.AGE, age -> age >= 3, "should leave young wheat alone");
            h.assertTrue(chest.countItem(Items.WHEAT) == 1, "one ripe wheat");
            h.assertBlockPresent(Blocks.SUGAR_CANE, cane.below());
            h.assertBlockPresent(Blocks.AIR, cane);
            h.assertBlockPresent(Blocks.AIR, melon);
            h.assertTrue(chest.countItem(Items.SUGAR_CANE) == 1 && chest.countItem(Items.MELON_SLICE) > 0, "cane and melon should be in the chest");
            h.succeed();
        });
    }

    /** The ears go, the plant in the water stays. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void harvesterCutsRiceEars(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 4, 4), rice = new BlockPos(2, 2, 3);
        h.setBlock(rice.below(), Blocks.FARMLAND);
        h.setBlock(rice, ModBlocks.RICE.get().defaultBlockState().setValue(RiceBlock.AGE, RiceBlock.MAX_AGE));
        h.setBlock(rice.above(), ModBlocks.RICE_EARS.get().defaultBlockState().setValue(RiceBlock.AGE, RiceBlock.MAX_AGE));
        machine(h, at, ModBlocks.HARVESTER.get(), Direction.NORTH);
        h.runAfterDelay(110, () -> {
            h.assertBlockPresent(ModBlocks.RICE.get(), rice);
            h.assertBlockProperty(rice, RiceBlock.AGE, RiceBlock.MAX_AGE);
            h.assertTrue(!h.getBlockState(rice.above()).is(ModBlocks.RICE_EARS.get()) || h.getBlockState(rice.above()).getValue(RiceBlock.AGE) < RiceBlock.MAX_AGE, "should cut the ears");
            h.succeed();
        });
    }

    private static final BlockPos TREE_SAW = new BlockPos(3, 2, 3), TRUNK = TREE_SAW.north();

    private static TreeSawBlockEntity treeSaw(GameTestHelper h) {
        h.setBlock(TRUNK.below(), Blocks.DIRT);
        for (int y = 0; y < 3; y++) {
            h.setBlock(TRUNK.above(y), Blocks.OAK_LOG);
        }
        h.setBlock(TREE_SAW.south(), Blocks.CHEST);
        machine(h, TREE_SAW, ModBlocks.TREE_SAW.get(), Direction.NORTH);
        return h.getBlockEntity(TREE_SAW);
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void treeSawFellsAndPlants(GameTestHelper h) {
        TreeSawBlockEntity saw = treeSaw(h);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(TRUNK.above(2).relative(side), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        }
        BlockPos kept = TRUNK.above(2).north(2);
        h.setBlock(kept, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2).setValue(LeavesBlock.PERSISTENT, true));
        var tag = saw.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.put("sapling", new ItemStack(Items.OAK_SAPLING).save(h.getLevel().registryAccess())); // leaves drop one only now and then
        saw.loadWithComponents(tag, h.getLevel().registryAccess());
        h.runAfterDelay(110, () -> {
            ChestBlockEntity chest = h.getBlockEntity(TREE_SAW.south());
            h.assertTrue(chest.countItem(Items.OAK_LOG) == 3, "should have 3 logs, has " + chest.countItem(Items.OAK_LOG));
            h.assertBlockPresent(Blocks.OAK_SAPLING, TRUNK);
            h.assertBlockPresent(Blocks.AIR, TRUNK.above(2).north());
            h.assertBlockPresent(Blocks.OAK_LEAVES, kept);
            h.assertTrue(saw.demand() == 0, "should need nothing without a tree");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void treeSawLeavesHousesAlone(GameTestHelper h) {
        checkStands(h, treeSaw(h));
    }

    /** One that grew against a log wall. */
    @GameTest(template = EMPTY)
    public static void treeSawLeavesTreesAtHousesAlone(GameTestHelper h) {
        TreeSawBlockEntity saw = treeSaw(h);
        h.setBlock(TRUNK.above(3), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        for (int x = 1; x < 4; x++) {
            h.setBlock(TRUNK.west(x), Blocks.OAK_LOG);
        }
        checkStands(h, saw);
    }

    private static void checkStands(GameTestHelper h, TreeSawBlockEntity saw) {
        h.runAfterDelay(100, () -> {
            h.assertBlockPresent(Blocks.OAK_LOG, TRUNK);
            h.assertTrue(saw.demand() == 0, "should not want to cut it");
            h.succeed();
        });
    }
}
