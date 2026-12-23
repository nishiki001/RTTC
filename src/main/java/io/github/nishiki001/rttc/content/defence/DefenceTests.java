package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DefenceTests {
    private static final String EMPTY = "empty";
    private static final BlockPos FLOOR = new BlockPos(3, 1, 3), PLACE = FLOOR.above();

    private DefenceTests() {}

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void barbedWireHurts(GameTestHelper h) {
        h.setBlock(FLOOR, Blocks.STONE);
        h.setBlock(PLACE, ModBlocks.BARBED_WIRE.get());
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, PLACE);
        h.succeedWhen(() -> h.assertTrue(cow.getHealth() < cow.getMaxHealth() - 1, "should hurt more than once"));
    }

    /** Not under a careful cow; under the next one, and only once. The floor stays. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void landMineSparesTheCareful(GameTestHelper h) {
        h.setBlock(FLOOR, Blocks.DIRT);
        h.setBlock(PLACE, ModBlocks.LAND_MINE.get());
        Cow careful = h.spawnWithNoFreeWill(EntityType.COW, PLACE);
        careful.setShiftKeyDown(true);
        h.runAfterDelay(10, () -> {
            h.assertBlockPresent(ModBlocks.LAND_MINE.get(), PLACE);
            careful.setShiftKeyDown(false);
        });
        h.runAfterDelay(20, () -> {
            h.assertBlockPresent(Blocks.AIR, PLACE);
            h.assertBlockPresent(Blocks.DIRT, FLOOR);
            h.assertTrue(careful.getHealth() < careful.getMaxHealth(), "should be hurt");
            h.succeed();
        });
    }

    /** One by redstone, and one that loses the ground: that one doesn't go off. */
    @GameTest(template = EMPTY)
    public static void landMineHearsRedstone(GameTestHelper h) {
        h.setBlock(FLOOR, Blocks.STONE);
        h.setBlock(PLACE, ModBlocks.LAND_MINE.get());
        h.setBlock(PLACE.east(), Blocks.REDSTONE_BLOCK);
        h.assertBlockPresent(Blocks.AIR, PLACE);
        h.setBlock(PLACE.east(), Blocks.AIR);
        h.setBlock(PLACE, ModBlocks.LAND_MINE.get());
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, PLACE.west(2));
        h.setBlock(FLOOR, Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, PLACE);
        h.assertTrue(cow.getHealth() == cow.getMaxHealth(), "should not have gone off");
        h.succeed();
    }
}
