package io.github.nishiki001.rttc.content.wood;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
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
        h.assertTrue(menu.clickMenuButton(player, ParquetPattern.HERRINGBONE.ordinal()) && !menu.clickMenuButton(player, ParquetPattern.values().length), "only the buttons that there are");
        ParquetBlock block = ModBlocks.PARQUET.get(ParquetPattern.HERRINGBONE).get();
        ItemStack wanted = block.stack(Wood.BIRCH, Wood.WARPED, 2);
        h.assertTrue(ItemStack.matches(menu.getSlot(RESULT).getItem(), wanted), "should offer two, not " + menu.getSlot(RESULT).getItem());
        menu.clicked(RESULT, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().getCount() == 2 && menu.getSlot(0).getItem().getCount() == 9 && menu.getSlot(1).getItem().getCount() == 6, "one of each");
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(RESULT, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().countItem(block.asItem()) == 12 && menu.getSlot(0).getItem().getCount() == 3 && !menu.getSlot(1).hasItem(), "six more of each, has " + player.getInventory().countItem(block.asItem()));
        h.succeed();
    }

    /** The item becomes the block, and the block the same item again. */
    @GameTest(template = "empty")
    public static void parquetKeepsItsWoods(GameTestHelper h) {
        ParquetBlock block = ModBlocks.PARQUET.get(ParquetPattern.PINWHEEL).get();
        ItemStack stack = block.stack(Wood.CRIMSON, Wood.WALNUT, 1);
        BlockState state = block.stateOf(stack);
        h.assertTrue(state.getValue(ParquetBlock.FIRST) == Wood.CRIMSON && state.getValue(ParquetBlock.SECOND) == Wood.WALNUT, "should be crimson and walnut");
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
