package io.github.nishiki001.rttc.content.lift;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LiftTests {
    private static final String EMPTY = "empty";
    /** The top stop is 4, the lowest 1. */
    private static final BlockPos WINCH = new BlockPos(3, 6, 3);
    private static final int TOP = 4, BOTTOM = 1;

    private LiftTests() {}

    private static WinchBlockEntity winch(GameTestHelper h, boolean power) {
        h.setBlock(WINCH.atY(BOTTOM - 1), Blocks.STONE);
        h.setBlock(WINCH, ModBlocks.WINCH.get());
        if (power) {
            h.setBlock(WINCH.south(), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
            BlockPos boiler = WINCH.south(2);
            h.setBlock(boiler, ModBlocks.BOILER.get());
            var tag = h.getBlockEntity(boiler).saveWithoutMetadata(h.getLevel().registryAccess());
            tag.putInt("steam", 2000);
            h.getBlockEntity(boiler).loadWithComponents(tag, h.getLevel().registryAccess());
        }
        return h.getBlockEntity(WINCH);
    }

    private static LiftCage cage(GameTestHelper h) {
        List<LiftCage> cages = h.getEntities(ModEntities.LIFT_CAGE.get());
        h.assertTrue(cages.size() == 1, "there should be one cage, not " + cages.size());
        return cages.getFirst();
    }

    private static double height(GameTestHelper h, Entity entity) {
        return entity.getY() - h.absolutePos(BlockPos.ZERO).getY();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void carriesDownAndUp(GameTestHelper h) {
        winch(h, true);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h);
            h.assertTrue(height(h, cage) == TOP, "should hang at the top, is at " + height(h, cage));
            cage.board(pig);
            h.runAfterDelay(20, () -> {
                h.assertTrue(height(h, cage) == BOTTOM, "should stand on the ground, is at " + height(h, cage));
                h.assertTrue(pig.getVehicle() == cage && Math.abs(height(h, pig) - BOTTOM) < 0.2, "the pig should be in it");
                pig.stopRiding();
                h.runAfterDelay(65, () -> { // vanilla's wait before an animal gets into something again
                    cage.board(pig);
                    h.runAfterDelay(20, () -> {
                        h.assertTrue(height(h, cage) == TOP, "should be up again, is at " + height(h, cage));
                        h.succeed();
                    });
                });
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void comesToWhoWaits(GameTestHelper h) {
        WinchBlockEntity winch = winch(h, true);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h);
            player.setPos(h.absoluteVec(new BlockPos(6, BOTTOM, 3).getBottomCenter()));
            winch.fetch(List.of(player));
            h.assertTrue(winch.demand() == 0, "should not come to who is far away");
            player.setPos(h.absoluteVec(new BlockPos(4, BOTTOM, 3).getBottomCenter()));
            winch.fetch(List.of(player));
            h.assertTrue(winch.demand() == WinchBlockEntity.POWER, "should come, and need power for it");
            h.runAfterDelay(20, () -> {
                h.assertTrue(height(h, cage) == BOTTOM && winch.demand() == 0, "should be there and stand still");
                winch.fetch(List.of(player));
                h.assertTrue(winch.demand() == 0, "should stay");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void staysWithoutPower(GameTestHelper h) {
        winch(h, false);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h);
            cage.board(pig);
            h.runAfterDelay(20, () -> {
                h.assertTrue(height(h, cage) == TOP, "nothing should move it");
                h.succeed();
            });
        });
    }

    /** One winch has one cage, and a cage without a winch goes away. */
    @GameTest(template = EMPTY)
    public static void cageBelongsToItsWinch(GameTestHelper h) {
        winch(h, false);
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h), second = new LiftCage(h.getLevel(), h.absolutePos(WINCH));
            second.setPos(cage.position());
            h.getLevel().addFreshEntity(second);
            h.runAfterDelay(3, () -> {
                h.assertTrue(cage(h) == cage, "the second one should go");
                h.setBlock(WINCH, Blocks.AIR);
                h.runAfterDelay(3, () -> {
                    h.assertEntityNotPresent(ModEntities.LIFT_CAGE.get());
                    h.succeed();
                });
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void needsRoom(GameTestHelper h) {
        h.setBlock(WINCH.below(2), Blocks.STONE);
        WinchBlockEntity winch = winch(h, false);
        h.runAfterDelay(25, () -> {
            h.assertEntityNotPresent(ModEntities.LIFT_CAGE.get());
            h.assertTrue(winch.problem() != null, "should say why");
            h.setBlock(WINCH.below(2), Blocks.AIR);
            h.runAfterDelay(25, () -> {
                cage(h);
                h.assertTrue(winch.problem() == null, "should be fine now");
                h.succeed();
            });
        });
    }
}
