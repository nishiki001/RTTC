package io.github.nishiki001.rttc.content.satellite;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.weather.SkyRocket;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SatelliteTests {
    private SatelliteTests() {}

    @GameTest(template = "empty")
    public static void satellitesCharge(GameTestHelper h) {
        Satellites satellites = new Satellites();
        UUID owner = UUID.randomUUID();
        h.assertTrue(!satellites.fire(owner, 0) && satellites.count(owner) == 0, "none yet");
        satellites.add(owner, 100);
        satellites.add(owner, 100);
        h.assertTrue(satellites.fire(owner, 100) && satellites.charged(owner, 100) == 1 && satellites.fire(owner, 110) && !satellites.fire(owner, 120), "one shot each");
        h.assertTrue(!satellites.fire(UUID.randomUUID(), 1_000_000), "they are somebody else's");
        Satellites loaded = Satellites.load(satellites.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.count(owner) == 2 && loaded.wait(owner, 120) == Satellites.CHARGING - 20, "saved");
        h.assertTrue(loaded.fire(owner, 100 + Satellites.CHARGING), "charged again");
        h.assertFalse(Satellites.canFlyAbove(h.getLevel().getServer().getLevel(Level.NETHER)), "not in the Nether");
        h.succeed();
    }

    /** Up from the hand of a player, and then down again as a beam: through stone, but neither through obsidian nor through a chest. Above the lid of the arena, which would stop it. */
    @GameTest(template = "empty", batch = "satellite", timeoutTicks = 400)
    public static void satelliteBurnsWhatItIsPointedAt(GameTestHelper h) {
        BlockPos.betweenClosed(0, 11, 0, 7, 11, 7).forEach(pos -> h.setBlock(pos, Blocks.OBSIDIAN));
        BlockPos.betweenClosed(1, 12, 1, 5, 13, 5).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos chest = new BlockPos(3, 13, 4), target = new BlockPos(3, 13, 3), pad = new BlockPos(3, 18, 3);
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(pad, Blocks.STONE);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.LASER_SATELLITE.get()));
        BlockPos at = h.absolutePos(pad);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
        LivingEntity cow = h.spawnWithNoFreeWill(EntityType.COW, target.above());
        h.startSequence().thenExecuteAfter(SkyRocket.FLIGHT + 5, () -> {
            h.assertTrue(Satellites.of(h.getLevel()).count(player.getUUID()) == 1, "should be up there");
            h.setBlock(pad, Blocks.AIR);
            Vec3 from = h.absoluteVec(new Vec3(3.5, 12, 7.5));
            player.moveTo(from.x, from.y, from.z);
            player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(h.absolutePos(new BlockPos(3, 13, 5))));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TARGET_MARKER.get()));
            player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(Satellites.of(h.getLevel()).charged(player.getUUID(), h.getLevel().getGameTime()) == 0, "it has fired");
        }).thenIdle(SatelliteBeam.WARNING - 10).thenExecute(() -> h.assertBlockPresent(Blocks.STONE, 3, 13, 5)).thenIdle(30).thenExecute(() -> {
            h.assertBlockPresent(Blocks.AIR, 3, 12, 5);
            h.assertBlockPresent(Blocks.AIR, 3, 13, 5);
            h.assertBlockPresent(Blocks.CHEST, chest);
            h.assertBlockPresent(Blocks.STONE, chest.below());
            h.assertBlockPresent(Blocks.OBSIDIAN, 3, 11, 5);
            h.assertBlockPresent(Blocks.STONE, 3, 13, 1);
            h.assertFalse(cow.isAlive(), "the cow stood in it");
        }).thenWaitUntil(() -> h.assertEntityNotPresent(ModEntities.SATELLITE_BEAM.get())).thenExecute(() -> {
            h.getLevel().getServer().getPlayerList().remove(player);
            BlockPos.betweenClosed(0, 11, 0, 7, 13, 7).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        }).thenSucceed();
    }
}
