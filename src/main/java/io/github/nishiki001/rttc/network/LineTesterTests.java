package io.github.nishiki001.rttc.network;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LineTesterTests {
    private static final BlockPos FIRST = new BlockPos(2, 2, 3);

    private LineTesterTests() {}

    private static void place(GameTestHelper h, BlockPos pos, Block block) {
        h.setBlock(pos, block);
        BlockPos at = h.absolutePos(pos);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(at), h.getLevel(), at));
    }

    /** Three cables with an accumulator at one end; a chest beside them has nothing to do with it. */
    @GameTest(template = "empty")
    public static void lineTesterFindsTheLine(GameTestHelper h) {
        place(h, FIRST.west(), ModBlocks.ACCUMULATOR.get());
        h.setBlock(FIRST.above(), Blocks.CHEST);
        for (int i = 0; i < 3; i++) {
            place(h, FIRST.east(i), ModBlocks.INSULATED_COPPER_CABLE.get());
        }
        BlockNetwork line = LineTesterItem.at(h.getLevel(), h.absolutePos(FIRST.east()));
        h.assertTrue(line != null && Set.copyOf(line.places()).equals(Set.of(h.absolutePos(FIRST), h.absolutePos(FIRST.east()), h.absolutePos(FIRST.east(2)))), "should be the three cables");
        h.assertTrue(line.machines().equals(List.of(h.absolutePos(FIRST.west()))), "only the accumulator is on it, found " + line.machines());
        h.assertTrue(LineTesterItem.at(h.getLevel(), h.absolutePos(FIRST.above())) == null, "a chest is no line");
        h.assertTrue(line.links().size() == 4, "two links between three cables, not " + line.links());
        LinePayload sent = new LinePayload(line.places(), line.links(), line.machines());
        ByteBuf buffer = Unpooled.buffer();
        LinePayload.CODEC.encode(buffer, sent);
        h.assertTrue(LinePayload.CODEC.decode(buffer).equals(sent), "should arrive as it was sent");
        h.succeed();
    }

    /** A click on a part of a line is for the tester, one on something else isn't, and it needs a moment in between. */
    @GameTest(template = "empty")
    public static void lineTesterIsUsed(GameTestHelper h) {
        place(h, FIRST, ModBlocks.FLUID_PIPE.get());
        h.setBlock(FIRST.above(), Blocks.STONE);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.LINE_TESTER.toStack());
        h.assertTrue(use(h, player, FIRST.above()) == InteractionResult.PASS, "nothing to test in stone");
        h.assertTrue(use(h, player, FIRST) == InteractionResult.CONSUME && player.getCooldowns().isOnCooldown(ModItems.LINE_TESTER.get()), "should test the pipe");
        h.assertTrue(use(h, player, FIRST) == InteractionResult.CONSUME, "not again at once, but nothing else either");
        player.disconnect();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    private static InteractionResult use(GameTestHelper h, ServerPlayer player, BlockPos pos) {
        BlockPos at = h.absolutePos(pos);
        ItemStack stack = player.getMainHandItem();
        return stack.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
    }
}
