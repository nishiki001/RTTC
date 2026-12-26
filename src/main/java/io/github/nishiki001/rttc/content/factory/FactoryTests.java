package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FactoryTests {
    private static final String EMPTY = "empty";

    private FactoryTests() {}

    private static void use(GameTestHelper h, Player player, BlockPos pos, Direction edge) {
        BlockPos at = h.absolutePos(pos);
        Direction side = h.getTestRotation().rotate(edge);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at).relative(side, 0.45), Direction.UP, at, false);
        h.getLevel().getBlockState(at).useWithoutItem(h.getLevel(), player, hit);
    }

    private static CatwalkBlock.Side side(GameTestHelper h, BlockPos pos, Direction side) {
        return h.getBlockState(pos).getValue(CatwalkBlock.SIDES.get(h.getTestRotation().rotate(side)));
    }

    @GameTest(template = EMPTY)
    public static void catwalkHasRailings(GameTestHelper h) {
        BlockPos one = new BlockPos(2, 3, 2), two = one.east();
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        h.setBlock(one, ModBlocks.CATWALK.get());
        h.setBlock(two, ModBlocks.CATWALK.get());
        h.setBlock(one.north(), Blocks.STONE);
        h.assertTrue(side(h, one, Direction.EAST) == CatwalkBlock.Side.NONE && side(h, two, Direction.WEST) == CatwalkBlock.Side.NONE, "none between two");
        h.assertTrue(side(h, one, Direction.NORTH) == CatwalkBlock.Side.NONE && side(h, one, Direction.SOUTH) == CatwalkBlock.Side.RAILING, "none at a wall, one at the drop");
        use(h, player, one, Direction.SOUTH);
        h.setBlock(one.south(), Blocks.STONE);
        h.setBlock(one.south(), Blocks.AIR);
        h.assertTrue(side(h, one, Direction.SOUTH) == CatwalkBlock.Side.OPEN, "what is open should stay open");
        use(h, player, one, Direction.SOUTH);
        h.assertTrue(side(h, one, Direction.SOUTH) == CatwalkBlock.Side.RAILING, "and close again");
        h.setBlock(two, Blocks.AIR);
        h.assertTrue(side(h, one, Direction.EAST) == CatwalkBlock.Side.RAILING, "a railing when the next one is gone");
        BlockState state = h.getBlockState(one);
        h.assertTrue(state.rotate(h.getLevel(), h.absolutePos(one), Rotation.CLOCKWISE_90).rotate(h.getLevel(), h.absolutePos(one), Rotation.COUNTERCLOCKWISE_90) == state, "should turn");
        h.succeed();
    }

    /** Where two of them touch neither has a rim, and it comes back when one is gone. */
    @GameTest(template = EMPTY)
    public static void hardenedGlassIsOneWindow(GameTestHelper h) {
        BlockPos one = new BlockPos(2, 2, 2), two = one.above();
        h.setBlock(one.north(), Blocks.GLASS);
        h.setBlock(one, ModBlocks.HARDENED_GLASS.get());
        h.setBlock(two, ModBlocks.HARDENED_GLASS.get());
        h.assertBlockProperty(one, PipeBlock.UP, true);
        BlockState state = h.getBlockState(one);
        h.assertTrue(Direction.Plane.HORIZONTAL.stream().noneMatch(side -> state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side))), "not to other glass");
        h.setBlock(two, Blocks.AIR);
        h.assertBlockProperty(one, PipeBlock.UP, false);
        h.succeed();
    }

    /** From on top it goes on ahead, although one looks at the inside of the railing. */
    @GameTest(template = EMPTY)
    public static void catwalkIsBuiltAhead(GameTestHelper h) {
        BlockPos one = new BlockPos(3, 3, 3), at = h.absolutePos(one);
        h.setBlock(one, ModBlocks.CATWALK.get());
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        player.moveTo(at.getX() + 0.5, at.getY() + 0.125, at.getZ() + 0.5, 0, 40);
        ItemStack stack = new ItemStack(ModBlocks.CATWALK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        Direction ahead = player.getDirection();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at).relative(ahead, 0.44), ahead.getOpposite(), at, false);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertTrue(h.getLevel().getBlockState(at.relative(ahead)).is(ModBlocks.CATWALK.get()), "should be ahead");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shutterOpensAsOne(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        BlockState shutter = ModBlocks.SHUTTER.get().defaultBlockState().rotate(h.getLevel(), h.absolutePos(BlockPos.ZERO), h.getTestRotation());
        BlockPos corner = new BlockPos(1, 1, 3), far = new BlockPos(4, 3, 3), other = corner.south();
        BlockPos.betweenClosed(corner, far).forEach(pos -> h.setBlock(pos, shutter));
        h.setBlock(other, shutter);
        h.assertTrue(h.getBlockState(far).getValue(ShutterBlock.TOP) && !h.getBlockState(corner).getValue(ShutterBlock.TOP), "the roll is at the top");
        use(h, player, corner, Direction.EAST);
        h.assertTrue(h.getBlockState(far).getValue(ShutterBlock.OPEN) && !h.getBlockState(other).getValue(ShutterBlock.OPEN), "the whole gate, but not the one behind it");
        h.assertTrue(h.getBlockState(corner).getCollisionShape(h.getLevel(), h.absolutePos(corner)).isEmpty(), "one can walk through");
        use(h, player, far, Direction.EAST);
        h.assertFalse(h.getBlockState(corner).getValue(ShutterBlock.OPEN), "should close");
        h.setBlock(corner.west(), Blocks.REDSTONE_BLOCK);
        h.setBlock(far.above(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(h.getBlockState(new BlockPos(3, 1, 3)).getValue(ShutterBlock.OPEN), "a signal opens it");
        h.setBlock(corner.west(), Blocks.AIR);
        h.assertTrue(h.getBlockState(corner).getValue(ShutterBlock.OPEN), "the other signal is still there");
        h.setBlock(far.above(), Blocks.AIR);
        h.assertFalse(h.getBlockState(corner).getValue(ShutterBlock.OPEN) || h.getBlockState(far).getValue(ShutterBlock.OPEN), "no signal closes it");
        h.setBlock(far.above(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(h.getBlockState(corner).getValue(ShutterBlock.OPEN), "opens again");
        h.setBlock(far, Blocks.AIR);
        h.assertFalse(h.getBlockState(corner).getValue(ShutterBlock.OPEN), "closes when the one with the signal is gone");
        h.succeed();
    }

    /** On top of one another they stay in one wall, although one looks along it. */
    @GameTest(template = "empty")
    public static void shuttersLineUp(GameTestHelper h) {
        BlockPos one = new BlockPos(3, 1, 3), at = h.absolutePos(one);
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
            h.getLevel().setBlockAndUpdate(at, ModBlocks.SHUTTER.get().defaultBlockState().setValue(ShutterBlock.AXIS, axis));
            h.setBlock(one.above(), Blocks.AIR);
            ItemStack stack = new ItemStack(ModBlocks.SHUTTER.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
            h.assertBlockProperty(one.above(), ShutterBlock.AXIS, axis);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void neonTubeGoesOutAndTurns(GameTestHelper h) {
        BlockPos wall = new BlockPos(3, 2, 3), tube = wall.north();
        h.setBlock(wall, Blocks.STONE);
        h.setBlock(tube, ModBlocks.NEON_TUBES.get(DyeColor.PINK).get());
        h.setBlock(tube.above(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(tube, NeonTubeBlock.LIT, false);
        h.setBlock(tube.above(), Blocks.AIR);
        h.assertBlockProperty(tube, NeonTubeBlock.LIT, true);
        BlockState state = h.getBlockState(tube);
        var flat = state.getShape(h.getLevel(), h.absolutePos(tube)).bounds();
        var upright = state.cycle(NeonTubeBlock.TURNED).getShape(h.getLevel(), h.absolutePos(tube)).bounds();
        h.assertTrue(flat.getXsize() == 1 && upright.getYsize() == 1 && flat.maxZ == 1 && upright.maxZ == 1, "should lie against the wall both ways");
        h.setBlock(wall, Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, tube);
        h.succeed();
    }

    /** From a name tag that has a name; the tag stays, the dye is used. */
    @GameTest(template = "empty")
    public static void neonSignSaysWhatTheTagSays(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos.south(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.NEON_SIGN.get());
        NeonSignBlockEntity sign = h.getBlockEntity(pos);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        player.setItemInHand(InteractionHand.MAIN_HAND, tag);
        h.useBlock(pos, player);
        h.assertTrue(sign.text().equals("NEON"), "no name, nothing to write");
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("Cafe"));
        h.useBlock(pos, player);
        h.assertTrue(sign.text().equals("Cafe") && tag.getCount() == 1, "should say Cafe, says " + sign.text());
        ItemStack dye = new ItemStack(Items.LIME_DYE, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);
        h.useBlock(pos, player);
        h.useBlock(pos, player);
        h.assertTrue(sign.colour() == DyeColor.LIME && dye.getCount() == 1, "one dye");
        h.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(pos, NeonSignBlock.LIT, false);
        h.setBlock(pos.south(), Blocks.AIR);
        h.assertBlockNotPresent(ModBlocks.NEON_SIGN.get(), pos);
        h.succeed();
    }

    /** A click lets out more rope, and after the longest it is short again. A signal pulls it down, and what it says stays. */
    @GameTest(template = "empty")
    public static void skySignGoesUpAndDown(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.SKY_SIGN.get());
        SkySignBlockEntity sign = h.getBlockEntity(pos);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack tag = new ItemStack(Items.NAME_TAG);
        tag.set(DataComponents.CUSTOM_NAME, Component.literal("Station"));
        player.setItemInHand(InteractionHand.MAIN_HAND, tag);
        h.useBlock(pos, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (int length : new int[] {3, 4, 1}) {
            h.useBlock(pos, player);
            h.assertBlockProperty(pos, SkySignBlock.LENGTH, length);
        }
        h.setBlock(pos.east(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(SkySignBlock.height(h.getBlockState(pos)) < SkySignBlock.STEP, "a signal should pull it down");
        h.setBlock(pos.east(), Blocks.AIR);
        h.assertTrue(SkySignBlock.height(h.getBlockState(pos)) == SkySignBlock.STEP && sign.text().equals("Station"), "should go up again and say the same");
        h.succeed();
    }

    /** One of them goes in, and it comes back by hand or when the case breaks. */
    @GameTest(template = "empty")
    public static void showcaseGivesItBack(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.SHOWCASE.get());
        ShowcaseBlockEntity showcase = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 2));
        h.useBlock(at, player);
        h.useBlock(at, player);
        h.assertTrue(showcase.shown().getCount() == 1 && player.getMainHandItem().getCount() == 1, "one goes in");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(at, player);
        h.assertTrue(showcase.shown().isEmpty() && player.getInventory().countItem(Items.DIAMOND) == 1, "and comes out");
        showcase.show(new ItemStack(Items.EMERALD));
        h.setBlock(at, Blocks.AIR);
        h.assertItemEntityCountIs(Items.EMERALD, at, 2, 1);
        h.succeed();
    }

    /** A Builder copies a running one without its signal, and a Filler puts one down beside a signal. */
    @GameTest(template = "empty")
    public static void signalCountsHoweverItIsPlaced(GameTestHelper h) {
        BlockPos without = new BlockPos(1, 2, 1), with = new BlockPos(5, 2, 5);
        h.setBlock(with.below(), Blocks.REDSTONE_BLOCK);
        h.setBlock(without, ModBlocks.SMOKE_MACHINE.get().defaultBlockState().setValue(SmokeMachineBlock.POWERED, true));
        h.setBlock(with, ModBlocks.SMOKE_MACHINE.get());
        h.assertBlockProperty(without, SmokeMachineBlock.POWERED, false);
        h.assertBlockProperty(with, SmokeMachineBlock.POWERED, true);
        h.setBlock(without, ModBlocks.DISCO_FLOOR.get().defaultBlockState().setValue(DiscoFloorBlock.LIT, false));
        h.setBlock(with, ModBlocks.DISCO_FLOOR.get());
        h.assertBlockProperty(without, DiscoFloorBlock.LIT, true);
        h.assertBlockProperty(with, DiscoFloorBlock.LIT, false);
        h.succeed();
    }

    private static VoxelShape shape(GameTestHelper h, BlockPos pos) {
        return h.getBlockState(pos).getCollisionShape(h.getLevel(), h.absolutePos(pos));
    }
}
