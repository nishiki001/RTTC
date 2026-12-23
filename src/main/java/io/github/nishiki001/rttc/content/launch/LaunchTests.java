package io.github.nishiki001.rttc.content.launch;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LaunchTests {
    private static final String EMPTY = "empty";

    private LaunchTests() {}

    /** Animals and items, east; with a signal they just lie there. */
    @GameTest(template = EMPTY)
    public static void launchPadThrows(GameTestHelper h) {
        BlockPos pad = new BlockPos(1, 1, 2), off = new BlockPos(1, 1, 5);
        for (BlockPos pos : new BlockPos[] {pad, off}) {
            h.setBlock(pos, ModBlocks.LAUNCH_PAD.get().defaultBlockState().setValue(LaunchPadBlock.FACING, Direction.EAST).setValue(LaunchPadBlock.STRENGTH, 1));
        }
        h.setBlock(off.west(), Blocks.REDSTONE_BLOCK);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, pad.above());
        ItemEntity item = h.spawnItem(Items.STICK, 1.5F, 1.3F, 5.5F);
        item.setDeltaMovement(0, 0, 0);
        double start = pig.getX();
        h.onEachTick(() -> {
            if (pig.getX() > start + 1.5) {
                h.assertTrue(h.getTick() < 40 && item.position().distanceTo(h.absoluteVec(new Vec3(1.5, 1.25, 5.5))) < 0.4, "the other pad is off");
                h.succeed();
            }
        });
    }
}
