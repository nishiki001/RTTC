package io.github.nishiki001.rttc.content.storm;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.WindingBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LightningTests {
    private static final BlockPos AT = new BlockPos(4, 2, 4);
    private static final MultiblockPattern SMALL = LightningTowerBlock.SIZES.getFirst();
    private static final BlockPos TIP = AT.above(SMALL.height() - 1);

    private LightningTests() {}

    private static LightningTowerBlockEntity tower(GameTestHelper h) {
        SMALL.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block().get()));
        h.setBlock(AT, ModBlocks.LIGHTNING_TOWER.get());
        return h.getBlockEntity(AT);
    }

    /** It is higher than the test's own box, which is all that gets cleared. */
    private static void remove(GameTestHelper h) {
        SMALL.forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, Blocks.AIR));
        h.setBlock(AT, Blocks.AIR);
    }

    private static void strike(GameTestHelper h, BlockPos at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
        bolt.moveTo(Vec3.atBottomCenterOf(h.absolutePos(at)));
        bolt.setVisualOnly(true); // no fire in the other tests
        h.getLevel().addFreshEntity(bolt);
    }

    /** Real lightning at its tip, as a storm makes it. One that hits a platform brings nothing, and what nobody takes is soon gone. */
    @GameTest(template = "empty")
    public static void towerCatchesLightning(GameTestHelper h) {
        LightningTowerBlockEntity tower = tower(h);
        h.runAfterDelay(2, () -> { // it signs up in the tick after it was built
            CompoundTag tag = tower.saveCustomOnly(h.getLevel().registryAccess());
            tag.putInt("size", 2);
            tower.loadCustomOnly(tag, h.getLevel().registryAccess()); // it finds out by itself that it is another size, even if nobody has looked at it
            strike(h, TIP.below(2).east());
            h.assertTrue(tower.energy.energy() == 0, "that one missed");
            strike(h, TIP.above());
            double caught = LightningTowerBlockEntity.STRIKE[0] * (double) WindingBlock.COPPER / WindingBlock.PERFECT;
            h.assertTrue(Math.abs(tower.energy.energy() - caught) < 1, "should have caught " + caught + ", has " + tower.energy.energy());
            h.assertTrue(tower.port.available() == LightningTowerBlockEntity.WATTS / 20.0, "cables take no more than they can");
            h.runAfterDelay(LightningTowerBlockEntity.BURST + 2, () -> {
                h.assertTrue(tower.energy.energy() == 0, "the rest goes into the ground");
                remove(h);
                h.succeed();
            });
        });
    }

    /** Better coils keep more, one by one; and nothing without all of its beams. */
    @GameTest(template = "empty")
    public static void towerNeedsItsCoilsAndBeams(GameTestHelper h) {
        LightningTowerBlockEntity tower = tower(h);
        for (BlockPos pos : BlockPos.betweenClosed(AT.offset(-1, 1, -1), AT.offset(1, 1, 1))) {
            h.setBlock(pos, ModBlocks.SUPERCONDUCTING_WINDING.get());
        }
        h.runAfterDelay(2, () -> {
            strike(h, TIP.above());
            double caught = LightningTowerBlockEntity.STRIKE[0] * (double) WindingBlock.SUPERCONDUCTING / WindingBlock.PERFECT;
            h.assertTrue(Math.abs(tower.energy.energy() - caught) < 1, "the best coils: " + tower.energy.energy());
            tower.energy.set(0);
            h.setBlock(TIP.below(), Blocks.AIR);
            strike(h, TIP.above());
            h.assertTrue(tower.energy.energy() == 0 && !tower.isStanding(), "its mast is broken");
            remove(h);
            strike(h, TIP.above()); // and nobody is there any more
            h.succeed();
        });
    }

    /** Two nights out of three, and the same all night. */
    @GameTest(template = "empty")
    public static void northernLightsNeedCold(GameTestHelper h) {
        h.assertTrue(NorthernLights.isTheirNight(18_000) && NorthernLights.isTheirNight(42_000) && !NorthernLights.isTheirNight(66_000) && NorthernLights.isTheirNight(90_000), "two nights out of three");
        h.assertTrue(NorthernLights.isTheirNight(6000) && NorthernLights.isTheirNight(29_999), "the same all night");
        h.assertFalse(NorthernLights.areDue(h.getLevel(), h.absolutePos(AT)), "not where it is warm");
        h.succeed();
    }

    /** Higher is better, but only up to a point, and only one tower draws the lightning of a place. */
    @GameTest(template = "empty")
    public static void towersShareTheSky(GameTestHelper h) {
        h.assertTrue(LightningTowerBlockEntity.interval(-50) == 45 && LightningTowerBlockEntity.interval(100) == 35 && LightningTowerBlockEntity.interval(999) == 25, "seconds between strikes");
        h.setBlock(AT, ModBlocks.LIGHTNING_TOWER.get());
        LightningTowerBlockEntity tower = h.getBlockEntity(AT);
        RandomSource random = RandomSource.create(3);
        double interval = LightningTowerBlockEntity.interval(tower.tip().getY() - h.getLevel().getSeaLevel());
        for (int strike = 0; strike < 50; strike++) {
            int seconds = 1;
            while (!tower.isDue(random)) {
                seconds++;
            }
            h.assertTrue(seconds >= interval / 2 - 1 && seconds <= interval * 1.5 + 1, "always comes, and never at once, but took " + seconds);
        }
        BlockPos high = new BlockPos(0, 100, 0), low = new BlockPos(40, 90, 40), faraway = new BlockPos(64, 90, 0), same = new BlockPos(5, 100, 5);
        h.assertTrue(LightningTowers.isHigher(high, low) && !LightningTowers.isHigher(low, high) && !LightningTowers.isHigher(high, faraway), "the lower one gets nothing if it is near");
        h.assertTrue(LightningTowers.isHigher(high, same) != LightningTowers.isHigher(same, high), "one of two equal ones works");
        int[][] wiki = {{13, 34, 88, 9}, {22, 82, 224, 18}, {35, 146, 468, 27}};
        for (int i = 0; i < wiki.length; i++) {
            MultiblockPattern size = LightningTowerBlock.SIZES.get(i);
            Map<Block, Integer> needs = size.materials();
            h.assertTrue(List.of(size.height(), needs.get(Blocks.COPPER_BLOCK), needs.get(ModBlocks.COPPER_SCAFFOLDING.get()), needs.get(ModBlocks.WINDING.get()))
                    .equals(Arrays.stream(wiki[i]).boxed().toList()), "the wiki has another height or other numbers for size " + i + ": " + size.height() + " " + needs);
        }
        h.succeed();
    }
}
