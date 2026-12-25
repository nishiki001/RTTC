package io.github.nishiki001.rttc.content.solar;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class SolarTests {
    /** Too tall for a test's room, so it is above it. */
    private static final BlockPos AT = new BlockPos(3, 40, 2), MIDDLE = AT.south(SolarTowerBlock.TO_MIDDLE);

    /** Mirrors that see the sky and the tower shine at it. That makes steam, also after dark, until the heat is used up. */
    @GameTest(template = "empty", timeoutTicks = 1200, skyAccess = true, batch = "solar_tower")
    public static void mirrorsMakeSteam(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        long time = level.getDayTime();
        level.setDayTime(6000);
        ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(MIDDLE)), 1).forEach(c -> level.setChunkForced(c.x, c.z, true));
        ElectricTests.build(h, AT, ModBlocks.SOLAR_TOWER.get());
        SolarTowerBlockEntity tower = h.getBlockEntity(AT);
        List<BlockPos> good = List.of(MIDDLE.offset(6, 0, 0), MIDDLE.offset(6, 0, 1), MIDDLE.offset(-7, 0, 3)), bad = List.of(MIDDLE.offset(0, 0, 7), MIDDLE.offset(3, 0, 3), MIDDLE.offset(-7, 0, -6));
        h.setBlock(bad.get(0).above(2), Blocks.STONE); // no sky
        for (int y = 0; y < 14; y++) { // the third one is behind a wall
            for (int side = 0; side < 2; side++) {
                h.setBlock(bad.get(2).offset(1, y, side), Blocks.STONE);
                h.setBlock(bad.get(2).offset(side, y, 1), Blocks.STONE);
            }
        }
        Stream.concat(good.stream(), bad.stream()).forEach(pos -> h.setBlock(pos, ModBlocks.HELIOSTAT.get()));
        IFluidHandler in = tank(h, MIDDLE.south(SolarTowerBlock.TO_MIDDLE)), out = tank(h, MIDDLE.east(SolarTowerBlock.TO_MIDDLE));
        int[] heat = new int[1];
        h.startSequence().thenWaitUntil(() -> h.assertFalse(level.canSeeSky(h.absolutePos(bad.get(0))), "shade")).thenIdle(110).thenExecute(() -> {
            h.assertTrue(tower.mirrors() == good.size() && good.stream().allMatch(pos -> h.<HeliostatBlockEntity>getBlockEntity(pos).target() != null), "three should shine, not " + tower.mirrors());
            h.assertTrue(bad.stream().allMatch(pos -> h.<HeliostatBlockEntity>getBlockEntity(pos).target() == null), "one is in the shade, one too near and one behind a wall");
            h.assertTrue(tower.heat > 0 && out.getFluidInTank(0).isEmpty(), "warm, but without water");
            heat[0] = tower.heat;
        }).thenIdle(100).thenExecute(() -> {
            h.assertTrue(tower.heat - heat[0] == 5 * 3 * SolarTowerBlockEntity.EACH, "five seconds of three mirrors, not " + (tower.heat - heat[0]));
            level.setDayTime(18000);
            h.assertTrue(in.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "water goes in at the back");
            h.assertTrue(out.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "but not at the side");
        }).thenIdle(30).thenExecute(() -> {
            FluidStack steam = out.getFluidInTank(0);
            h.assertTrue(steam.is(ModFluids.STEAM) && steam.getAmount() >= heat[0] + 300 && tower.heat < 30, "all of its heat becomes steam at night, made " + steam.getAmount());
            h.assertTrue(tower.water.getFluidAmount() == 1000 - steam.getAmount() / 30, "out of water");
            heat[0] = steam.getAmount();
        }).thenIdle(30).thenExecute(() -> {
            h.assertTrue(out.getFluidInTank(0).getAmount() == heat[0], "and then it is over");
            h.setBlock(AT, Blocks.AIR);
            h.assertTrue(good.stream().allMatch(pos -> h.<HeliostatBlockEntity>getBlockEntity(pos).target() == null), "nothing to shine at any more");
            Stream.concat(good.stream(), bad.stream()).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.assertTrue(level.getData(ModAttachments.HELIOSTATS).isEmpty(), "none is left");
            BlockPos.betweenClosed(MIDDLE.offset(-8, 0, -7), MIDDLE.offset(8, 18, 8)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(MIDDLE)), 1).forEach(c -> level.setChunkForced(c.x, c.z, false));
            level.setDayTime(time);
        }).thenSucceed();
    }

    /** A full field runs one turbine day and night. */
    @GameTest(template = "empty")
    public static void fullFieldRunsATurbineAllDay(GameTestHelper h) {
        int turbine = SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20;
        h.assertTrue(SolarTowerBlockEntity.MOST_STEAM == 2 * turbine, "two turbines by day");
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.SOLAR_TOWER.get());
        SolarTowerBlockEntity tower = h.getBlockEntity(pos);
        h.assertTrue(tower.mostHeat() == turbine * 120, "two minutes for one without salt");
        IItemHandler items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pos), Direction.UP);
        h.assertTrue(items.insertItem(0, new ItemStack(Items.SUGAR), false).getCount() == 1 && items.insertItem(0, new ItemStack(ModItems.SALT.get(), 64), false).isEmpty(), "takes salt, not sugar");
        h.assertTrue(tower.mostHeat() == turbine * 600, "and ten with it, when the sun is away");
        h.succeed();
    }

    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }
}
