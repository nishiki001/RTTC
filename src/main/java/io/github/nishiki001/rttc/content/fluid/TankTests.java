package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.registry.ModFluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TankTests {
    private static final String EMPTY = "empty";
    private static final BlockPos TANK = new BlockPos(2, 2, 2);

    private static final int STILL = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private TankTests() {}

    private static TankBlockEntity tank(GameTestHelper h, TankMaterial material) {
        h.setBlock(TANK, ModBlocks.TANKS.get(material).get());
        return h.getBlockEntity(TANK);
    }

    private static int fill(TankBlockEntity tank, Fluid fluid, int amount) {
        return tank.tank.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
    }

    private static void click(GameTestHelper h, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = h.absolutePos(TANK);
        h.assertTrue(h.getLevel().getBlockState(pos).useItemOn(stack, h.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).consumesAction(), "should not pour it over the tank");
    }

    @GameTest(template = EMPTY)
    public static void tanksHoldOneFluid(GameTestHelper h) {
        for (TankMaterial material : TankMaterial.values()) {
            TankBlockEntity tank = tank(h, material);
            h.assertTrue(fill(tank, Fluids.LAVA, 1_000_000) == material.buckets * 1000, material + " should hold " + material.buckets + " buckets");
            h.assertTrue(fill(tank, Fluids.WATER, 1000) == 0 && tank.signal() == 15, "one fluid at a time");
            tank.tank.drain(material.buckets * 1000 - 1, IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(tank.signal() == 1, "a comparator should see the last drop");
            h.destroyBlock(TANK);
        }
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void bucketsWorkOnTanks(GameTestHelper h) {
        TankBlockEntity tank = tank(h, TankMaterial.GLASS);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        click(h, player, new ItemStack(Items.WATER_BUCKET));
        h.assertTrue(player.getMainHandItem().is(Items.BUCKET) && tank.tank.getFluidAmount() == 1000, "should take the water");
        click(h, player, new ItemStack(Items.LAVA_BUCKET));
        h.assertTrue(player.getMainHandItem().is(Items.LAVA_BUCKET), "should not mix");
        click(h, player, new ItemStack(Items.BUCKET));
        h.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET) && tank.tank.isEmpty(), "should give it back");
        h.succeed();
    }

    /** Broken, carried and put down again, or made into a bigger one: what is in it stays. */
    @GameTest(template = EMPTY)
    public static void tanksKeepTheirFluid(GameTestHelper h) {
        TankBlockEntity tank = tank(h, TankMaterial.GLASS);
        fill(tank, Fluids.WATER, 5500);
        BlockPos pos = h.absolutePos(TANK);
        ItemStack dropped = Block.getDrops(tank.getBlockState(), h.getLevel(), pos, tank).getFirst();
        SimpleFluidContent content = dropped.get(ModDataComponents.FLUID.get());
        h.assertTrue(content != null && content.getAmount() == 5500, "the item should have the water");

        h.destroyBlock(TANK);
        TankBlockEntity placed = tank(h, TankMaterial.GLASS);
        placed.applyComponentsFromItemStack(dropped);
        h.assertTrue(placed.tank.getFluidAmount() == 5500, "should be back in the block");
        placed.tank.drain(5500, IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(ItemStack.isSameItemSameComponents(Block.getDrops(placed.getBlockState(), h.getLevel(), pos, placed).getFirst(),
                new ItemStack(ModBlocks.TANKS.get(TankMaterial.GLASS))), "an empty one should stack with a new one");

        ItemStack none = ItemStack.EMPTY, plate = new ItemStack(ModItems.COPPER_PLATE.get());
        CraftingInput grid = CraftingInput.of(3, 3, List.of(none, plate, none, plate, dropped, plate, none, plate, none));
        ItemStack bigger = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel())
                .map(r -> r.value().assemble(grid, h.getLevel().registryAccess())).orElse(none);
        h.assertTrue(bigger.is(ModBlocks.TANKS.get(TankMaterial.COPPER).asItem()) && bigger.has(ModDataComponents.FLUID.get())
                && bigger.get(ModDataComponents.FLUID.get()).getAmount() == 5500, "the copper tank should have the water, got " + bigger);
        h.succeed();
    }

    /** A hole of 2 × 1 with a deeper end: from the bottom up, never beside the gate, and not while there is a signal. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void floodGateFillsFromTheBottom(GameTestHelper h) {
        BlockPos gate = new BlockPos(3, 4, 3), deep = new BlockPos(4, 2, 3);
        for (BlockPos pos : BlockPos.betweenClosed(2, 1, 2, 5, 4, 4)) {
            h.setBlock(pos, Blocks.STONE);
        }
        for (BlockPos pos : List.of(deep, deep.above(), gate.below())) {
            h.setBlock(pos, Blocks.AIR);
        }
        h.setBlock(deep, Blocks.SHORT_GRASS);
        h.setBlock(gate.east(), Blocks.AIR);
        h.setBlock(gate, ModBlocks.FLOOD_GATE.get());
        h.setBlock(gate.above(), Blocks.REDSTONE_BLOCK);
        IFluidHandler inlet = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(gate), Direction.WEST);
        h.assertTrue(inlet.fill(new FluidStack(ModFluids.STEAM.get(), 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "nobody can pour out steam");
        h.assertTrue(inlet.fill(new FluidStack(Fluids.LAVA, 9000), IFluidHandler.FluidAction.EXECUTE) == 4000 && inlet.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "takes 4 buckets and keeps them");
        h.runAfterDelay(15, () -> {
            h.assertBlockPresent(Blocks.SHORT_GRASS, deep);
            h.setBlock(gate.above(), Blocks.AIR);
        });
        h.onEachTick(() -> h.assertTrue(isLava(h, deep) || !isLava(h, gate.below()), "the deepest first"));
        h.runAfterDelay(60, () -> {
            h.assertTrue(isLava(h, deep) && isLava(h, deep.above()) && isLava(h, gate.below()), "should be full");
            h.assertTrue(inlet.getFluidInTank(0).getAmount() == 1000 && h.getBlockState(gate.east()).isAir(), "one bucket is left, and nothing is beside the gate");
            h.succeed();
        });
    }

    /** As wide as it reaches and 24 deep. All is full already but the start and one place far from it. */
    @GameTest(template = EMPTY, batch = "flood_gate_deep", timeoutTicks = 400)
    public static void floodGateFillsADeepLake(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int reach = FloodGateBlockEntity.REACH, deep = 24;
        BlockPos gate = h.absolutePos(new BlockPos(0, 90, 1600)), top = gate.below(), corner = top.offset(-reach, 1 - deep, -reach), far = top.offset(reach, 0, reach);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(gate), 2).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        FloodGateBlockEntity[] flood = new FloodGateBlockEntity[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(corner.offset(-1, -1, -1), top.offset(reach + 1, 0, reach + 1)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), STILL));
                    BlockPos.betweenClosed(corner, top.offset(reach, 0, reach)).forEach(pos -> level.setBlock(pos, Blocks.LAVA.defaultBlockState(), STILL));
                    List.of(top, far).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL));
                    level.setBlock(gate, ModBlocks.FLOOD_GATE.get().defaultBlockState(), STILL);
                    flood[0] = (FloodGateBlockEntity) level.getBlockEntity(gate);
                    flood[0].inlet.fill(new FluidStack(Fluids.LAVA, 4000), IFluidHandler.FluidAction.EXECUTE);
                })
                .thenWaitUntil(() -> h.assertTrue(level.getFluidState(top).isSourceOfType(Fluids.LAVA) && level.getFluidState(far).isSourceOfType(Fluids.LAVA), "should fill the top, says " + flood[0].describe().getString()))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(corner.offset(-1, -1, -1), gate.offset(reach + 1, 0, reach + 1)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                }).thenSucceed();
    }

    private static boolean isLava(GameTestHelper h, BlockPos pos) {
        return h.getBlockState(pos).getFluidState().isSourceOfType(Fluids.LAVA);
    }
}
