package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class HorseMillTests {
    private static final BlockPos AT = new BlockPos(4, 2, 4), SHAFT = AT.above();

    private HorseMillTests() {}

    /** On firm ground, with a shaft above it. */
    private static HorseMillBlockEntity build(GameTestHelper h) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                h.setBlock(x, 1, z, Blocks.STONE);
            }
        }
        h.setBlock(AT, ModBlocks.HORSE_MILL.get());
        h.setBlock(SHAFT, ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y));
        return h.getBlockEntity(AT);
    }

    private static Player player(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(AT.north(2))));
        return player;
    }

    private static <T extends Animal> T led(GameTestHelper h, Player player, EntityType<T> type) {
        T animal = h.spawn(type, AT.east(2));
        animal.setLeashedTo(player, true);
        return animal;
    }

    private static double away(GameTestHelper h, Animal animal) {
        return animal.position().distanceTo(Vec3.atBottomCenterOf(h.absolutePos(AT)));
    }

    /** A horse goes round and turns the shaft; something in its way stops it; sneaking gives the lead back. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void horseTurnsTheMill(GameTestHelper h) {
        HorseMillBlockEntity mill = build(h);
        Player player = player(h);
        Animal horse = led(h, player, EntityType.HORSE);
        BlockPos wall = AT.south(3);
        Vec3[] before = new Vec3[1];
        h.startSequence().thenIdle(2).thenExecute(() -> {
            h.assertTrue(mill.supply() == 0, "no animal yet");
            h.useBlock(AT, player);
            h.assertFalse(horse.isLeashed(), "should be tied to the mill");
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, true)).thenExecute(() -> {
            h.assertTrue(mill.supply() == HorseMillBlockEntity.STRONG, "a horse is strong");
            before[0] = horse.position();
        }).thenExecuteAfter(30, () -> {
            h.assertTrue(Math.abs(away(h, horse) - HorseMillBlockEntity.RADIUS) < 0.01, "should walk in a circle, is " + away(h, horse));
            h.assertTrue(horse.position().distanceTo(before[0]) > 2, "a quarter round in 30 ticks");
            h.setBlock(wall, Blocks.STONE);
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, false)).thenExecute(() -> {
            h.assertTrue(mill.supply() == 0 && mill.problem() != null, "a wall in the way");
            h.setBlock(wall, Blocks.AIR);
        }).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, true)).thenExecute(() -> {
            player.setShiftKeyDown(true);
            h.useBlock(AT, player);
            h.assertTrue(mill.supply() == 0, "let go");
            h.assertItemEntityPresent(Items.LEAD, AT, 2);
        }).thenSucceed();
    }

    /** A cow is half as strong. When somebody else takes it, or it dies, the lead comes back and the shaft stops. A chicken is too small. */
    @GameTest(template = "empty", timeoutTicks = 4000)
    public static void millGivesTheLeadBack(GameTestHelper h) {
        HorseMillBlockEntity mill = build(h);
        Player player = player(h);
        Animal chicken = led(h, player, EntityType.CHICKEN);
        Animal[] cow = new Animal[1];
        h.startSequence().thenExecuteAfter(2, () -> {
            h.useBlock(AT, player);
            h.assertTrue(chicken.isLeashed() && mill.supply() == 0, "a chicken is too small");
            chicken.discard();
            cow[0] = led(h, player, EntityType.COW);
        }).thenExecuteAfter(2, () -> h.useBlock(AT, player)).thenWaitUntil(() -> h.assertBlockProperty(SHAFT, KineticPart.TURNING, true)).thenExecute(() -> {
            h.assertTrue(mill.supply() == HorseMillBlockEntity.WEAK, "a cow is weaker");
            cow[0].setLeashedTo(player, true);
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(mill.supply() == 0 && cow[0].isLeashed(), "taken away");
            h.assertItemEntityCountIs(Items.LEAD, AT, 3, 1);
            h.useBlock(AT, player);
            h.assertTrue(mill.supply() == HorseMillBlockEntity.WEAK, "back again");
            cow[0].discard();
        }).thenWaitUntil(() -> {
            h.assertTrue(mill.supply() == 0, "it hasn't noticed that nobody is there");
            h.assertItemEntityCountIs(Items.LEAD, AT, 3, 2);
        }).thenSucceed();
    }

    /** Broken with an animal at it: the lead comes out, and the animal is free. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void brokenMillFreesTheAnimal(GameTestHelper h) {
        build(h);
        Player player = player(h);
        Animal horse = led(h, player, EntityType.HORSE);
        h.startSequence().thenExecuteAfter(2, () -> h.useBlock(AT, player)).thenExecuteAfter(5, () -> h.destroyBlock(AT)).thenExecuteAfter(2, () -> {
            h.assertItemEntityPresent(Items.LEAD, AT, 3);
            h.assertTrue(horse.isAlive() && !horse.isLeashed() && !horse.isNoAi(), "should be free");
        }).thenSucceed();
    }
}
