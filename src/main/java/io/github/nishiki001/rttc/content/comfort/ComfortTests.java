package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ComfortTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private ComfortTests() {}

    /** Higher each time but not without end, and sneaking stops it. */
    @GameTest(template = EMPTY)
    public static void trampolineThrowsPlayers(GameTestHelper h) {
        TrampolineBlock block = ModBlocks.TRAMPOLINE.get();
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        double last = 0.35;
        for (int i = 0; i < 10; i++) {
            player.setDeltaMovement(0.1, -last, 0);
            block.updateEntityAfterFallOn(h.getLevel(), player);
            double up = player.getDeltaMovement().y;
            h.assertTrue(up > last || up == TrampolineBlock.FASTEST, "should go higher than " + last + ", not " + up);
            last = up;
        }
        h.assertTrue(last == TrampolineBlock.FASTEST && player.getDeltaMovement().x == 0.1, "only so high, and on in the same direction");
        player.setDeltaMovement(0, -0.08, 0);
        block.updateEntityAfterFallOn(h.getLevel(), player);
        h.assertTrue(player.getDeltaMovement().y == 0, "one can stand on it");
        player.setShiftKeyDown(true);
        player.setDeltaMovement(0, -1, 0);
        block.updateEntityAfterFallOn(h.getLevel(), player);
        h.assertTrue(player.getDeltaMovement().y == 0, "sneaking stops");
        h.succeed();
    }

    /** They join, whatever their colour, and a pig from high up isn't hurt. */
    @GameTest(template = EMPTY)
    public static void trampolinesJoinAndCatch(GameTestHelper h) {
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                h.setBlock(x, 2, z, ModBlocks.TRAMPOLINE.get());
            }
        }
        h.assertBlockProperty(AT, PipeBlock.NORTH, true);
        h.assertBlockProperty(AT.west(), PipeBlock.WEST, false);
        h.setBlock(AT.east(), Blocks.AIR);
        h.assertBlockProperty(AT, PipeBlock.EAST, false);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, AT.above(3));
        pig.fallDistance = 20;
        h.succeedWhen(() -> {
            h.assertTrue(pig.getDeltaMovement().y > 0.2, "should bounce");
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "shouldn't be hurt");
        });
    }

    /** One for each, side by side without arms between, and nobody stays in the air when it is broken. */
    @GameTest(template = EMPTY)
    public static void sofaSeatsOneEach(GameTestHelper h) {
        BlockState sofa = ModBlocks.SOFA.get().defaultBlockState().setValue(SofaBlock.FACING, Direction.SOUTH);
        h.setBlock(AT, sofa);
        h.setBlock(AT.east(), sofa.setValue(DyedBlock.COLOUR, DyeColor.RED));
        h.assertBlockProperty(AT, SofaBlock.LEFT, false); // who looks south has the east on their left
        h.assertBlockProperty(AT, SofaBlock.RIGHT, true);
        ServerPlayer first = h.makeMockServerPlayerInLevel(), second = h.makeMockServerPlayerInLevel();
        BlockPos pos = h.absolutePos(AT);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (ServerPlayer player : new ServerPlayer[] {first, second}) {
            player.setPos(Vec3.atBottomCenterOf(pos.south()));
            h.getBlockState(AT).useWithoutItem(h.getLevel(), player, hit);
        }
        h.assertTrue(first.getVehicle() instanceof SofaSeat && !second.isPassenger(), "room for one");
        h.assertTrue(first.getYRot() == Direction.SOUTH.toYRot(), "looks away from the back");
        h.runAfterDelay(3, () -> {
            h.assertTrue(first.isPassenger() && first.getY() < pos.getY() + 0.1, "should sit low");
            h.setBlock(AT, Blocks.AIR);
        });
        h.runAfterDelay(8, () -> {
            boolean up = !first.isPassenger();
            for (ServerPlayer player : new ServerPlayer[] {first, second}) {
                h.getLevel().getServer().getPlayerList().remove(player);
            }
            h.assertTrue(up, "should get up");
            h.assertTrue(h.getLevel().getEntitiesOfClass(SofaSeat.class, h.getBounds()).isEmpty(), "no seat is left");
            h.succeed();
        });
    }
}
