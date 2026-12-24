package io.github.nishiki001.rttc.content.teleport;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TeleporterTests {
    private static final String EMPTY = "empty";
    private static final BlockPos A = new BlockPos(1, 2, 1), B = new BlockPos(6, 2, 6), C = new BlockPos(1, 2, 6);

    private TeleporterTests() {}

    private static TeleporterBlockEntity teleporter(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.TELEPORTER.get());
        return h.getBlockEntity(pos);
    }

    private static void link(GameTestHelper h, TeleporterBlockEntity one, TeleporterBlockEntity other) {
        ItemStack tool = ModItems.LINKING_TOOL.toStack();
        LinkingToolItem.link(h.getLevel(), tool, GlobalPos.of(h.getLevel().dimension(), one.getBlockPos()), one);
        LinkingToolItem.link(h.getLevel(), tool, GlobalPos.of(h.getLevel().dimension(), other.getBlockPos()), other);
    }

    /** A pig with a redstone signal goes over once, for one price, and not back by itself. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void teleporterSendsWhatStandsOnIt(GameTestHelper h) {
        TeleporterBlockEntity from = teleporter(h, A), to = teleporter(h, B);
        link(h, from, to);
        h.setBlock(A.west(), Blocks.REDSTONE_BLOCK);
        h.setBlock(B.east(), Blocks.REDSTONE_BLOCK);
        from.energy.set(200_000);
        to.energy.set(200_000);
        h.runAfterDelay(10, () -> {
            h.setBlock(A.south(), Blocks.STONE);
            var leaning = h.spawnWithNoFreeWill(EntityType.PIG, new Vec3(A.getX() + 0.5, A.getY() + 1, A.getZ() + 1.2));
            var pig = h.spawnWithNoFreeWill(EntityType.PIG, A.above());
            h.runAfterDelay(60, () -> {
                h.assertTrue(leaning.blockPosition().equals(h.absolutePos(A.south().above())), "who stands next to it should stay");
                h.assertTrue(pig.blockPosition().equals(h.absolutePos(B.above())), "the pig should stand on the other one, is at " + h.relativePos(pig.blockPosition()));
                int cost = TeleporterBlockEntity.cost(to.target(), from.target());
                h.assertTrue(from.energy.energy() == 200_000 - cost && to.energy.energy() == 200_000, "only the first one should pay, and once");
                h.assertTrue(from.energy.wanted() > 0, "and charge again");
                h.runAfterDelay(60, () -> {
                    h.assertTrue(pig.blockPosition().equals(h.absolutePos(B.above())), "it should stay until it has stepped off");
                    h.succeed();
                });
            });
        });
    }

    /** Without enough energy, with something in the way, and when the other one is gone. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void teleporterStaysSafe(GameTestHelper h) {
        TeleporterBlockEntity from = teleporter(h, A), to = teleporter(h, B);
        link(h, from, to);
        h.setBlock(A.west(), Blocks.REDSTONE_BLOCK);
        from.energy.set(1000);
        h.setBlock(B.above(2), Blocks.STONE);
        h.runAfterDelay(10, () -> {
            var pig = h.spawnWithNoFreeWill(EntityType.PIG, A.above());
            BlockPos start = pig.blockPosition();
            h.runAfterDelay(50, () -> {
                h.assertTrue(pig.blockPosition().equals(start), "too little energy");
                from.energy.set(200_000);
                h.runAfterDelay(50, () -> {
                    h.assertTrue(pig.blockPosition().equals(start) && from.energy.energy() == 200_000, "a stone in the way");
                    h.setBlock(B, Blocks.AIR);
                    pig.moveTo(pig.position().add(2, 0, 0));
                    h.runAfterDelay(10, () -> {
                        pig.moveTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
                        h.runAfterDelay(50, () -> {
                            h.assertTrue(pig.blockPosition().equals(start) && from.energy.energy() == 200_000, "the other one is gone");
                            h.succeed();
                        });
                    });
                });
            });
        });
    }

    /** Linking again takes the old partner out, so that always two belong together. */
    @GameTest(template = EMPTY)
    public static void teleportersAreInPairs(GameTestHelper h) {
        TeleporterBlockEntity a = teleporter(h, A), b = teleporter(h, B), c = teleporter(h, C);
        h.assertTrue(a.energy.wanted() == 0, "should want no power before it is linked");
        link(h, a, b);
        b.energy.set(TeleporterBlockEntity.MOST);
        link(h, c, a);
        h.assertTrue(b.target() == null && a.target().pos().equals(c.getBlockPos()) && c.target().pos().equals(a.getBlockPos()), "the last link counts");
        GlobalPos here = GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO);
        h.assertTrue(TeleporterBlockEntity.cost(here, GlobalPos.of(Level.OVERWORLD, new BlockPos(1000, 0, 0))) == 100_000, "1000 blocks");
        h.assertTrue(TeleporterBlockEntity.cost(here, GlobalPos.of(Level.OVERWORLD, new BlockPos(1_000_000, 0, 0))) == TeleporterBlockEntity.MOST, "very far");
        h.assertTrue(TeleporterBlockEntity.cost(here, GlobalPos.of(Level.NETHER, BlockPos.ZERO)) == TeleporterBlockEntity.MOST, "another dimension");
        var tag = a.saveWithoutMetadata(h.getLevel().registryAccess());
        a.setTarget(null);
        h.runAfterDelay(10, () -> h.assertTrue(!h.getBlockState(B).getValue(TeleporterBlock.LIT), "should be dark without a partner"));
        a.loadWithComponents(tag, h.getLevel().registryAccess());
        h.assertTrue(a.target() != null && a.target().equals(GlobalPos.of(h.getLevel().dimension(), c.getBlockPos())), "should remember it");
        h.runAfterDelay(11, h::succeed);
    }

    @GameTest(template = EMPTY)
    public static void recallDeviceBringsHome(GameTestHelper h) {
        teleporter(h, A);
        GlobalPos home = GlobalPos.of(h.getLevel().dimension(), h.absolutePos(A));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(Vec3.atBottomCenterOf(h.absolutePos(B)));
        ItemStack device = ModItems.RECALL_DEVICE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, device);
        device.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertFalse(player.isUsingItem(), "not before it knows where to");
        device.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(home.pos()), Direction.UP, home.pos(), false)));
        h.assertTrue(home.equals(device.get(ModDataComponents.LINK)), "should be linked");
        device.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertFalse(player.isUsingItem(), "not without power");
        EnergyItem.full(device);
        device.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.isUsingItem(), "should work now");
        player.stopUsingItem();
        h.setBlock(A.above(2), Blocks.STONE);
        h.assertTrue("message.rttc.teleporter.blocked".equals(RecallDeviceItem.go(player, home)) && player.blockPosition().equals(h.absolutePos(B)), "a stone in the way");
        h.setBlock(A.above(2), Blocks.AIR);
        h.assertTrue(RecallDeviceItem.go(player, home) == null && player.blockPosition().equals(h.absolutePos(A.above())), "home, is at " + player.position());
        h.setBlock(A, Blocks.AIR);
        h.assertTrue("message.rttc.teleporter.gone".equals(RecallDeviceItem.go(player, home)), "gone");
        h.succeed();
    }
}
