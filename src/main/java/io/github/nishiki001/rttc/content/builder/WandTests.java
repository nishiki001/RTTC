package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WandTests {
    private WandTests() {}

    /** A wall of three by two gets another layer, except where something is in the way, and only as far as the blocks last. */
    @GameTest(template = "empty")
    public static void wandAddsALayer(GameTestHelper h) {
        for (int x = 2; x <= 4; x++) {
            h.setBlock(new BlockPos(x, 2, 4), Blocks.BRICKS);
            h.setBlock(new BlockPos(x, 3, 4), Blocks.BRICKS);
        }
        h.setBlock(new BlockPos(2, 4, 4), Blocks.STONE);
        h.setBlock(new BlockPos(4, 3, 3), Blocks.GLASS);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1, 2, 0))));
        ItemStack wand = ModItems.BUILDERS_WAND.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        h.assertFalse(use(h, player, wand), "has no bricks");
        player.getInventory().setItem(5, new ItemStack(Items.STONE, 9));
        player.getInventory().setItem(6, new ItemStack(Items.BRICKS, 10));
        h.assertTrue(use(h, player, wand) && count(h, 3) == 5, "should have placed 5, not " + count(h, 3));
        h.assertTrue(player.getInventory().getItem(6).getCount() == 5 && player.getInventory().getItem(5).getCount() == 9, "and used as many");
        h.assertBlockPresent(Blocks.GLASS, new BlockPos(4, 3, 3));
        for (int x = 2; x <= 4; x++) {
            h.setBlock(new BlockPos(x, 2, 3), Blocks.AIR);
            h.setBlock(new BlockPos(x, 3, 3), Blocks.AIR);
        }
        player.getInventory().getItem(6).setCount(2);
        h.assertTrue(use(h, player, wand) && count(h, 3) == 2 && player.getInventory().getItem(6).isEmpty(), "only two are left");
        h.succeed();
    }

    private static boolean use(GameTestHelper h, Player player, ItemStack wand) {
        BlockPos pos = h.absolutePos(new BlockPos(3, 2, 4));
        Direction face = h.getTestRotation().rotate(Direction.NORTH);
        return wand.useOn(new UseOnContext(h.getLevel(), player, InteractionHand.MAIN_HAND, wand, new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false))).consumesAction();
    }

    private static int count(GameTestHelper h, int z) {
        int bricks = 0;
        for (int x = 1; x <= 5; x++) {
            for (int y = 2; y <= 4; y++) {
                bricks += h.getBlockState(new BlockPos(x, y, z)).is(Blocks.BRICKS) ? 1 : 0;
            }
        }
        return bricks;
    }
}
