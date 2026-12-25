package io.github.nishiki001.rttc.content.salt;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class EvaporatorTests {
    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    /** Under a roof only the fire below works, in the open the sun, too, and at night without a fire nothing. */
    @GameTest(template = "empty", timeoutTicks = 200, skyAccess = true, batch = "evaporator")
    public static void evaporatorNeedsSunOrFire(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1), middle = at.south(EvaporatorBlock.RADIUS), roof = middle.above(3), fire = middle.below(), outside = middle.east(EvaporatorBlock.RADIUS + 1);
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(6000);
        ElectricTests.build(h, at, ModBlocks.EVAPORATOR.get());
        h.setBlock(outside, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        h.setBlock(roof, Blocks.STONE);
        IFluidHandler in = tank(h, middle.south(EvaporatorBlock.RADIUS)), side = tank(h, middle.east(EvaporatorBlock.RADIUS)), out = tank(h, outside);
        h.assertTrue(side.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 0, "no water into the side");
        int[] before = new int[1];
        // light is worked out on a thread of its own, and tests run faster than that
        h.startSequence().thenWaitUntil(() -> h.assertTrue(!h.getLevel().canSeeSky(h.absolutePos(middle.above())), "shade")).thenExecute(() -> h.assertTrue(
                in.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "water goes in at the back")).thenIdle(25).thenExecute(() -> {
            h.assertTrue(h.getBlockState(at).getValue(EvaporatorBlock.FILLED) && !h.getBlockState(at).getValue(EvaporatorBlock.LIT) && out.getFluidInTank(0).isEmpty(), "nothing warms it");
            h.setBlock(fire, Blocks.MAGMA_BLOCK);
        }).thenWaitUntil(() -> h.assertTrue(h.getBlockState(at).getValue(EvaporatorBlock.LIT), "should run")).thenExecute(() -> {
            FluidStack made = out.getFluidInTank(0);
            h.assertTrue(made.is(ModFluids.BRINE.source) && made.getAmount() == EvaporatorBlockEntity.FIRE, "a fire makes " + made.getAmount());
            before[0] = made.getAmount();
            h.setBlock(roof, Blocks.AIR);
        }).thenWaitUntil(() -> h.assertTrue(h.getLevel().canSeeSky(h.absolutePos(middle.above())), "sun")).thenExecute(() -> before[0] = out.getFluidInTank(0).getAmount()).thenExecuteAfter(20, () -> {
            int made = out.getFluidInTank(0).getAmount() - before[0];
            h.assertTrue(made == EvaporatorBlockEntity.FIRE + EvaporatorBlockEntity.SUN, "sun and fire make " + made);
            h.setBlock(fire, Blocks.AIR);
            h.getLevel().setDayTime(18000);
            before[0] = out.getFluidInTank(0).getAmount();
        }).thenIdle(25).thenExecute(() -> {
            boolean lit = h.getBlockState(at).getValue(EvaporatorBlock.LIT);
            h.getLevel().setDayTime(time);
            h.assertTrue(!lit && out.getFluidInTank(0).getAmount() == before[0], "nothing at night");
        }).thenSucceed();
    }

    /** From water to sodium: the brine goes through a pipe into an electrolyzer by itself. Two buckets of water make one of brine and that two of sodium. */
    @GameTest(template = "empty", timeoutTicks = 1200, skyAccess = true, batch = "evaporator_line")
    public static void waterBecomesSodium(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1), middle = at.south(EvaporatorBlock.RADIUS), pipe = middle.east(EvaporatorBlock.RADIUS + 1);
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(3000);
        ElectricTests.build(h, at, ModBlocks.EVAPORATOR.get());
        h.setBlock(middle.below(), Blocks.MAGMA_BLOCK);
        h.setBlock(pipe.east(), ModBlocks.ELECTROLYZER.get());
        BlockPos there = h.absolutePos(pipe);
        h.getLevel().setBlockAndUpdate(there, Block.updateFromNeighbourShapes(ModBlocks.FLUID_PIPE.get().defaultBlockState(), h.getLevel(), there));
        ElectrolyzerBlockEntity electrolyzer = h.getBlockEntity(pipe.east());
        h.onEachTick(() -> electrolyzer.port.give(ElectrolyzerBlockEntity.WATTS / 20.0, 0));
        h.assertTrue(tank(h, middle.south(EvaporatorBlock.RADIUS)).fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE) == 4000, "room for the water");
        IItemHandler out = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pipe.east()), Direction.DOWN);
        h.succeedWhen(() -> {
            int sodium = 0;
            for (int slot = 0; slot < out.getSlots(); slot++) {
                sodium += out.getStackInSlot(slot).is(ModItems.SODIUM) ? out.getStackInSlot(slot).getCount() : 0;
            }
            h.assertTrue(sodium == 4, "should make 4 sodium out of 4 buckets of water, has " + sodium);
            h.getLevel().setDayTime(time);
        });
    }

    /** Salt where the noise says so, with pools that can't run out, and none on a slope. */
    @GameTest(template = "empty", batch = "salt_flat")
    public static void saltFlatHasPools(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        SimplexNoise noise = SaltFlatFeature.noise(1);
        ChunkPos chunk = ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(new BlockPos(0, 0, 15_000))), 24)
                .max(Comparator.comparingDouble(c -> SaltFlatFeature.inside(noise, c.getMiddleBlockX(), c.getMiddleBlockZ()))).orElseThrow();
        ChunkPos.rangeClosed(chunk, 1).forEach(c -> level.setChunkForced(c.x, c.z, true));
        BlockPos corner = chunk.getWorldPosition(), top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, corner).below();
        BlockPos hill = top.offset(8, 1, 8);
        level.setBlockAndUpdate(hill, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(hill.above(), Blocks.STONE.defaultBlockState());
        h.assertTrue(!SaltFlatFeature.place(level, corner, noise, true), "it isn't dry here");
        h.assertTrue(SaltFlatFeature.place(level, corner, noise, false), "a flat");
        int salt = 0, pools = 0;
        for (BlockPos pos : BlockPos.betweenClosed(top, top.offset(15, 0, 15))) {
            salt += level.getBlockState(pos).is(ModBlocks.SALT_CRUST) ? 1 : 0;
            if (level.getBlockState(pos).is(ModFluids.BRINE.block)) {
                pools++;
                h.assertTrue(level.getBlockState(pos.below()).is(ModBlocks.SALT_CRUST) && Direction.Plane.HORIZONTAL.stream().noneMatch(side -> level.getBlockState(pos.relative(side)).isAir()), "a tight pool");
            }
        }
        h.assertTrue(salt > 60 && salt + pools > 150 && salt + pools <= 256 - 9, "mostly salt, but not around the hill: " + salt + " and " + pools);
        BlockPos.betweenClosed(top.offset(0, 1, 0), top.offset(15, 2, 15)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        BlockPos.betweenClosed(top.offset(0, -1, 0), top.offset(15, 0, 15)).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState()));
        ChunkPos.rangeClosed(chunk, 1).forEach(c -> level.setChunkForced(c.x, c.z, false));
        h.succeed();
    }

    /** It is worth building one out there. */
    @GameTest(template = "empty", timeoutTicks = 200, skyAccess = true, batch = "evaporator_salt")
    public static void saltHelpsTheSun(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 1), middle = at.south(EvaporatorBlock.RADIUS);
        long time = h.getLevel().getDayTime();
        h.getLevel().setDayTime(6000);
        ElectricTests.build(h, at, ModBlocks.EVAPORATOR.get());
        BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, -1, 1)).forEach(pos -> h.setBlock(pos, ModBlocks.SALT_CRUST.get()));
        tank(h, middle.south(EvaporatorBlock.RADIUS)).fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        IFluidHandler out = tank(h, middle.east(EvaporatorBlock.RADIUS));
        h.startSequence().thenWaitUntil(() -> h.assertTrue(h.getLevel().canSeeSky(h.absolutePos(middle.above())), "sun")).thenIdle(45).thenExecute(() -> {
            int made = out.getFluidInTank(0).getAmount();
            h.getLevel().setDayTime(time);
            h.assertTrue(made >= 2 * 2 * EvaporatorBlockEntity.SUN && made % (2 * EvaporatorBlockEntity.SUN) == 0, "twice as much, made " + made);
        }).thenSucceed();
    }
}
