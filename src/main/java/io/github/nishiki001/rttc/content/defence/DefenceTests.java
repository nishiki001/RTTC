package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import java.util.stream.IntStream;
import net.minecraft.nbt.CompoundTag;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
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

    /** Not without bullets, not past a pig, not with redstone, and not at the pig. */
    @GameTest(template = EMPTY, timeoutTicks = 260)
    public static void sentryGunShootsMonsters(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosed(0, 5, 0, 7, 5, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        for (int i = 0; i < 8; i++) { // a closed room, or it shoots at the monsters of other tests
            for (BlockPos foot : List.of(new BlockPos(i, 2, 0), new BlockPos(i, 2, 7), new BlockPos(0, 2, i), new BlockPos(7, 2, i))) {
                BlockPos.betweenClosed(foot, foot.above(2)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
            }
        }
        BlockPos at = new BlockPos(1, 2, 3);
        h.setBlock(at, ModBlocks.SENTRY_GUN.get());
        SentryGunBlockEntity gun = h.getBlockEntity(at);
        h.onEachTick(() -> gun.energy.set(gun.energy.capacity()));
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(6, 2, 3));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 2, 3));
        h.assertTrue(gun.bullets.insertItem(0, new ItemStack(Items.STICK), false).getCount() == 1, "only arrows");
        h.runAfterDelay(30, () -> gun.bullets.insertItem(0, new ItemStack(ModItems.BULLET.get(), 10), false));
        h.runAfterDelay(60, () -> {
            h.assertTrue(gun.bullets.getStackInSlot(0).getCount() == 10, "the pig is in the way");
            h.setBlock(at.west(), Blocks.REDSTONE_BLOCK);
            pig.moveTo(h.absoluteVec(new Vec3(4.5, 2, 6.5)));
        });
        h.runAfterDelay(90, () -> {
            h.assertTrue(gun.bullets.getStackInSlot(0).getCount() == 10, "it is turned off");
            h.setBlock(at.west(), Blocks.STONE);
        });
        h.runAfterDelay(91, () -> h.succeedWhen(() -> {
            h.assertTrue(!husk.isAlive(), "should kill it, has " + husk.getHealth() + " left, bullets " + gun.bullets.getStackInSlot(0).getCount() + ", energy " + gun.energy.energy());
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "not the pig");
            int left = gun.bullets.getStackInSlot(0).getCount();
            h.assertTrue(left == 7, "should hit every time, has " + left);
            h.setBlock(at, Blocks.AIR);
            h.assertItemEntityPresent(ModItems.BULLET.get(), at, 1);
        }));
    }

    /** Also right in front of it. Endermen feel bullets, unlike arrows. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void sentryGunHitsNeighbour(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.SENTRY_GUN.get());
        SentryGunBlockEntity gun = h.getBlockEntity(at);
        h.onEachTick(() -> gun.energy.set(gun.energy.capacity()));
        gun.bullets.insertItem(0, new ItemStack(ModItems.BULLET.get(), 10), false);
        CompoundTag saved = gun.saveWithoutMetadata(h.getLevel().registryAccess());
        gun.bullets.setStackInSlot(0, ItemStack.EMPTY);
        gun.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(gun.bullets.getStackInSlot(0).getCount() == 10, "should keep its arrows");
        var enderman = h.spawnWithNoFreeWill(EntityType.ENDERMAN, new BlockPos(3, 2, 6));
        h.runAfterDelay(45, () -> {
            h.assertTrue(gun.bullets.getStackInSlot(0).getCount() < 10 && enderman.getHealth() < enderman.getMaxHealth(), "also at endermen");
            gun.bullets.setStackInSlot(0, new ItemStack(ModItems.BULLET.get(), 10));
            enderman.discard();
            var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(4, 2, 3));
            h.succeedWhen(() -> {
                h.assertTrue(!husk.isAlive(), "should kill it");
                h.assertTrue(gun.bullets.getStackInSlot(0).getCount() == 7, "every bullet should hit");
            });
        });
    }

    /** Not without power, not for a cow, and nobody who sneaks. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void radarSeesMonsters(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.RADAR.get());
        RadarBlockEntity radar = h.getBlockEntity(PLACE);
        var zombie = h.spawnWithNoFreeWill(EntityType.HUSK, PLACE.offset(2, 0, 2));
        zombie.setNoGravity(true);
        h.spawnWithNoFreeWill(EntityType.COW, PLACE.offset(-2, 0, 2)).setNoGravity(true);
        radar.look(h.getLevel());
        h.assertTrue(!radar.isRunning() && radar.signal() == 0, "no power");
        radar.energy.set(2 * RadarBlockEntity.WATTS);
        radar.look(h.getLevel());
        h.assertTrue(radar.isRunning() && has(radar, 2, 2, 1) && !has(radar, -2, 2, 0) && radar.signal() >= 13, "one monster, signal " + radar.signal());
        h.assertTrue(h.getLevel().getSignal(h.absolutePos(PLACE), Direction.UP) == radar.signal(), "should give the signal");
        zombie.setShiftKeyDown(true);
        radar.look(h.getLevel());
        h.assertTrue(!has(radar, 2, 2, 1) && radar.energy.energy() == 0, "sneaks");
        h.succeed();
    }

    /** Other tests may have monsters around, too. */
    private static boolean has(RadarBlockEntity radar, int x, int z, int kind) {
        byte[] dots = radar.dots();
        return IntStream.range(0, dots.length / RadarBlockEntity.NUMBERS).map(i -> i * RadarBlockEntity.NUMBERS).anyMatch(i -> dots[i] == x && dots[i + 1] == z && dots[i + 2] == kind);
    }

    /** The monster is gone while the radar wasn't loaded. */
    @GameTest(template = EMPTY)
    public static void radarSignalEndsAfterReload(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.RADAR.get());
        RadarBlockEntity radar = h.getBlockEntity(PLACE);
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, PLACE.offset(1, 0, 1));
        husk.setNoGravity(true);
        radar.energy.set(RadarBlockEntity.WATTS);
        h.setBlock(PLACE.west(), Blocks.REDSTONE_LAMP);
        radar.look(h.getLevel());
        h.assertBlockProperty(PLACE.west(), BlockStateProperties.LIT, true);
        var saved = radar.saveWithoutMetadata(h.getLevel().registryAccess());
        husk.discard();
        radar.loadWithComponents(saved, h.getLevel().registryAccess());
        radar.energy.set(0);
        radar.look(h.getLevel());
        h.succeedWhen(() -> h.assertBlockProperty(PLACE.west(), BlockStateProperties.LIT, false));
    }

    /** It marks the nearest monster that it sees, also with a pig there, and neither with a signal nor without power. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void searchlightMarksMonsters(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 5, 7)) { // a closed room, which is dark by day as well
            if (pos.getX() % 7 == 0 || pos.getZ() % 7 == 0 || pos.getY() == 1 || pos.getY() == 5) {
                h.setBlock(pos, Blocks.STONE);
            }
        }
        BlockPos at = new BlockPos(1, 2, 3);
        h.setBlock(at, ModBlocks.SEARCHLIGHT.get());
        SearchlightBlockEntity lamp = h.getBlockEntity(at);
        var husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 2, 3));
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 5));
        h.startSequence().thenIdle(25).thenExecute(() -> {
            h.assertTrue(!lamp.isLit() && lamp.target() == null, "should have no power");
            lamp.energy.set(lamp.energy.capacity());
        }).thenIdle(15).thenExecute(() -> {
            h.assertTrue(lamp.isLit() && lamp.target() == husk && husk.hasEffect(MobEffects.GLOWING) && !pig.hasEffect(MobEffects.GLOWING), "should mark the husk");
            h.setBlock(at.east(2), Blocks.STONE);
            h.setBlock(at.east(2).above(), Blocks.STONE);
        }).thenIdle(15).thenExecute(() -> {
            h.assertTrue(lamp.isLit() && lamp.target() == null, "shouldn't see through a wall");
            h.setBlock(at.above(2), Blocks.REDSTONE_BLOCK);
            h.setBlock(at.above(), Blocks.REDSTONE_BLOCK);
        }).thenIdle(15).thenExecute(() -> h.assertFalse(lamp.isLit(), "should be off")).thenSucceed();
    }
}
