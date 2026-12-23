package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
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

    /** Ovens from before there were kiln bricks. */
    @GameTest(template = EMPTY)
    public static void oldCokeOvensStillWork(GameTestHelper h) {
        build(h, ModBlocks.COKE_OVEN.get());
        CokeOvenBlock.PATTERN.forEach(CONTROLLER, Direction.NORTH, (pos, part) -> {
            if (part.block() != null && part.block().get() == ModBlocks.KILN_BRICKS.get()) {
                h.setBlock(pos, ModBlocks.FIRE_BRICKS.get());
            }
        });
        h.assertTrue(CokeOvenBlock.PATTERN.status(h.getLevel(), h.absolutePos(CONTROLLER), h.getTestRotation().rotate(Direction.NORTH)) == MultiblockPattern.Status.FORMED, "fire bricks are as good");
        h.succeed();
    }

    private static ItemStack click(GameTestHelper h, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockPos pos = h.absolutePos(CONTROLLER);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        h.getLevel().getBlockState(pos).useItemOn(held, h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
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
            new PanelMenu(1, player.getInventory(), oven).quickMoveStack(player, CokeOvenBlockEntity.OUTPUT);
            h.assertTrue(player.getInventory().countItem(ModItems.COKE.get()) == 1 && oven.items.getStackInSlot(CokeOvenBlockEntity.OUTPUT).isEmpty(), "should get the coke out of its slot");
            h.assertTrue(click(h, player, new ItemStack(Items.COAL, 3)).isEmpty() && oven.items.getStackInSlot(CokeOvenBlockEntity.INPUT).getCount() == 4,
                    "should take coal by hand");
            oven.tank.fill(new FluidStack(ModFluids.CREOSOTE.source, 750), IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(click(h, player, new ItemStack(Items.BUCKET)).is(ModFluids.CREOSOTE.bucket) && oven.tank.isEmpty(), "should fill a bucket");
            h.succeed();
        });
    }

    /** What burns off is better than an oven that stops because of its waste. */
    @GameTest(template = EMPTY)
    public static void cokeOvenGoesOnWithFullTank(GameTestHelper h) {
        CokeOvenBlockEntity oven = cokeOven(h, new ItemStack(Items.OAK_LOG));
        oven.tank.fill(new FluidStack(ModFluids.CREOSOTE.source, CokeOvenBlockEntity.CAPACITY), IFluidHandler.FluidAction.EXECUTE);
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
        oven.tank.fill(new FluidStack(ModFluids.CREOSOTE.source, 1000), IFluidHandler.FluidAction.EXECUTE);
        IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(CONTROLLER), Direction.NORTH);
        h.assertTrue(items.extractItem(0, 1, true).isEmpty() && items.extractItem(1, 5, true).getCount() == 5, "only coke should come out");
        h.assertTrue(items.insertItem(0, new ItemStack(Items.STONE), true).getCount() == 1 && items.insertItem(0, new ItemStack(Items.COAL), true).isEmpty(),
                "only coal should go in");
        BlockPos hatch = CONTROLLER.south().above(2);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(hatch), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.CREOSOTE.source, 100), IFluidHandler.FluidAction.SIMULATE) == 0, "nothing should go in through the hatch");
        h.setBlock(hatch.above(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        FluidStack taken = tank.drain(400, IFluidHandler.FluidAction.EXECUTE);
        TankBlockEntity above = h.getBlockEntity(hatch.above());
        h.assertTrue(taken.is(ModFluids.CREOSOTE.source.get()) && above.tank.fill(taken, IFluidHandler.FluidAction.EXECUTE) == 400, "creosote should come out into a tank");
        h.succeed();
    }

    private static BlastFurnaceBlockEntity blastFurnace(GameTestHelper h, int progress) {
        BlastFurnaceBlockEntity furnace = build(h, ModBlocks.BLAST_FURNACE.get());
        furnace.setItem(BlastFurnaceBlockEntity.IRON, new ItemStack(Items.IRON_INGOT, 2));
        furnace.setItem(BlastFurnaceBlockEntity.FUEL, new ItemStack(ModItems.COKE.get(), 2));
        set(h, furnace, "progress", progress);
        return furnace;
    }

    @GameTest(template = EMPTY)
    public static void blastFurnaceMakesSteel(GameTestHelper h) {
        BlastFurnaceBlockEntity furnace = blastFurnace(h, BlastFurnaceBlockEntity.TICKS_PER_INGOT - 10);
        h.assertFalse(furnace.canPlaceItem(BlastFurnaceBlockEntity.FUEL, new ItemStack(Items.CHARCOAL)), "charcoal isn't hot enough");
        h.assertFalse(furnace.canPlaceItem(BlastFurnaceBlockEntity.IRON, new ItemStack(Items.RAW_IRON)), "it takes ingots, not ore");
        h.runAfterDelay(3, () -> { // the coke has moved into the bar
            h.assertTrue(furnace.isFormed() && furnace.canLight(), "should be ready");
            furnace.setLit(true);
            h.runAfterDelay(20, () -> {
                ItemStack made = furnace.getItem(BlastFurnaceBlockEntity.OUTPUT);
                h.assertTrue(made.is(ModItems.STEEL_INGOT) && made.getCount() == 1, "should make 1 steel, made " + made);
                h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.IRON).getCount() == 1, "should use 1 iron");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void steamMakesSteelFaster(GameTestHelper h) {
        BlastFurnaceBlockEntity furnace = blastFurnace(h, 0);
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(CONTROLLER.south(2)), Direction.SOUTH);
        h.assertTrue(hatch.fill(new FluidStack(ModFluids.STEAM, 200), IFluidHandler.FluidAction.EXECUTE) == 200, "should take steam at the back");
        h.runAfterDelay(3, () -> {
            furnace.setLit(true);
            int before = furnace.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("progress");
            h.runAfterDelay(20, () -> {
                int done = furnace.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("progress") - before;
                h.assertTrue(done >= 57 && done <= 63, "20 ticks of steam should do the work of 60, did " + done);
                h.succeed();
            });
        });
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
        h.setBlock(pos, ModFluids.CREOSOTE.block.get());
        h.runAfterDelay(20, () -> {
            h.assertBlockPresent(ModFluids.CREOSOTE.block.get(), pos.east());
            h.succeed();
        });
    }
}
