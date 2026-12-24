package io.github.nishiki001.rttc.content.farming;

import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.effect.MobEffects;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlockEntity;
import java.util.stream.IntStream;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.machine.TwoHigh;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FarmingTests {
    private static final String EMPTY = "empty";
    private static final BlockPos GROUND = new BlockPos(3, 1, 3), WATER = GROUND.above(), TOP = WATER.above();

    private FarmingTests() {}

    /** One block of water in a stone basin with a dirt floor, and light. */
    private static void paddy(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(GROUND.offset(-1, 0, -1), WATER.offset(1, 0, 1))) {
            h.setBlock(pos, Blocks.STONE);
        }
        h.setBlock(GROUND, Blocks.DIRT);
        h.setBlock(WATER, Blocks.WATER);
        h.setBlock(TOP.east(), Blocks.GLOWSTONE);
    }

    /** As if the player clicked on top of the block. */
    private static void use(GameTestHelper h, ItemStack stack, BlockPos pos) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = h.absolutePos(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
    }

    private static void randomTicks(GameTestHelper h, BlockPos pos, int count) {
        for (int i = 0; i < count; i++) {
            BlockState state = h.getBlockState(pos);
            if (state.isRandomlyTicking()) {
                state.randomTick(h.getLevel(), h.absolutePos(pos), h.getLevel().random);
            }
        }
    }

    @GameTest(template = EMPTY)
    public static void hoesWorkUnderShallowWaterOnly(GameTestHelper h) {
        paddy(h);
        h.setBlock(TOP, Blocks.WATER);
        use(h, new ItemStack(Items.IRON_HOE), GROUND);
        h.assertBlockPresent(Blocks.DIRT, GROUND); // too deep
        h.setBlock(TOP, Blocks.AIR);
        use(h, new ItemStack(ModItems.FLINT_HOE.get()), GROUND);
        h.assertBlockPresent(Blocks.FARMLAND, GROUND);
        h.assertBlockPresent(Blocks.WATER, WATER);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void riceGrowsNewEarsAfterTheHarvest(GameTestHelper h) {
        paddy(h);
        ItemStack rice = new ItemStack(ModItems.RICE.get());
        use(h, rice, GROUND);
        h.assertBlockPresent(Blocks.WATER, WATER); // not on dirt
        h.setBlock(GROUND, Blocks.FARMLAND);
        use(h, rice, GROUND);
        h.assertBlockPresent(ModBlocks.RICE.get(), WATER);
        h.assertTrue(rice.isEmpty() && h.getBlockState(WATER).getFluidState().isSource(), "should be planted, and the water should stay");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(h.getLevel().getRawBrightness(h.absolutePos(TOP), 0) >= 9, "the light needs a moment")).thenExecute(() -> {
            for (int harvest = 0; harvest < 2; harvest++) {
                randomTicks(h, WATER, 400);
                h.assertBlockPresent(ModBlocks.RICE_EARS.get(), TOP);
                randomTicks(h, TOP, 400);
                BlockState ears = h.getBlockState(TOP);
                h.assertTrue(((CropBlock) ears.getBlock()).isMaxAge(ears), "the ears should be ripe");
                h.assertTrue(Block.getDrops(ears, h.getLevel(), h.absolutePos(TOP), null).stream().allMatch(s -> s.is(ModItems.RICE.get())), "should give rice");
                h.assertFalse(Block.getDrops(ears, h.getLevel(), h.absolutePos(TOP), null).isEmpty(), "ripe ears should give something");
                h.destroyBlock(TOP);
                h.assertBlockPresent(ModBlocks.RICE.get(), WATER);
            }
        }).thenSucceed();
    }

    @GameTest(template = EMPTY)
    public static void brokenRiceLeavesTheWater(GameTestHelper h) {
        paddy(h);
        h.setBlock(GROUND, Blocks.FARMLAND);
        h.setBlock(WATER, ModBlocks.RICE.get().defaultBlockState().setValue(RiceBlock.AGE, RiceBlock.MAX_AGE));
        h.setBlock(TOP, ModBlocks.RICE_EARS.get());
        h.destroyBlock(WATER);
        h.assertBlockPresent(Blocks.WATER, WATER);
        h.assertBlockPresent(Blocks.AIR, TOP);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void flaxGivesString(GameTestHelper h) {
        h.setBlock(GROUND, Blocks.FARMLAND);
        h.setBlock(WATER.east(), Blocks.GLOWSTONE);
        use(h, new ItemStack(ModItems.FLAX_SEEDS.get()), GROUND);
        h.assertBlockPresent(ModBlocks.FLAX.get(), WATER);
        h.runAfterDelay(20, () -> {
            h.setBlock(WATER, ModBlocks.FLAX.get().getStateForAge(CropBlock.MAX_AGE));
            var drops = Block.getDrops(h.getBlockState(WATER), h.getLevel(), h.absolutePos(WATER), null);
            h.assertTrue(drops.stream().anyMatch(s -> s.is(Items.STRING)) && drops.stream().allMatch(s -> s.is(Items.STRING) || s.is(ModItems.FLAX_SEEDS.get())),
                    "should give string and seeds, got " + drops);
            h.setBlock(WATER, ModBlocks.FLAX.get());
            h.assertTrue(Block.getDrops(h.getBlockState(WATER), h.getLevel(), h.absolutePos(WATER), null).stream().allMatch(s -> s.is(ModItems.FLAX_SEEDS.get())),
                    "young flax should give only its seed");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void grassDropsOurSeeds(GameTestHelper h) {
        h.setBlock(GROUND, Blocks.GRASS_BLOCK);
        h.setBlock(WATER, Blocks.SHORT_GRASS);
        BlockState grass = h.getBlockState(WATER);
        int flax = 0, rice = 0;
        for (int i = 0; i < 1000; i++) {
            for (ItemStack drop : Block.getDrops(grass, h.getLevel(), h.absolutePos(WATER), null)) {
                flax += drop.is(ModItems.FLAX_SEEDS.get()) ? 1 : 0;
                rice += drop.is(ModItems.RICE.get()) ? 1 : 0;
            }
            h.assertTrue(Block.getDrops(grass, h.getLevel(), h.absolutePos(WATER), null, null, new ItemStack(Items.SHEARS)).stream()
                    .noneMatch(s -> s.is(ModItems.RICE.get())), "shears should only give the grass");
        }
        h.assertTrue(flax > 20 && flax < 130 && rice > 20 && rice < 130, "about 60 of 1000 each, got " + flax + " and " + rice);
        h.succeed();
    }

    /** Its second half goes after the first and must not count again, above all not after shears took the first. */
    @GameTest(template = EMPTY)
    public static void tallGrassDropsSeedsOnce(GameTestHelper h) {
        h.setBlock(GROUND, Blocks.GRASS_BLOCK);
        DoublePlantBlock.placeAt(h.getLevel(), Blocks.TALL_GRASS.defaultBlockState(), h.absolutePos(WATER), Block.UPDATE_CLIENTS);
        BlockState lower = h.getBlockState(WATER);
        h.assertTrue(seeds(h, lower) > 40, "both kinds together should be about 120 of 1000");
        h.setBlock(WATER.above(), Blocks.AIR.defaultBlockState());
        h.assertTrue(seeds(h, lower) == 0, "half a plant should give none");
        h.succeed();
    }

    /** Of 1000 tries. */
    private static int seeds(GameTestHelper h, BlockState grass) {
        int seeds = 0;
        for (int i = 0; i < 1000; i++) {
            seeds += (int) Block.getDrops(grass, h.getLevel(), h.absolutePos(WATER), null).stream()
                    .filter(s -> s.is(ModItems.FLAX_SEEDS.get()) || s.is(ModItems.RICE.get())).count();
        }
        return seeds;
    }

    @GameTest(template = "empty")
    public static void foodGoesIntoCans(GameTestHelper h) {
        ItemStack can = ModItems.TIN_CAN.toStack(), beef = new ItemStack(Items.COOKED_BEEF), carrot = new ItemStack(Items.CARROT);
        h.assertTrue(canned(h, beef, can, can) == 2, "8 points are 2 cans");
        h.assertTrue(canned(h, beef, can) == 0 && canned(h, beef, can, can, can) == 0, "neither fewer nor more");
        h.assertTrue(canned(h, carrot, carrot, can) == 1 && canned(h, carrot, can) == 0, "6 points are 1 can, 3 are none");
        h.assertTrue(canned(h, new ItemStack(Items.MUSHROOM_STEW), can) == 0 && canned(h, new ItemStack(Items.ROTTEN_FLESH), can) == 0
                && canned(h, new ItemStack(Items.GOLDEN_APPLE), can) == 0 && canned(h, new ItemStack(Items.STICK), can) == 0
                && canned(h, new ItemStack(Items.OMINOUS_BOTTLE), beef, can, can) == 0, "not everything");
        h.assertTrue(canned(h, ModItems.CANNED_FOOD.toStack(), can) == 0, "only once");
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(10);
        ItemStack left = ModItems.CANNED_FOOD.toStack().finishUsingItem(h.getLevel(), player);
        h.assertTrue(left.is(ModItems.TIN_CAN) && player.getFoodData().getFoodLevel() == 14, "should be eaten, but not the can");
        h.succeed();
    }

    private static int canned(GameTestHelper h, ItemStack... stacks) {
        CraftingInput input = CraftingInput.of(2, 2, IntStream.range(0, 4).mapToObj(i -> i < stacks.length ? stacks[i] : ItemStack.EMPTY).toList());
        return h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).map(r -> r.value().assemble(input, h.getLevel().registryAccess()).getCount()).orElse(0);
    }

    /** Beans and steam go in, and a cup is needed, too. The second one is too much. */
    @GameTest(template = "empty")
    public static void coffeeKeepsAwake(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.COFFEE_MACHINE.get());
        CoffeeMachineBlockEntity machine = h.getBlockEntity(pos);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.CUP.toStack());
        h.useBlock(pos, player);
        h.assertTrue(player.getMainHandItem().is(ModItems.CUP), "nothing in it");
        h.assertTrue(!machine.beans.insertItem(0, ModItems.COFFEE_BEANS.toStack(), false).isEmpty() && machine.beans.insertItem(0, ModItems.ROASTED_COFFEE_BEANS.toStack(2), false).isEmpty(), "only roasted ones");
        machine.inlet.fill(new FluidStack(ModFluids.STEAM.get(), CoffeeMachineBlockEntity.STEAM), IFluidHandler.FluidAction.EXECUTE);
        h.useBlock(pos, player);
        h.assertTrue(player.getMainHandItem().is(ModItems.COFFEE) && machine.beans.getStackInSlot(0).getCount() == 1 && machine.inlet.getFluidInTank(0).isEmpty(), "one cup");
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0, true, true)); // like a beacon
        player.setItemInHand(InteractionHand.MAIN_HAND, player.getMainHandItem().finishUsingItem(h.getLevel(), player));
        h.assertTrue(player.getMainHandItem().is(ModItems.CUP) && player.hasEffect(MobEffects.DIG_SPEED) && player.hasEffect(MobEffects.MOVEMENT_SPEED) && !player.hasEffect(MobEffects.CONFUSION), "awake");
        ModItems.COFFEE.toStack().finishUsingItem(h.getLevel(), player);
        h.assertTrue(player.hasEffect(MobEffects.CONFUSION), "too much");
        h.succeed();
    }

    /** About one in 25 leaves, but not with shears. */
    @GameTest(template = "empty")
    public static void leavesDropCoffee(GameTestHelper h) {
        var leaves = Blocks.JUNGLE_LEAVES.defaultBlockState();
        int beans = 0;
        for (int i = 0; i < 2000; i++) {
            beans += (int) Block.getDrops(leaves, h.getLevel(), h.absolutePos(WATER), null).stream().filter(s -> s.is(ModItems.COFFEE_BEANS)).count();
        }
        h.assertTrue(beans > 40 && beans < 130, "got " + beans);
        h.assertTrue(Block.getDrops(leaves, h.getLevel(), h.absolutePos(WATER), null, null, new ItemStack(Items.SHEARS)).stream().allMatch(s -> s.is(Items.JUNGLE_LEAVES)), "shears take the leaves");
        h.succeed();
    }

    /** Neither monsters nor players trample a field near one. Its shirt can be dyed at either half, and it drops once. */
    @GameTest(template = "empty")
    public static void scarecrowGuardsTheField(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 1), field = new BlockPos(6, 2, 6);
        h.setBlock(at, ModBlocks.SCARECROW.get());
        h.setBlock(at.above(), ModBlocks.SCARECROW.get().defaultBlockState().setValue(TwoHigh.HALF, DoubleBlockHalf.UPPER));
        h.setBlock(field, Blocks.FARMLAND);
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, field.above());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        for (LivingEntity heavy : List.of(zombie, player)) {
            Blocks.FARMLAND.fallOn(h.getLevel(), h.getBlockState(field), h.absolutePos(field), heavy, 10);
            h.assertBlockPresent(Blocks.FARMLAND, field);
        }
        Rabbit rabbit = h.spawnWithNoFreeWill(EntityType.RABBIT, field.above());
        h.assertFalse(EventHooks.canEntityGrief(h.getLevel(), rabbit), "a rabbit keeps away");
        h.assertTrue(EventHooks.canEntityGrief(h.getLevel(), zombie), "others don't care");

        ItemStack dye = new ItemStack(Items.RED_DYE, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);
        BlockPos upper = h.absolutePos(at.above());
        h.getBlockState(at.above()).useItemOn(dye, h.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(upper), Direction.UP, upper, false));
        h.assertBlockProperty(at, DyedBlock.COLOUR, DyeColor.RED);
        h.getLevel().destroyBlock(upper, true);
        h.assertBlockPresent(Blocks.AIR, at);
        h.assertItemEntityCountIs(ModItems.SCARECROW.get(), at, 2, 1);

        Blocks.FARMLAND.fallOn(h.getLevel(), h.getBlockState(field), h.absolutePos(field), zombie, 10);
        h.assertBlockPresent(Blocks.DIRT, field);
        h.succeed();
    }
}
