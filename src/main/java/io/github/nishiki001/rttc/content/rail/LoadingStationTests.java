package io.github.nishiki001.rttc.content.rail;

import static io.github.nishiki001.rttc.content.rail.TrainTests.cart;
import static io.github.nishiki001.rttc.content.rail.TrainTests.couple;
import static io.github.nishiki001.rttc.content.rail.TrainTests.line;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LoadingStationTests {
    private static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    /** Its rails run where those of {@link TrainTests#line} are. */
    private static final BlockPos AT = new BlockPos(4, 2, 1), ITEMS = AT.west(), FLUIDS = AT.east();

    private LoadingStationTests() {}

    private static LoadingStationBlockEntity build(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.LOADING_STATION.get());
        h.setBlock(ITEMS, ModBlocks.ITEM_HATCH.get());
        h.setBlock(FLUIDS, ModBlocks.FLUID_HATCH.get());
        line(h);
        return h.getBlockEntity(AT);
    }

    /** Also the cart that stands beside it. What goes in through the hatches ends up in the train. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void loadingStationFillsAWholeTrain(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        couple(h, chest);
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.UP);
        var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(ITEMS), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.DIESEL.source, 10_000), DO) == 10_000 && items.insertItem(0, new ItemStack(Items.COAL, 40), false).isEmpty(), "takes both");
        h.succeedWhen(() -> h.assertTrue(oil.tank.getFluidAmount() == 10_000 && chest.countItem(Items.COAL) == 40 && station.tank.isEmpty(),
                "should be loaded, has " + oil.tank.getFluidAmount() + " mB and " + chest.countItem(Items.COAL) + " coal"));
    }

    /** Into a chest and a tank at its hatches. Nothing goes back in, and nothing gets lost when there is no room. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void loadingStationUnloads(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        station.setUnloads(true);
        h.setBlock(ITEMS.west(), Blocks.CHEST);
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        MinecartChest chest = cart(h, EntityType.CHEST_MINECART, 2.9, 3);
        couple(h, chest);
        oil.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, 20_000));
        chest.setItem(3, new ItemStack(Items.IRON_INGOT, 50));
        IFluidHandler tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(FLUIDS), Direction.UP);
        h.assertTrue(tank.fill(new FluidStack(ModFluids.DIESEL.source, 1000), DO) == 0, "takes nothing while it unloads");
        h.succeedWhen(() -> {
            ChestBlockEntity there = h.getBlockEntity(ITEMS.west());
            h.assertTrue(oil.tank.isEmpty() && station.tank.getFluidAmount() == 20_000, "the oil should wait in the station, has " + station.tank.getFluidAmount());
            h.assertTrue(chest.isEmpty() && there.countItem(Items.IRON_INGOT) == 50, "the iron should be in the chest, has " + there.countItem(Items.IRON_INGOT));
        });
    }

    /** A train that rolls through keeps what it has, and so does one under a station with a leg missing. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void loadingStationWaitsForAStandingTrain(GameTestHelper h) {
        LoadingStationBlockEntity station = build(h);
        station.tank.setFluid(new FluidStack(ModFluids.DIESEL.source, 10_000));
        h.setBlock(AT.above().west(), Blocks.AIR);
        TankCart oil = cart(h, ModEntities.TANK_CART.get(), 4.5, 3);
        h.runAfterDelay(30, () -> {
            h.assertTrue(oil.tank.isEmpty(), "not while a leg is missing");
            h.setBlock(AT.above().west(), ModBlocks.STEEL_BEAM.get());
            oil.setPos(h.absoluteVec(new Vec3(1.5, 2.0625, 3.5)));
            oil.setDeltaMovement(0.3, 0, 0);
        });
        h.onEachTick(() -> {
            if (oil.getDeltaMovement().horizontalDistance() > 0.05) {
                h.assertTrue(oil.tank.isEmpty(), "not while it rolls");
            }
        });
        h.runAfterDelay(100, h::succeed);
    }
}
