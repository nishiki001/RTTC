package io.github.nishiki001.rttc.content.storm;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LightningTests {
    private LightningTests() {}

    /** Real lightning at the tip of the rod, as a storm makes it. One that hits the ground next to it brings nothing, nor does a rod that is switched on. */
    @GameTest(template = "empty")
    public static void lightningFillsTheCollector(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at.below(), Blocks.STONE);
        h.setBlock(at, ModBlocks.LIGHTNING_COLLECTOR.get());
        h.setBlock(at.above(), Blocks.LIGHTNING_ROD.defaultBlockState().setValue(BlockStateProperties.POWERED, true));
        LightningCollectorBlockEntity collector = h.getBlockEntity(at);
        strike(h, at.offset(2, 0, 0));
        h.assertTrue(collector.energy.energy() == 0, "that one missed");
        strike(h, at.above(2));
        h.assertTrue(collector.energy.energy() == LightningCollectorBlockEntity.STRIKE, "should have caught it, has " + collector.energy.energy());
        strike(h, at.above(2));
        strike(h, at.above(2));
        h.assertTrue(collector.energy.energy() == LightningCollectorBlockEntity.CAPACITY, "there is only room for two");
        h.setBlock(at.above(), Blocks.AIR);
        collector.energy.set(0);
        strike(h, at.above(2));
        h.assertTrue(collector.energy.energy() == 0, "not without the rod");
        h.succeed();
    }

    private static void strike(GameTestHelper h, BlockPos at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
        bolt.moveTo(Vec3.atBottomCenterOf(h.absolutePos(at)));
        bolt.setVisualOnly(true); // no fire in the other tests
        h.getLevel().addFreshEntity(bolt);
    }
}
