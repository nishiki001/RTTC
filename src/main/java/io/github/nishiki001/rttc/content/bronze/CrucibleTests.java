package io.github.nishiki001.rttc.content.bronze;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.hearth.HearthMenu;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Bellows are pretended here; the real ones are in KineticTests. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CrucibleTests {
    private static final String EMPTY = "empty";
    private static final BlockPos CONTROLLER = new BlockPos(3, 2, 2); // faces north
    private static final BlockPos LINING = CONTROLLER.south().above();

    private CrucibleTests() {}

    private static CrucibleBlockEntity build(GameTestHelper h) {
        CrucibleBlock.PATTERN.forEach(CONTROLLER, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(CONTROLLER, ModBlocks.CRUCIBLE.get());
        return h.getBlockEntity(CONTROLLER);
    }

    private static void fill(CrucibleBlockEntity be, ItemStack metal1, ItemStack metal2, int charcoal) {
        be.setItem(CrucibleBlockEntity.METAL_1, metal1);
        be.setItem(CrucibleBlockEntity.METAL_2, metal2);
        be.setItem(CrucibleBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, charcoal));
    }

    private static void setHeat(GameTestHelper h, CrucibleBlockEntity be, int heat) {
        CompoundTag tag = be.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("heat", heat);
        be.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    @GameTest(template = EMPTY)
    public static void crucibleNeedsItsLining(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        var materials = CrucibleBlock.PATTERN.materials();
        h.assertTrue(materials.equals(Map.of(ModBlocks.ADOBE_BRICKS.get(), 16, ModBlocks.CRUCIBLE_LINING.get(), 1)), "the wiki says otherwise: " + materials);
        h.assertTrue(be.isFormed(), "should be complete");
        h.setBlock(LINING.above(), Blocks.STONE);
        h.assertFalse(be.isFormed(), "the lining must stay open");
        h.setBlock(LINING.above(), Blocks.AIR);
        h.setBlock(LINING, ModBlocks.ADOBE_BRICKS.get());
        h.assertFalse(be.isFormed(), "bricks are no lining");
        h.succeed();
    }

    /** Starts cold, with the metals the other way around than in the recipe. */
    @GameTest(template = EMPTY, timeoutTicks = 1500)
    public static void crucibleMakesBronze(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        fill(be, new ItemStack(ModItems.TIN_INGOT.get(), 2), new ItemStack(Items.COPPER_INGOT, 7), 4);
        h.runAfterDelay(10, () -> {
            h.assertTrue(be.canLight(), "should be ready, but " + be.problem());
            be.setLit(true);
        });
        h.onEachTick(() -> {
            be.blow();
            be.blow();
        });
        h.runAfterDelay(400, () -> {
            h.assertTrue(be.heat() > 600 && be.heat() < CrucibleBlockEntity.MELTING, "should still be heating up: " + be.heat());
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, false);
        });
        h.runAfterDelay(600, () -> {
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, true);
            h.assertTrue(be.getItem(CrucibleBlockEntity.OUTPUT).isEmpty(), "too fast");
        });
        h.runAfterDelay(1330, () -> {
            ItemStack made = be.getItem(CrucibleBlockEntity.OUTPUT);
            h.assertTrue(made.is(ModItems.BRONZE_INGOT.get()) && made.getCount() == 6, "should be 6 bronze, is " + made);
            h.assertTrue(be.getItem(CrucibleBlockEntity.METAL_1).isEmpty() && be.getItem(CrucibleBlockEntity.METAL_2).getCount() == 1, "1 copper should be left");
            h.assertFalse(be.isLit(), "should go out without tin");
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, false);
            h.succeed();
        });
    }

    /** What happens when one of the bellows stops: it stays hot for a while, then the work waits and the fire burns on. */
    @GameTest(template = EMPTY, timeoutTicks = 800)
    public static void crucibleWaitsWhenItIsTooCold(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        fill(be, new ItemStack(Items.COPPER_INGOT, 3), new ItemStack(ModItems.TIN_INGOT.get()), 3);
        setHeat(h, be, CrucibleBlockEntity.MELTING + 100);
        int[] bellows = {1};
        h.onEachTick(() -> {
            for (int i = 0; i < bellows[0]; i++) {
                be.blow();
            }
        });
        h.runAfterDelay(2, () -> be.setLit(true));
        h.runAfterDelay(50, () -> h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, true));
        h.runAfterDelay(300, () -> {
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, false);
            h.assertTrue(be.isLit() && be.getItem(CrucibleBlockEntity.OUTPUT).isEmpty(), "one of the bellows must not be enough");
            bellows[0] = 5; // as good as two; what was done is not lost
        });
        h.runAfterDelay(720, () -> {
            h.assertTrue(be.getItem(CrucibleBlockEntity.OUTPUT).getCount() == 3 && be.heat() <= CrucibleBlockEntity.MAX_HEAT, "should have finished, heat " + be.heat());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void crucibleGoesOutWithoutItsLining(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        fill(be, new ItemStack(Items.COPPER_INGOT, 3), new ItemStack(ModItems.TIN_INGOT.get()), 2);
        setHeat(h, be, CrucibleBlockEntity.MAX_HEAT);
        h.runAfterDelay(5, () -> be.setLit(true));
        h.runAfterDelay(20, () -> {
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, true);
            h.destroyBlock(LINING);
        });
        h.runAfterDelay(50, () -> {
            h.assertFalse(be.isLit(), "should go out");
            h.assertBlockProperty(CONTROLLER, CrucibleBlock.HOT, false);
            h.assertTrue(be.heat() < CrucibleBlockEntity.MAX_HEAT, "should cool down");
            h.succeed();
        });
    }

    /** One hopper for everything must not fill both slots with copper. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void crucibleWorksWithHoppers(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        h.setBlock(CONTROLLER.north(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.SOUTH));
        h.setBlock(CONTROLLER.below(), Blocks.HOPPER);
        HopperBlockEntity in = h.getBlockEntity(CONTROLLER.north()), out = h.getBlockEntity(CONTROLLER.below());
        in.setItem(0, new ItemStack(Items.COPPER_INGOT, 5));
        in.setItem(1, new ItemStack(Items.IRON_INGOT));
        in.setItem(2, new ItemStack(ModItems.TIN_INGOT.get()));
        in.setItem(3, new ItemStack(Items.CHARCOAL));
        be.setItem(CrucibleBlockEntity.OUTPUT, new ItemStack(ModItems.BRONZE_INGOT.get(), 2));
        h.succeedWhen(() -> {
            h.assertTrue(be.getItem(CrucibleBlockEntity.METAL_1).getCount() == 5 && be.getItem(CrucibleBlockEntity.METAL_2).is(ModItems.TIN_INGOT.get()),
                    "copper and tin should each have a slot");
            h.assertTrue(be.canLight() && in.countItem(Items.IRON_INGOT) == 1, "only iron should stay behind");
            h.assertTrue(out.countItem(ModItems.BRONZE_INGOT.get()) == 2 && out.countItem(Items.COPPER_INGOT) == 0, "only bronze should come out");
        });
    }

    @GameTest(template = EMPTY)
    public static void crucibleMenuSortsShiftClicks(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        AbstractContainerMenu menu = be.createMenu(1, player.getInventory(), player);
        ItemStack[] stacks = {new ItemStack(Items.COPPER_INGOT, 64), new ItemStack(Items.COPPER_INGOT, 5), new ItemStack(ModItems.TIN_INGOT.get(), 5),
                new ItemStack(Items.CHARCOAL, 5), new ItemStack(ModItems.BRONZE_INGOT.get(), 5)};
        be.setItem(CrucibleBlockEntity.OUTPUT, new ItemStack(ModItems.BRONZE_INGOT.get()));
        for (int i = 0; i < stacks.length; i++) {
            player.getInventory().setItem(i, stacks[i].copy());
        }
        for (int i = 0; i < stacks.length; i++) {
            menu.quickMoveStack(player, CrucibleBlockEntity.SLOTS + 27 + i);
        }
        int[] expected = {64, 5, 5, 1};
        for (int slot = 0; slot < expected.length; slot++) {
            h.assertTrue(be.getItem(slot).getCount() == expected[slot], "slot " + slot + " has " + be.getItem(slot));
        }
        h.assertTrue(be.getItem(CrucibleBlockEntity.METAL_2).is(ModItems.TIN_INGOT.get()), "the second copper stack must not take the tin's place");
        h.assertTrue(player.getInventory().countItem(Items.COPPER_INGOT) == 5 && player.getInventory().countItem(ModItems.BRONZE_INGOT.get()) == 5,
                "nothing may be lost or copied");

        ItemStack lighter = new ItemStack(Items.FLINT_AND_STEEL);
        menu.setCarried(lighter);
        h.setBlock(LINING, Blocks.AIR);
        menu.clickMenuButton(player, HearthMenu.IGNITE);
        h.assertTrue(!be.isLit() && lighter.getDamageValue() == 0, "must not light without its lining");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void crucibleStaysHotWhenSaved(GameTestHelper h) {
        CrucibleBlockEntity be = build(h);
        setHeat(h, be, 900);
        var registries = h.getLevel().registryAccess();
        CrucibleBlockEntity loaded = new CrucibleBlockEntity(be.getBlockPos(), be.getBlockState().setValue(HearthBlock.LIT, true));
        h.assertTrue(loaded.heat() == CrucibleBlockEntity.COLD, "a new one is cold");
        loaded.loadWithComponents(be.saveWithoutMetadata(registries), registries);
        h.assertTrue(loaded.heat() == 900, "should be 900, is " + loaded.heat());
        h.succeed();
    }
}
