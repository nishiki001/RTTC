package io.github.nishiki001.rttc.content.orchard;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class OrchardTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private OrchardTests() {}

    @GameTest(template = EMPTY)
    public static void saplingsBecomeFruitTrees(GameTestHelper h) {
        BlockPos pos = h.absolutePos(AT);
        for (Fruit fruit : Fruit.values()) {
            h.setBlock(AT.below(), Blocks.DIRT);
            BlockState sapling = ModBlocks.FRUIT_SAPLINGS.get(fruit).get().defaultBlockState();
            h.setBlock(AT, sapling);
            h.assertTrue(fruit.grower.growTree(h.getLevel(), h.getLevel().getChunkSource().getGenerator(), pos, sapling, h.getLevel().random), fruit + " should grow");
            for (int y = 0; y < 3; y++) {
                h.assertBlockPresent(fruit.log.get(), AT.above(y));
            }
            int leaves = 0, bearing = 0;
            for (BlockPos leaf : BlockPos.betweenClosed(AT.offset(-2, 0, -2), AT.offset(2, 4, 2))) {
                if (h.getBlockState(leaf).is(ModBlocks.FRUIT_LEAVES.get(fruit).get())) {
                    leaves++;
                    bearing += FruitLeavesBlock.bears(h.absolutePos(leaf)) ? 1 : 0;
                    h.assertTrue(!h.getBlockState(leaf).getValue(LeavesBlock.PERSISTENT), "they grew there");
                    h.setBlock(leaf, Blocks.AIR);
                }
            }
            h.assertTrue(leaves >= 9 && leaves <= 18 && bearing >= 2, "a small tree with fruit, not " + leaves + " and " + bearing);
            BlockPos.betweenClosed(AT, AT.above(2)).forEach(log -> h.setBlock(log, Blocks.AIR));
        }
        h.killAllEntities();
        h.succeed();
    }

    /** Where fruit can grow. */
    private static BlockPos bearing(GameTestHelper h, boolean bears) {
        for (int x = 0; x < 3; x++) {
            if (FruitLeavesBlock.bears(h.absolutePos(AT.east(x))) == bears) {
                return AT.east(x);
            }
        }
        throw new AssertionError("every third place should bear");
    }

    @GameTest(template = EMPTY)
    public static void fruitIsPickedAndGrowsAgain(GameTestHelper h) {
        FruitLeavesBlock leaves = ModBlocks.FRUIT_LEAVES.get(Fruit.MANGO).get();
        BlockPos yes = bearing(h, true), no = bearing(h, false);
        BlockState fresh = leaves.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
        for (BlockPos leaf : new BlockPos[] {yes, no}) {
            h.setBlock(leaf, fresh);
            for (int i = 0; i < 5; i++) {
                leaves.grow(h.getBlockState(leaf), h.getLevel(), h.absolutePos(leaf));
            }
        }
        h.assertBlockProperty(yes, FruitLeavesBlock.STAGE, FruitLeavesBlock.RIPE);
        h.assertBlockProperty(no, FruitLeavesBlock.STAGE, 0);
        h.useBlock(yes, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertBlockProperty(yes, FruitLeavesBlock.STAGE, 0);
        h.assertItemEntityPresent(ModItems.MANGO.get(), yes, 2);
        h.setBlock(yes, fresh.setValue(LeavesBlock.PERSISTENT, true));
        leaves.grow(h.getBlockState(yes), h.getLevel(), h.absolutePos(yes));
        h.assertBlockProperty(yes, FruitLeavesBlock.STAGE, 0); // decoration
        h.assertTrue(Block.getDrops(fresh.setValue(FruitLeavesBlock.STAGE, FruitLeavesBlock.RIPE), h.getLevel(), h.absolutePos(yes), null).stream().anyMatch(s -> s.is(ModItems.MANGO)), "a ripe one falls");
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void teaIsPickedAgainAndAgain(GameTestHelper h) {
        h.setBlock(AT.below(), Blocks.GRASS_BLOCK);
        TeaBushBlock bush = ModBlocks.TEA_BUSH.get();
        h.setBlock(AT, bush);
        h.assertTrue(bush.pick(h.getBlockState(AT), h.getLevel(), h.absolutePos(AT)).isEmpty(), "too young");
        for (int i = 0; i < TeaBushBlock.MAX_AGE; i++) {
            bush.performBonemeal(h.getLevel(), h.getLevel().random, h.absolutePos(AT), h.getBlockState(AT));
        }
        h.assertTrue(!bush.isValidBonemealTarget(h.getLevel(), h.absolutePos(AT), h.getBlockState(AT)), "it is ready");
        h.useBlock(AT, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertBlockProperty(AT, TeaBushBlock.AGE, 1);
        h.assertItemEntityPresent(ModItems.TEA_LEAVES.get(), AT, 2);
        h.setBlock(AT.below(), Blocks.STONE);
        h.assertBlockPresent(Blocks.AIR, AT);
        h.killAllEntities();
        h.succeed();
    }

    /** Out of the same machine as coffee, and against too much of that. */
    @GameTest(template = EMPTY)
    public static void teaCalmsDown(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.COFFEE_MACHINE.get());
        CoffeeMachineBlockEntity machine = h.getBlockEntity(AT);
        machine.inlet.fill(new FluidStack(ModFluids.STEAM.get(), CoffeeMachineBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(!machine.beans.insertItem(0, ModItems.TEA_LEAVES.toStack(), false).isEmpty() && machine.beans.insertItem(0, ModItems.DRIED_TEA.toStack(), false).isEmpty(), "only dried tea");
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.CUP.toStack());
        h.useBlock(AT, player);
        h.assertTrue(player.getMainHandItem().is(ModItems.TEA), "a cup of tea");
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200));
        h.assertTrue(player.getMainHandItem().finishUsingItem(h.getLevel(), player).is(ModItems.CUP), "the cup stays");
        h.assertTrue(!player.hasEffect(MobEffects.CONFUSION) && player.hasEffect(MobEffects.DIG_SPEED), "only what is bad goes away");
        ModItems.LEMON_TEA.toStack().finishUsingItem(h.getLevel(), player);
        ModItems.HONEY_TEA.toStack().finishUsingItem(h.getLevel(), player);
        h.assertTrue(player.hasEffect(MobEffects.DAMAGE_RESISTANCE) && player.hasEffect(MobEffects.REGENERATION) && player.hasEffect(MobEffects.ABSORPTION), "with something in it");
        ModItems.HONEY_TEA.toStack().finishUsingItem(h.getLevel(), player);
        h.assertTrue(player.getEffect(MobEffects.ABSORPTION).getDuration() > 3000, "the second one lasts as long");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wildPlantsHaveTheFirstOnes(GameTestHelper h) {
        int mangoes = 0, lemons = 0, tea = 0;
        for (int i = 0; i < 2000; i++) {
            mangoes += (int) drops(h, Blocks.JUNGLE_LEAVES).filter(s -> s.is(ModItems.MANGO)).count();
            lemons += (int) drops(h, Blocks.BIRCH_LEAVES).filter(s -> s.is(ModItems.LEMON)).count();
            tea += (int) drops(h, Blocks.FERN).filter(s -> s.is(ModItems.TEA_LEAVES)).count();
        }
        h.assertTrue(mangoes > 15 && mangoes < 80 && lemons > 15 && lemons < 80 && tea > 150 && tea < 350, mangoes + " mangoes, " + lemons + " lemons, " + tea + " tea leaves");
        h.succeed();
    }

    private static Stream<ItemStack> drops(GameTestHelper h, Block block) {
        return Block.getDrops(block.defaultBlockState(), h.getLevel(), h.absolutePos(AT), null).stream();
    }

    /** Only a maple that has grown there gives syrup, and a bottle takes it. */
    @GameTest(template = EMPTY, skyAccess = true)
    public static void mapleGivesSyrup(GameTestHelper h) {
        BlockPos tap = AT.north();
        BlockState sapling = ModBlocks.MAPLE_SAPLING.get().defaultBlockState(), log = ModBlocks.TIMBER.get(Timber.MAPLE).log().get().defaultBlockState();
        BlockState hung = ModBlocks.TREE_TAP.get().defaultBlockState().setValue(TreeTapBlock.FACING, Direction.NORTH);
        h.setBlock(AT.below(), Blocks.DIRT);
        h.setBlock(AT, log);
        h.setBlock(AT.above(), ModBlocks.MAPLE_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        h.setBlock(tap, hung);
        TreeTapBlock.drip(h.getBlockState(tap), h.getLevel(), h.absolutePos(tap));
        h.assertBlockProperty(tap, TreeTapBlock.SYRUP, 0); // built, not grown
        h.setBlock(AT.above(), Blocks.AIR);
        h.setBlock(AT, sapling);
        h.assertBlockPresent(ModBlocks.TREE_TAP.get(), tap);
        h.setBlock(tap, Blocks.AIR);
        ModBlocks.MAPLE_SAPLING.get().advanceTree(h.getLevel(), h.absolutePos(AT), sapling.setValue(SaplingBlock.STAGE, 1), h.getLevel().random);
        h.assertBlockPresent(log.getBlock(), AT);
        h.setBlock(tap, hung);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        for (int i = 0; i < TreeTapBlock.FULL; i++) {
            h.useBlock(tap, player);
            h.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "not full yet");
            TreeTapBlock.drip(h.getBlockState(tap), h.getLevel(), h.absolutePos(tap));
        }
        h.useBlock(tap, player);
        h.assertTrue(player.getMainHandItem().is(ModItems.MAPLE_SYRUP), "a bottle of syrup");
        h.assertBlockProperty(tap, TreeTapBlock.SYRUP, 0);
        h.setBlock(AT, Blocks.AIR);
        h.assertItemEntityPresent(ModItems.TREE_TAP.get(), tap, 4); // it fell off the trunk
        BlockPos.betweenClosed(new BlockPos(0, 2, 0), new BlockPos(7, 11, 7)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        h.killAllEntities();
        h.succeed();
    }

    /** What vanilla's wood can do. */
    @GameTest(template = EMPTY)
    public static void ourWoodIsWood(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        ModBlocks.TIMBER.forEach((timber, parts) -> {
            h.setBlock(AT, parts.log().get());
            player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(h.absolutePos(AT).getCenter(), Direction.UP, h.absolutePos(AT), false)));
            h.assertBlockPresent(parts.strippedLog().get(), AT);
            h.assertTrue(parts.log().get().defaultBlockState().is(BlockTags.LOGS) && parts.planks().toStack().is(ItemTags.PLANKS) && parts.log().toStack().getBurnTime(null) > 0, timber + " should burn and be wood");
            h.assertTrue(parts.planks().get().defaultBlockState().isFlammable(h.getLevel(), h.absolutePos(AT), Direction.UP), timber + " should catch fire");
            var crafted = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(1, 1, List.of(parts.log().toStack())), h.getLevel()).orElseThrow();
            h.assertTrue(crafted.value().getResultItem(h.getLevel().registryAccess()).is(parts.planks().asItem()), "planks from the log");
        });
        h.succeed();
    }

    /** Cups that a pipe has brought are filled one by one into the chest in front. It waits for steam and for room, and loses nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 600)
    public static void coffeeMachineFillsManyCups(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.COFFEE_MACHINE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        h.setBlock(AT.north(), Blocks.CHEST);
        CoffeeMachineBlockEntity machine = h.getBlockEntity(AT);
        ChestBlockEntity chest = h.getBlockEntity(AT.north());
        for (int i = 0; i < chest.getContainerSize(); i++) {
            chest.setItem(i, new ItemStack(Items.STICK));
        }
        ItemStack beans = ModItems.ROASTED_COFFEE_BEANS.toStack(8), cups = ModItems.CUP.toStack(5);
        h.assertTrue(ItemHandlerHelper.insertItemStacked(machine.items, beans, false).isEmpty() && ItemHandlerHelper.insertItemStacked(machine.items, cups, false).isEmpty(), "takes both");
        h.startSequence()
                .thenExecuteAfter(30, () -> h.assertTrue(machine.cups.stack().getCount() == 5, "no steam"))
                .thenExecute(() -> steam(machine, 2))
                .thenExecuteAfter(90, () -> h.assertTrue(machine.cups.stack().getCount() == 4 && chest.countItem(ModItems.COFFEE.get()) == 0, "one waits for room"))
                .thenExecute(() -> chest.setItem(3, ItemStack.EMPTY))
                .thenWaitUntil(() -> h.assertTrue(chest.countItem(ModItems.COFFEE.get()) == 2, "two cups for two cups of steam"))
                .thenExecuteAfter(40, () -> h.assertTrue(chest.countItem(ModItems.COFFEE.get()) == 2 && machine.cups.stack().getCount() == 3 && machine.beans.stack().getCount() == 6, "and no more"))
                .thenExecute(() -> steam(machine, 4))
                .thenWaitUntil(() -> h.assertTrue(chest.countItem(ModItems.COFFEE.get()) == 5 && machine.cups.stack().isEmpty(), "all of them"))
                .thenExecuteAfter(30, () -> h.assertFalse(h.getLevel().getBlockTicks().hasScheduledTick(h.absolutePos(AT), ModBlocks.COFFEE_MACHINE.get()), "rests without cups"))
                .thenSucceed();
    }

    private static void steam(CoffeeMachineBlockEntity machine, int cups) {
        machine.inlet.fill(new FluidStack(ModFluids.STEAM.get(), cups * CoffeeMachineBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE);
    }
}
