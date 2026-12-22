package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SteelTests {
    private static final String EMPTY = "empty";
    private static final BlockPos CONTROLLER = new BlockPos(4, 2, 1);

    private SteelTests() {}

    private static <T extends BlockEntity> T build(GameTestHelper h, Block controller) {
        ((MultiblockController) controller).multiblock().forEach(CONTROLLER, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(CONTROLLER, controller.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        return h.getBlockEntity(CONTROLLER);
    }

    private static void set(GameTestHelper h, BlockEntity machine, String key, int value) {
        CompoundTag tag = machine.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt(key, value);
        machine.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static CokeOvenBlockEntity cokeOven(GameTestHelper h, ItemStack input) {
        CokeOvenBlockEntity oven = build(h, ModBlocks.COKE_OVEN.get());
        oven.items.insertItem(CokeOvenBlockEntity.INPUT, input, false);
        set(h, oven, "progress", CokeOvenBlockEntity.TICKS - 5);
        return oven;
    }

    private static ItemStack click(GameTestHelper h, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockPos pos = h.absolutePos(CONTROLLER);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        if (held.isEmpty()) {
            h.getLevel().getBlockState(pos).useWithoutItem(h.getLevel(), player, hit);
        } else {
            h.getLevel().getBlockState(pos).useItemOn(held, h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        }
        return player.getMainHandItem();
    }

    @GameTest(template = EMPTY)
    public static void cokeOvenBakesCoal(GameTestHelper h) {
        CokeOvenBlockEntity oven = cokeOven(h, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(CONTROLLER, CokeOvenBlock.LIT, true);
            h.assertTrue(oven.items.getStackInSlot(CokeOvenBlockEntity.INPUT).getCount() == 1, "should use one coal");
            h.assertTrue(oven.items.getStackInSlot(CokeOvenBlockEntity.OUTPUT).is(ModItems.COKE), "should make coke");
            h.assertTrue(oven.tank.getFluidAmount() == 250, "should make creosote");
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            h.assertTrue(click(h, player, ItemStack.EMPTY).is(ModItems.COKE), "an empty hand should get the coke");
            h.assertTrue(click(h, player, new ItemStack(Items.COAL, 3)).isEmpty() && oven.items.getStackInSlot(CokeOvenBlockEntity.INPUT).getCount() == 4,
                    "should take coal by hand");
            oven.tank.fill(new FluidStack(ModFluids.CREOSOTE, 750), IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(click(h, player, new ItemStack(Items.BUCKET)).is(ModItems.CREOSOTE_BUCKET) && oven.tank.isEmpty(), "should fill a bucket");
            h.succeed();
        });
    }

    /** What burns off is better than an oven that stops because of its waste. */
    @GameTest(template = EMPTY)
    public static void cokeOvenGoesOnWithFullTank(GameTestHelper h) {
        CokeOvenBlockEntity oven = cokeOven(h, new ItemStack(Items.OAK_LOG));
        oven.tank.fill(new FluidStack(ModFluids.CREOSOTE, CokeOvenBlockEntity.CAPACITY), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(10, () -> {
            h.assertTrue(oven.items.getStackInSlot(CokeOvenBlockEntity.OUTPUT).is(Items.CHARCOAL), "should make charcoal");
            h.assertTrue(oven.tank.getFluidAmount() == CokeOvenBlockEntity.CAPACITY, "should stay full");
            h.assertBlockProperty(CONTROLLER, CokeOvenBlock.LIT, false);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void cokeOvenStopsWithoutWallOrRoom(GameTestHelper h) {
        CokeOvenBlockEntity oven = cokeOven(h, new ItemStack(Items.COAL, 2));
        h.setBlock(CONTROLLER.above(), Blocks.AIR);
        oven.items.setStackInSlot(CokeOvenBlockEntity.OUTPUT, new ItemStack(ModItems.COKE.get(), 64));
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(CONTROLLER, CokeOvenBlock.LIT, false);
            oven.items.extractItem(CokeOvenBlockEntity.OUTPUT, 64, false);
            h.runAfterDelay(10, () -> {
                h.assertBlockProperty(CONTROLLER, CokeOvenBlock.LIT, false);
                h.assertTrue(oven.items.getStackInSlot(CokeOvenBlockEntity.INPUT).getCount() == 2, "should not bake with a hole in the wall");
                h.succeed();
            });
        });
    }

    /** Pipes and actuators: coal goes in, only coke comes out, and creosote comes out of the hatch but not in. */
    @GameTest(template = EMPTY)
    public static void cokeOvenFromOutside(GameTestHelper h) {
        CokeOvenBlockEntity oven = cokeOven(h, new ItemStack(Items.COAL, 2));
        oven.items.setStackInSlot(CokeOvenBlockEntity.OUTPUT, new ItemStack(ModItems.COKE.get(), 5));
        oven.tank.fill(new FluidStack(ModFluids.CREOSOTE, 1000), IFluidHandler.FluidAction.EXECUTE);
        IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(CONTROLLER), Direction.NORTH);
        h.assertTrue(items.extractItem(0, 1, true).isEmpty() && items.extractItem(1, 5, true).getCount() == 5, "only coke should come out");
        h.assertTrue(items.insertItem(0, new ItemStack(Items.STONE), true).getCount() == 1 && items.insertItem(0, new ItemStack(Items.COAL), true).isEmpty(),
                "only coal should go in");
        BlockPos hatch = CONTROLLER.south().above(2);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(hatch), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.CREOSOTE, 100), IFluidHandler.FluidAction.SIMULATE) == 0, "nothing should go in through the hatch");
        h.setBlock(hatch.above(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        FluidStack taken = tank.drain(400, IFluidHandler.FluidAction.EXECUTE);
        TankBlockEntity above = h.getBlockEntity(hatch.above());
        h.assertTrue(taken.is(ModFluids.CREOSOTE.get()) && above.tank.fill(taken, IFluidHandler.FluidAction.EXECUTE) == 400, "creosote should come out into a tank");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void cokeBurnsLong(GameTestHelper h) {
        int coke = new ItemStack(ModItems.COKE.get()).getBurnTime(RecipeType.SMELTING), coal = new ItemStack(Items.COAL).getBurnTime(RecipeType.SMELTING);
        h.assertTrue(coke == 2 * coal, "coke should burn twice as long as coal, not " + coke);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void creosoteCanBePoured(GameTestHelper h) {
        BlockPos pos = new BlockPos(2, 2, 2);
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.CREOSOTE.get());
        h.runAfterDelay(20, () -> {
            h.assertBlockPresent(ModBlocks.CREOSOTE.get(), pos.east());
            h.succeed();
        });
    }
}
