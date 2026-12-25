package io.github.nishiki001.rttc.content.voidwheel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class VoidWheelTests {
    /** Between the first island of the End and the outer ones. */
    private static final BlockPos VOID = new BlockPos(400, 100, 408);

    private VoidWheelTests() {}

    /** The bearing faces east, where a shaft leads to a millstone. */
    private static VoidWheelBlockEntity build(ServerLevel level, BlockPos at) {
        VoidWheelBlock.PATTERN.forEach(at, Direction.EAST, (pos, part) -> level.setBlockAndUpdate(pos, (part.block() == null ? Blocks.AIR : part.block().get()).defaultBlockState()));
        level.setBlockAndUpdate(at, ModBlocks.VOID_WHEEL.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(at.east(), ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        level.setBlockAndUpdate(at.east(2), ModBlocks.MILLSTONE.get().defaultBlockState());
        VoidWheelBlockEntity wheel = (VoidWheelBlockEntity) level.getBlockEntity(at);
        wheel.lookAtShape(level);
        wheel.lookAround(level);
        return wheel;
    }

    private static void remove(ServerLevel level, BlockPos at) {
        BlockPos.betweenClosed(at.offset(-4, -5, -5), at.offset(2, 5, 5)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS));
    }

    private static Stream<ChunkPos> chunks() {
        return ChunkPos.rangeClosed(new ChunkPos(VOID), 1);
    }

    /** Stones turn it, one after the other, as many as the millstone's work is worth. Without any it stands, and a block far below stops it. */
    @GameTest(template = "empty", batch = "void_wheel", timeoutTicks = 60000)
    public static void stonesFallIntoTheVoid(GameTestHelper h) {
        ServerLevel end = h.getLevel().getServer().getLevel(Level.END);
        chunks().forEach(c -> end.setChunkForced(c.x, c.z, true));
        VoidWheelBlockEntity[] wheel = {null};
        IItemHandler[] hatch = {null};
        long[] begun = {0};
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks().allMatch(c -> end.isPositionEntityTicking(c.getMiddleBlockPosition(100))), "loads"))
                .thenExecute(() -> {
                    wheel[0] = build(end, VOID);
                    h.assertTrue(wheel[0].isWhole() && wheel[0].supply() == 0, "whole, but nothing hangs on it");
                    hatch[0] = end.getCapability(Capabilities.ItemHandler.BLOCK, VOID.west().above(), Direction.UP);
                    h.assertTrue(ItemHandlerHelper.insertItem(hatch[0], new ItemStack(Items.DIRT), false).getCount() == 1, "dirt is no stone");
                    h.assertTrue(ItemHandlerHelper.insertItem(hatch[0], new ItemStack(Items.END_STONE, 3), false).isEmpty(), "takes stones");
                    h.assertTrue(hatch[0].extractItem(0, 1, true).isEmpty(), "gives none back");
                })
                .thenWaitUntil(() -> h.assertTrue(wheel[0].supply() == VoidWheelBlockEntity.POWER && end.getBlockState(VOID.east()).getValue(KineticPart.TURNING), "turns"))
                .thenExecute(() -> {
                    h.assertTrue(wheel[0].stones.getStackInSlot(0).getCount() == 2, "one hangs on the chain");
                    begun[0] = end.getGameTime();
                })
                .thenWaitUntil(() -> h.assertTrue(wheel[0].supply() == 0, "until all are gone"))
                .thenExecute(() -> {
                    long ticks = end.getGameTime() - begun[0], expected = 3 * VoidWheelBlockEntity.JOULES * 20 / (400 * 2);
                    h.assertTrue(ticks > expected * 0.9 && ticks < expected * 1.1, "took " + ticks + " ticks and not " + expected);
                    ItemHandlerHelper.insertItem(hatch[0], new ItemStack(Items.IRON_BLOCK), false);
                    end.setBlockAndUpdate(new BlockPos(wheel[0].hub().getX(), 3, VOID.getZ() + VoidWheelBlock.RADIUS), Blocks.STONE.defaultBlockState());
                    wheel[0].lookAround(end);
                    h.assertTrue(wheel[0].supply() == 0 && wheel[0].problem() != null, "something catches the stones");
                    end.removeBlock(new BlockPos(wheel[0].hub().getX(), 3, VOID.getZ() + VoidWheelBlock.RADIUS), false);
                    remove(end, VOID);
                    chunks().forEach(c -> end.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }

    /** At home, everything lands somewhere. */
    @GameTest(template = "empty", batch = "void_wheel_home")
    public static void groundCatchesTheStones(GameTestHelper h) {
        BlockPos at = h.absolutePos(new BlockPos(3, 30, 3));
        VoidWheelBlockEntity wheel = build(h.getLevel(), at);
        wheel.stones.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 3));
        h.runAfterDelay(30, () -> {
            boolean stands = wheel.isWhole() && wheel.supply() == 0 && wheel.problem() != null;
            wheel.stones.setStackInSlot(0, ItemStack.EMPTY);
            remove(h.getLevel(), at);
            h.assertTrue(stands, "whole, and stands still");
            h.succeed();
        });
    }
}
