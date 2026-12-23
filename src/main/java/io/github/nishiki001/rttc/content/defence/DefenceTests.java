package io.github.nishiki001.rttc.content.defence;

import net.minecraft.nbt.CompoundTag;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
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

    /** Not without arrows, not past a pig, not with redstone, and not at the pig. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void sentryGunShootsMonsters(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos at = new BlockPos(1, 2, 3);
        h.setBlock(at, ModBlocks.SENTRY_GUN.get());
        SentryGunBlockEntity gun = h.getBlockEntity(at);
        h.onEachTick(() -> gun.energy.set(gun.energy.capacity));
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(6, 2, 3));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 2, 3));
        h.assertTrue(gun.arrows.insertItem(0, new ItemStack(Items.STICK), false).getCount() == 1, "only arrows");
        h.runAfterDelay(30, () -> gun.arrows.insertItem(0, new ItemStack(Items.ARROW, 10), false));
        h.runAfterDelay(60, () -> {
            h.assertTrue(gun.arrows.getStackInSlot(0).getCount() == 10, "the pig is in the way");
            h.setBlock(at.west(), Blocks.REDSTONE_BLOCK);
            pig.moveTo(h.absoluteVec(new Vec3(4.5, 2, 6.5)));
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(gun.arrows.getStackInSlot(0).getCount() == 10, "it is turned off");
            h.setBlock(at.west(), Blocks.AIR);
        });
        h.runAfterDelay(91, () -> h.succeedWhen(() -> {
            h.assertTrue(!husk.isAlive(), "should kill it");
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "not the pig");
            int left = gun.arrows.getStackInSlot(0).getCount();
            h.assertTrue(left >= 4 && left <= 7, "should hit almost every time, has " + left);
            h.setBlock(at, Blocks.AIR);
            h.assertItemEntityPresent(Items.ARROW, at, 1);
        }));
    }

    /** Right in front of it an arrow would begin inside of the monster. Endermen aren't worth an arrow. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void sentryGunHitsNeighbour(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.SENTRY_GUN.get());
        SentryGunBlockEntity gun = h.getBlockEntity(at);
        h.onEachTick(() -> gun.energy.set(gun.energy.capacity));
        gun.arrows.insertItem(0, new ItemStack(Items.ARROW, 10), false);
        CompoundTag saved = gun.saveWithoutMetadata(h.getLevel().registryAccess());
        gun.arrows.setStackInSlot(0, ItemStack.EMPTY);
        gun.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(gun.arrows.getStackInSlot(0).getCount() == 10, "should keep its arrows");
        var enderman = h.spawnWithNoFreeWill(EntityType.ENDERMAN, new BlockPos(3, 2, 6));
        h.runAfterDelay(45, () -> {
            h.assertTrue(gun.arrows.getStackInSlot(0).getCount() == 10, "not at endermen");
            enderman.discard();
            var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 2, 3));
            h.succeedWhen(() -> {
                h.assertTrue(!husk.isAlive(), "should kill it");
                h.assertTrue(gun.arrows.getStackInSlot(0).getCount() >= 4, "every arrow should hit");
            });
        });
    }
}
