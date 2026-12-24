package io.github.nishiki001.rttc.content.wood;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.comfort.CurtainBlock;
import io.github.nishiki001.rttc.content.comfort.TableLampBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WoodTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final int RESULT = 2;

    private WoodTests() {}

    /** One of each kind makes two. Shift takes all at once, and what doesn't fit isn't made. */
    @GameTest(template = "empty")
    public static void benchMakesParquet(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.WOODWORKING_BENCH.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        WoodworkingMenu menu = new WoodworkingMenu(1, player.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(AT)));
        menu.getSlot(0).set(new ItemStack(Items.BIRCH_PLANKS, 10));
        h.assertTrue(menu.getSlot(RESULT).getItem().isEmpty(), "nothing of one kind alone");
        h.assertTrue(!menu.getSlot(1).mayPlace(new ItemStack(Items.STONE)), "stone isn't wood");
        menu.getSlot(1).set(new ItemStack(Items.WARPED_PLANKS, 7));
        h.assertTrue(menu.clickMenuButton(player, ParquetPattern.HERRINGBONE.ordinal()) && !menu.clickMenuButton(player, ModBlocks.WOODWORK.size()), "only the buttons that there are");
        TwoWoodsBlock block = ModBlocks.PARQUET.get(ParquetPattern.HERRINGBONE).get();
        ItemStack wanted = block.stack(Wood.BIRCH, Wood.WARPED, 2);
        h.assertTrue(ItemStack.matches(menu.getSlot(RESULT).getItem(), wanted), "should offer two, not " + menu.getSlot(RESULT).getItem());
        menu.clicked(RESULT, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 2 && menu.getSlot(0).getItem().getCount() == 9 && menu.getSlot(1).getItem().getCount() == 6, "one of each");
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(RESULT, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().countItem(block.asItem()) == 12 && menu.getSlot(0).getItem().getCount() == 3 && !menu.getSlot(1).hasItem(), "six more of each, has " + player.getInventory().countItem(block.asItem()));
        h.succeed();
    }

    /** Four of each for a cupboard, and it isn't offered for less. */
    @GameTest(template = "empty")
    public static void benchMakesFurniture(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.WOODWORKING_BENCH.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        WoodworkingMenu menu = new WoodworkingMenu(1, player.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(AT)));
        menu.clickMenuButton(player, ModBlocks.WOODWORK.indexOf(ModBlocks.CUPBOARD));
        menu.getSlot(0).set(new ItemStack(Items.OAK_PLANKS, 9));
        menu.getSlot(1).set(new ItemStack(Items.CHERRY_PLANKS, 3));
        h.assertTrue(!menu.getSlot(RESULT).hasItem(), "three are not enough");
        menu.getSlot(1).set(new ItemStack(Items.CHERRY_PLANKS, 5));
        menu.clicked(RESULT, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().countItem(ModBlocks.CUPBOARD.asItem()) == 1 && menu.getSlot(0).getItem().getCount() == 5 && menu.getSlot(1).getItem().getCount() == 1, "one cupboard for four of each");
        h.succeed();
    }

    /** Legs only at the outside, and a cupboard gives back what was in it. */
    @GameTest(template = "empty")
    public static void tablesJoinAndCupboardsKeepThings(GameTestHelper h) {
        BlockState table = ModBlocks.TABLE.get().defaultBlockState();
        h.setBlock(AT, table);
        h.setBlock(AT.east(), table.setValue(TwoWoodsBlock.FIRST, Wood.BIRCH));
        h.assertBlockProperty(AT, TableBlock.SIDES.get(Direction.EAST), true);
        h.setBlock(AT.east(), Blocks.AIR);
        h.assertBlockProperty(AT, TableBlock.SIDES.get(Direction.EAST), false);
        BlockPos at = AT.above();
        h.setBlock(at, ModBlocks.CUPBOARD.get());
        var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(at), Direction.UP);
        h.assertTrue(items.getSlots() == 27 && items.insertItem(5, new ItemStack(Items.APPLE, 3), false).isEmpty(), "hoppers can fill it");
        h.getLevel().destroyBlock(h.absolutePos(at), true);
        h.assertItemEntityCountIs(Items.APPLE, at, 2, 3);
        h.succeed();
    }

    /** All that hang together, by hand, but not those on the other side of the window. */
    @GameTest(template = "empty")
    public static void curtainsOpenTogether(GameTestHelper h) {
        BlockState curtain = ModBlocks.CURTAIN.get().defaultBlockState();
        BlockPos other = AT.north();
        BlockPos.betweenClosed(AT, AT.offset(2, 1, 0)).forEach(pos -> h.setBlock(pos, curtain));
        h.setBlock(other, curtain.setValue(CurtainBlock.FACING, Direction.SOUTH));
        h.assertBlockProperty(AT, CurtainBlock.TOP, false);
        h.assertBlockProperty(AT, CurtainBlock.LEFT, false); // who looks at it from the north has the east on their left
        h.assertBlockProperty(AT, CurtainBlock.RIGHT, true);
        h.useBlock(AT.east());
        BlockPos.betweenClosed(AT, AT.offset(2, 1, 0)).forEach(pos -> h.assertBlockProperty(pos, CurtainBlock.OPEN, true));
        h.assertBlockProperty(other, CurtainBlock.OPEN, false);
        h.succeed();
    }

    /** Block by block and in any order, at the window or at one that hangs there already, also while it is open: it always becomes one large curtain. */
    @GameTest(template = "empty")
    public static void largeCurtainHangsInAnyOrder(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.CREATIVE);
        BlockPos corner = new BlockPos(1, 1, 3), end = corner.offset(5, 3, 0);
        BlockPos.betweenClosed(corner.south(), end.south()).forEach(pos -> h.setBlock(pos, Blocks.GLASS));
        Random random = new Random(7);
        List<BlockPos> places = new ArrayList<>();
        BlockPos.betweenClosed(corner, end).forEach(pos -> places.add(pos.immutable()));
        for (int round = 0; round < 40; round++) {
            places.forEach(pos -> h.setBlock(pos, Blocks.AIR));
            Collections.shuffle(places, random);
            boolean open = false;
            for (int i = 0; i < places.size(); i++) {
                BlockPos pos = places.get(i);
                List<Direction> hold = new ArrayList<>(List.of(Direction.SOUTH));
                for (Direction side : List.of(Direction.UP, Direction.EAST, Direction.WEST)) {
                    if (h.getBlockState(pos.relative(side)).is(ModBlocks.CURTAIN)) {
                        hold.add(side);
                    }
                }
                Direction at = hold.get(random.nextInt(hold.size())), face = at.getOpposite();
                BlockPos clicked = h.absolutePos(pos.relative(at));
                BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked).relative(face, 0.5), face, clicked, false);
                ItemStack stack = ModItems.CURTAIN.toStack();
                player.setPos(Vec3.atBottomCenterOf(h.absolutePos(pos.north(2))));
                h.assertTrue(stack.useOn(new UseOnContext(h.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit)).consumesAction(), "hangs at " + pos + " from " + at);
                if (i == places.size() - 5) { // now everything hangs together, or almost
                    h.useBlock(places.getFirst());
                    open = h.getBlockState(places.getFirst()).getValue(CurtainBlock.OPEN);
                }
            }
            for (int look = 0; look < 2; look++) {
                boolean all = h.getBlockState(corner).getValue(CurtainBlock.OPEN);
                for (BlockPos pos : places) {
                    BlockState state = h.getBlockState(pos);
                    h.assertTrue(state.getValue(CurtainBlock.FACING) == Direction.NORTH && state.getValue(CurtainBlock.TOP) == (pos.getY() == end.getY())
                            && state.getValue(CurtainBlock.LEFT) == (pos.getX() == end.getX()) && state.getValue(CurtainBlock.RIGHT) == (pos.getX() == corner.getX()), "round " + round + " " + pos + " " + state);
                    h.assertTrue(state.getValue(CurtainBlock.OPEN) == all, "round " + round + ": part of it is open, look " + look + " at " + pos + " opened " + open);
                }
                h.useBlock(places.getLast());
                h.assertTrue(h.getBlockState(corner).getValue(CurtainBlock.OPEN) != all, "one click moves all of it");
            }
        }
        h.succeed();
    }

    /** By hand and by redstone. */
    @GameTest(template = "empty")
    public static void tableLampSwitches(GameTestHelper h) {
        lampSwitches(h, ModBlocks.TABLE_LAMP.get());
    }

    @GameTest(template = "empty")
    public static void lavaLampSwitches(GameTestHelper h) {
        lampSwitches(h, ModBlocks.LAVA_LAMP.get());
    }

    /** It hangs, and falls without anything to hang on. */
    @GameTest(template = "empty")
    public static void chandelierHangsAndSwitches(GameTestHelper h) {
        h.assertFalse(ModBlocks.CHANDELIER.get().defaultBlockState().canSurvive(h.getLevel(), h.absolutePos(AT)), "nothing to hang on");
        h.setBlock(AT.above(), Blocks.CHAIN);
        lampSwitches(h, ModBlocks.CHANDELIER.get());
        h.setBlock(AT.above(), Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, AT);
    }

    private static void lampSwitches(GameTestHelper h, Block lamp) {
        h.setBlock(AT, lamp);
        h.useBlock(AT);
        h.assertBlockProperty(AT, TableLampBlock.LIT, false);
        h.setBlock(AT.east(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(AT, TableLampBlock.LIT, true);
        h.setBlock(AT.east(), Blocks.AIR);
        h.assertBlockProperty(AT, TableLampBlock.LIT, false);
        h.succeed();
    }

    /** One can sit down on a chair as on a sofa. */
    @GameTest(template = "empty")
    public static void chairSeatsSomebody(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.CHAIR.get().defaultBlockState().setValue(ChairBlock.FACING, Direction.WEST));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        BlockPos pos = h.absolutePos(AT);
        player.setPos(Vec3.atBottomCenterOf(pos.east()));
        h.getBlockState(AT).useWithoutItem(h.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        h.runAfterDelay(5, () -> {
            boolean sits = player.isPassenger() && player.getYRot() == Direction.WEST.toYRot();
            player.stopRiding();
            h.getLevel().getServer().getPlayerList().remove(player);
            h.assertTrue(sits, "should still sit there and look to the west");
            h.succeed();
        });
    }

    /** The item becomes the block, and the block the same item again. */
    @GameTest(template = "empty")
    public static void parquetKeepsItsWoods(GameTestHelper h) {
        TwoWoodsBlock block = ModBlocks.PARQUET.get(ParquetPattern.PINWHEEL).get();
        ItemStack stack = block.stack(Wood.CRIMSON, Wood.WALNUT, 1);
        BlockState state = block.stateOf(stack);
        h.assertTrue(state.getValue(TwoWoodsBlock.FIRST) == Wood.CRIMSON && state.getValue(TwoWoodsBlock.SECOND) == Wood.WALNUT, "should be crimson and walnut");
        h.setBlock(AT, state);
        BlockPos pos = h.absolutePos(AT);
        h.assertTrue(!state.isFlammable(h.getLevel(), pos, Direction.UP), "crimson doesn't burn");
        h.getLevel().destroyBlock(pos, true);
        ItemStack dropped = h.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem).findFirst().orElse(ItemStack.EMPTY);
        h.assertTrue(ItemStack.matches(dropped, stack), "should drop itself, not " + dropped);
        h.succeed();
    }

    /** Whatever the pattern, no pixel is missing or there twice. */
    @GameTest(template = "empty")
    public static void parquetPatternsAreWhole(GameTestHelper h) {
        for (ParquetPattern pattern : ParquetPattern.values()) {
            int area = 0;
            for (boolean first : new boolean[] {true, false}) {
                for (ParquetPattern.Rectangle r : pattern.parts(first)) {
                    area += (r.x2() - r.x1()) * (r.y2() - r.y1());
                }
                h.assertTrue(pattern.parts(first).size() <= 32, pattern + " has too many pieces");
            }
            h.assertTrue(area == ParquetPattern.SIZE * ParquetPattern.SIZE, pattern + " covers " + area);
        }
        h.succeed();
    }
}
