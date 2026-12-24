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
import net.minecraft.server.level.ServerPlayer;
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

    /** The cage has no floor of its own and the shaft goes on below it. */
    @GameTest(template = EMPTY)
    public static void nobodyFallsDownTheShaft(GameTestHelper h) {
        winch(h, false);
        BlockPos ledge = new BlockPos(3, TOP - 1, 2);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h);
            player.setPos(h.absoluteVec(new BlockPos(3, TOP, 3).getBottomCenter().add(0, 0, -0.4)));
            cage.catchPlayers(List.of(player));
            h.assertTrue(player.getVehicle() == cage, "who steps in should ride");
            player.setShiftKeyDown(true);
            player.stopRiding();
            h.assertTrue(player.getVehicle() == cage, "should not get out without a floor");
            h.setBlock(ledge, Blocks.STONE);
            player.stopRiding();
            h.assertTrue(player.getVehicle() == null && player.blockPosition().equals(h.absolutePos(ledge.above())), "should get out onto the ledge");
            h.getLevel().getServer().getPlayerList().remove(player);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void loggingOutPutsYouAtAStop(GameTestHelper h) {
        winch(h, false);
        BlockPos ledge = new BlockPos(3, TOP - 1, 2);
        h.setBlock(ledge, Blocks.STONE);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        h.runAfterDelay(25, () -> {
            LiftCage cage = cage(h);
            cage.setPos(cage.position().add(0, -1, 0)); // between the stops
            player.setPos(cage.position());
            player.startRiding(cage, true);
            h.getLevel().getServer().getPlayerList().remove(player);
            h.assertTrue(player.blockPosition().equals(h.absolutePos(ledge.above())), "should stand at the top");
            h.assertTrue(!cage.isRemoved() && cage(h) == cage, "the cage should stay");
            h.succeed();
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
