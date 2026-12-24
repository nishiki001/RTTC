package io.github.nishiki001.rttc.content.snow;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class SnowTests {
    /** Four steps down along z, then level. */
    private static void hill(GameTestHelper h, Block block) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, block));
        for (int step = 0; step < 3; step++) {
            BlockPos.betweenClosed(0, 2, 0, 7, 4 - step, 1 + step).forEach(pos -> h.setBlock(pos, block));
        }
    }

    private static float yaw(GameTestHelper h, double z) {
        Vec3 ahead = h.absoluteVec(new Vec3(4, 2, z)).subtract(h.absoluteVec(new Vec3(4, 2, 4)));
        return (float) Math.toDegrees(Math.atan2(-ahead.x, ahead.z));
    }

    /** The highest speed on the way down after a push. */
    private static double ride(GameTestHelper h, Block block) {
        hill(h, block);
        Sledge sledge = VehicleItem.at(ModEntities.SLEDGE.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 5, 0.8)), yaw(h, 7));
        double most = 0;
        for (int i = 0; i < 60; i++) {
            sledge.drive(i < 12 ? 1 : 0, 0);
            most = Math.max(most, sledge.getDeltaMovement().horizontalDistance());
        }
        return most;
    }

    @GameTest(template = "empty")
    public static void sledgeGoesDownhill(GameTestHelper h) {
        double grass = ride(h, Blocks.GRASS_BLOCK), snow = ride(h, Blocks.SNOW_BLOCK);
        h.assertTrue(grass <= Sledge.PUSH + 1e-6 && snow > 0.3 && snow < 0.45, "grass " + grass + ", snow " + snow);
        h.succeed();
    }

    /** Pushed up the same hill it gets there, but never fast; and on a flat it comes to rest. */
    @GameTest(template = "empty")
    public static void sledgeGoesUphillSlowly(GameTestHelper h) {
        hill(h, Blocks.SNOW_BLOCK);
        Sledge sledge = VehicleItem.at(ModEntities.SLEDGE.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 2, 6)), yaw(h, 0));
        for (int i = 0; i < 80; i++) {
            sledge.drive(1, 0);
            h.assertTrue(sledge.getDeltaMovement().horizontalDistance() <= Sledge.PUSH + 1e-6, "not faster than walking");
        }
        double up = sledge.getY() - h.absolutePos(BlockPos.ZERO).getY();
        h.assertTrue(up > 4.9, "should be at the top, is at " + up);
        for (int i = 0; i < 900; i++) {
            sledge.setPos(h.absoluteVec(new Vec3(4, 5, 1)));
            sledge.drive(0, 0);
        }
        h.assertTrue(sledge.getDeltaMovement().horizontalDistance() == 0, "should rest");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void sledgeSeatsTwo(GameTestHelper h) {
        h.setBlock(4, 1, 4, Blocks.SNOW_BLOCK);
        Sledge sledge = VehicleItem.at(ModEntities.SLEDGE.get(), h.getLevel(), h.absoluteVec(new Vec3(4.5, 2, 4.5)), 0);
        h.getLevel().addFreshEntity(sledge);
        Player[] players = {h.makeMockPlayer(GameType.SURVIVAL), h.makeMockPlayer(GameType.SURVIVAL), h.makeMockPlayer(GameType.SURVIVAL)};
        for (Player player : players) {
            player.setPos(sledge.position());
            sledge.interact(player, InteractionHand.MAIN_HAND);
        }
        h.assertTrue(sledge.getControllingPassenger() == players[0] && players[1].getVehicle() == sledge && players[2].getVehicle() == null, "two seats");
        h.succeed();
    }

    /** Fast on ice, slow on stone, and as ever without them. */
    @GameTest(template = "empty")
    public static void skatesLikeIce(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 3).forEach(pos -> h.setBlock(pos, Blocks.PACKED_ICE));
        BlockPos.betweenClosed(0, 1, 4, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        var walker = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 1));
        double before = walker.getAttributeValue(Attributes.MOVEMENT_SPEED);
        ItemStack skates = ModItems.SKATES.toStack();
        walker.setItemSlot(EquipmentSlot.FEET, skates);
        h.runAfterDelay(10, () -> {
            tickSkates(h, walker, skates);
            h.assertTrue(Math.abs(walker.getAttributeValue(Attributes.MOVEMENT_SPEED) / before - 1 - SkatesItem.ON_ICE) < 0.01, "fast on ice");
            walker.setPos(h.absoluteVec(new Vec3(3.5, 2, 6)));
        });
        h.runAfterDelay(16, () -> {
            tickSkates(h, walker, skates);
            h.assertTrue(Math.abs(walker.getAttributeValue(Attributes.MOVEMENT_SPEED) / before - 1 - SkatesItem.ELSEWHERE) < 0.01, "slow on stone");
            walker.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        });
        h.runAfterDelay(20, () -> {
            h.assertTrue(walker.getAttributeValue(Attributes.MOVEMENT_SPEED) == before, "as ever");
            h.succeed();
        });
    }

    /** Players' armour gets this from their inventory; a zombie has none. */
    private static void tickSkates(GameTestHelper h, LivingEntity walker, ItemStack skates) {
        skates.getItem().inventoryTick(skates, h.getLevel(), walker, 0, false);
    }

    /** Snowballs first, then a block of snow, then nothing. */
    @GameTest(template = "empty")
    public static void gunUsesSnow(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(4, 3, 4)));
        ItemStack gun = ModItems.SNOWBALL_GUN.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, gun);
        h.assertTrue(!gun.use(h.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "no snow");
        player.getInventory().setItem(5, new ItemStack(Items.SNOWBALL, 2));
        player.getInventory().setItem(6, new ItemStack(Items.SNOW_BLOCK));
        h.assertTrue(gun.use(h.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "snow");
        int full = gun.getUseDuration(player);
        for (int i = 0; i < 10 * SnowballGunItem.INTERVAL; i++) {
            gun.getItem().onUseTick(h.getLevel(), player, gun, full - i);
        }
        int balls = h.getLevel().getEntitiesOfClass(Snowball.class, player.getBoundingBox().inflate(4)).size();
        h.assertTrue(balls == 6 && player.getInventory().countItem(Items.SNOWBALL) == 0 && player.getInventory().countItem(Items.SNOW_BLOCK) == 0, "should throw 6, threw " + balls);
        h.succeed();
    }
}
