package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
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
}
