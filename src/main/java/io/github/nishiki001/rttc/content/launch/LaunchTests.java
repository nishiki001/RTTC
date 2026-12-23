package io.github.nishiki001.rttc.content.launch;

import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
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

    /** Whoever sneaks walks over it, and it rests for a moment after each throw. */
    @GameTest(template = EMPTY)
    public static void launchPadRests(GameTestHelper h) {
        BlockPos pad = new BlockPos(3, 1, 3);
        h.setBlock(pad, ModBlocks.LAUNCH_PAD.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(3.5, 1.25, 3.5)));
        h.getLevel().addFreshEntity(player);
        player.setOnGround(true);
        player.setShiftKeyDown(true);
        step(h, pad, player);
        h.assertTrue(player.getDeltaMovement().y < 0.1, "sneaks");
        player.setShiftKeyDown(false);
        step(h, pad, player);
        h.assertTrue(player.getDeltaMovement().y > 0.5 && player.isIgnoringFallDamageFromCurrentImpulse(), "should fly");
        player.setDeltaMovement(Vec3.ZERO);
        player.setOnGround(true);
        step(h, pad, player);
        h.assertTrue(player.getDeltaMovement().y < 0.1, "not again at once");
        player.discard();
        h.useBlock(pad, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertBlockProperty(pad, LaunchPadBlock.STRENGTH, 3);
        h.succeed();
    }

    private static void step(GameTestHelper h, BlockPos pad, Player player) {
        h.getBlockState(pad).entityInside(h.getLevel(), h.absolutePos(pad), player);
    }
}
