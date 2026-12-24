package io.github.nishiki001.rttc.content.raid;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RaidTests {
    private static final String EMPTY = "empty";
    private static final BlockPos SIREN = new BlockPos(4, 2, 4);
    private static final int FIRST = RaidSirenBlockEntity.BREAK + 5;

    private RaidTests() {}

    /** With raiders that come from close by, so that they don't walk through other tests. */
    private static RaidSirenBlockEntity siren(GameTestHelper h) {
        h.setBlock(SIREN, ModBlocks.RAID_SIREN.get());
        RaidSirenBlockEntity siren = h.getBlockEntity(SIREN);
        siren.near = 2;
        siren.far = 3;
        return siren;
    }

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel(); // creative, so that nobody goes for it
        player.setPos(h.absoluteVec(SIREN.above(3).getCenter()));
        return player;
    }

    private static List<Mob> raiders(GameTestHelper h) {
        return h.getLevel().getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(SIREN)).inflate(12), mob -> mob.isAlive() && mob.hasData(ModAttachments.RAIDER));
    }

    /** One that has walked into a chunk where nothing moves stands there until somebody comes near. */
    private static boolean allGone(GameTestHelper h) {
        return raiders(h).stream().noneMatch(mob -> h.getLevel().isPositionEntityTicking(mob.blockPosition()));
    }

    private static void close(GameTestHelper h, ServerPlayer player) {
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_won", timeoutTicks = 1200)
    public static void raidIsHeldOff(GameTestHelper h) {
        ServerPlayer player = player(h);
        RaidSirenBlockEntity siren = siren(h);
        h.runAfterDelay(2, () -> {
            h.assertTrue(siren.sound() && siren.isActive() && !siren.sound(), "should begin, and only once");
            h.assertTrue(h.getLevel().hasNeighborSignal(h.absolutePos(SIREN.east())), "should give a signal");
            fight(h, player, siren, 1);
        });
    }

    private static void fight(GameTestHelper h, ServerPlayer player, RaidSirenBlockEntity siren, int wave) {
        h.runAfterDelay(FIRST, () -> {
            List<Mob> raiders = raiders(h);
            h.assertTrue(raiders.size() == Wave.size(1, 1) && siren.left() == raiders.size(), "wave " + wave + " should have come, but there are " + raiders.size() + " of " + siren.left());
            h.assertTrue(raiders.stream().noneMatch(mob -> mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()), "the sun would burn them");
            raiders.forEach(Mob::kill);
            h.runAfterDelay(30, () -> {
                h.assertTrue(siren.left() == 0, "nobody should be left");
                if (wave < Wave.waves(1)) {
                    h.assertTrue(siren.isActive(), "there is another wave");
                    fight(h, player, siren, wave + 1);
                    return;
                }
                h.assertTrue(!siren.isActive() && siren.stage() == 2 && !siren.spoils.getStackInSlot(0).isEmpty(), "should be won, with spoils");
                h.assertFalse(siren.sound(), "should rest first");
                close(h, player);
            });
        });
    }

    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_lost", timeoutTicks = 2000)
    public static void raidersSilenceTheSiren(GameTestHelper h) {
        ServerPlayer player = player(h);
        RaidSirenBlockEntity siren = siren(h);
        siren.setStage(3);
        h.runAfterDelay(2, () -> h.assertTrue(siren.sound(), "should begin"));
        h.runAfterDelay(FIRST + 60, () -> h.assertTrue(siren.strength() < RaidSirenBlockEntity.STRENGTH, "they should hit the siren"));
        h.startSequence()
                .thenIdle(FIRST + 60)
                .thenWaitUntil(() -> h.assertTrue(!siren.isActive(), "should be over, " + siren.strength() + " blows left"))
                .thenExecute(() -> h.assertTrue(siren.stage() == 3 && siren.spoils.getStackInSlot(0).isEmpty(), "should be lost"))
                .thenWaitUntil(() -> h.assertTrue(allGone(h), "they should go when it is over"))
                .thenExecute(() -> h.getLevel().getServer().getPlayerList().remove(player))
                .thenSucceed();
    }

    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_stuck", timeoutTicks = 1000)
    public static void raiderOnARoofFindsAnotherWay(GameTestHelper h) {
        ServerPlayer player = player(h);
        RaidSirenBlockEntity siren = siren(h);
        BlockPos roof = new BlockPos(1, 7, 1);
        h.runAfterDelay(2, () -> h.assertTrue(siren.sound(), "should begin"));
        h.runAfterDelay(FIRST, () -> {
            h.setBlock(roof, Blocks.STONE);
            raiders(h).stream().skip(1).forEach(Mob::kill);
            raiders(h).getFirst().teleportTo(h.absoluteVec(roof.above().getBottomCenter()).x, h.absolutePos(roof.above()).getY(), h.absoluteVec(roof.above().getBottomCenter()).z);
        });
        h.runAfterDelay(FIRST + 60, () -> h.assertTrue(raiders(h).getFirst().getY() > h.absolutePos(roof).getY(), "should be stuck up there"));
        h.runAfterDelay(FIRST + 500, () -> {
            h.assertTrue(siren.strength() < RaidSirenBlockEntity.STRENGTH, "should have come down and to the siren");
            h.setBlock(SIREN, Blocks.AIR);
            h.runAfterDelay(20, () -> close(h, player));
        });
    }

    /** The raiders vanish with it, and a loaded one still knows its raid. */
    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_broken", timeoutTicks = 400)
    public static void raidEndsWithItsSiren(GameTestHelper h) {
        ServerPlayer player = player(h);
        RaidSirenBlockEntity siren = siren(h);
        h.runAfterDelay(2, () -> h.assertTrue(siren.sound(), "should begin"));
        h.runAfterDelay(FIRST, () -> {
            var registries = h.getLevel().registryAccess();
            RaidSirenBlockEntity copy = new RaidSirenBlockEntity(siren.getBlockPos(), siren.getBlockState());
            copy.loadWithComponents(siren.saveWithoutMetadata(registries), registries);
            h.assertTrue(copy.left() == siren.left() && copy.strength() > 0 && copy.isRaid(raiders(h).getFirst().getData(ModAttachments.RAIDER).raid()), "should be saved");
            h.setBlock(SIREN, Blocks.AIR);
        });
        h.runAfterDelay(FIRST + 20, () -> {
            h.assertTrue(allGone(h), "should have gone");
            close(h, player);
        });
    }

    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_alone", timeoutTicks = 6000)
    public static void raidNeedsSkyAndPlayers(GameTestHelper h) {
        RaidSirenBlockEntity siren = siren(h);
        BlockPos above = h.absolutePos(SIREN.above());
        h.setBlock(SIREN.above(2), Blocks.STONE);
        h.startSequence()
                .thenWaitUntil(() -> h.assertFalse(h.getLevel().canSeeSky(above), "its shadow takes a while"))
                .thenExecute(() -> h.assertFalse(siren.sound(), "not under a roof"))
                .thenExecute(() -> h.setBlock(SIREN.above(2), Blocks.AIR))
                .thenWaitUntil(() -> h.assertTrue(h.getLevel().canSeeSky(above), "so does the light"))
                .thenExecute(() -> h.assertTrue(siren.sound(), "should begin"))
                .thenExecuteAfter(40, () -> h.assertFalse(siren.isActive(), "nobody is there"))
                .thenSucceed();
    }

    /** One spider in a hundred would. Enough of them come here to notice that most of the time. */
    @GameTest(template = EMPTY, skyAccess = true, batch = "raid_riders")
    public static void nobodyRidesInARaid(GameTestHelper h) {
        siren(h);
        h.runAfterDelay(2, () -> {
            for (int i = 0; i < 20; i++) {
                Wave.spawn(h.getLevel(), new Raider(h.absolutePos(SIREN), -1), 2, 24, false, Direction.NORTH, 1, 3);
                List<Mob> raiders = raiders(h);
                h.assertTrue(!raiders.isEmpty(), "somebody should come");
                boolean ridden = raiders.stream().anyMatch(Mob::isVehicle);
                raiders.forEach(Mob::discard);
                h.assertTrue(!ridden, "a raider with a rider");
            }
            h.succeed();
        });
    }
}
