package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BalloonTests {
    private static final String EMPTY = "empty";

    private BalloonTests() {}

    private static HotAirBalloon balloon(GameTestHelper h, double y) {
        HotAirBalloon balloon = HotAirBalloon.place(h.getLevel(), h.absoluteVec(new Vec3(4, y, 4)), ItemStack.EMPTY);
        h.getLevel().addFreshEntity(balloon);
        return balloon;
    }

    /** Nobody is in it. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void balloonSinksGently(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1.6);
        double floor = h.absolutePos(new BlockPos(4, 1, 4)).getY();
        h.runAfterDelay(5, () -> h.assertTrue(balloon.getY() > floor + 0.4, "too fast: " + balloon.getY()));
        h.runAfterDelay(40, () -> {
            h.assertTrue(Math.abs(balloon.getY() - floor) < 0.01 && balloon.onGround(), "should stand: " + balloon.getY());
            balloon.discard();
            h.succeed();
        });
    }

    /** However far it came down. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void balloonLandsSoftly(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1.4);
        var rider = EntityType.COW.create(h.getLevel());
        rider.setPos(balloon.position());
        h.getLevel().addFreshEntity(rider);
        rider.startRiding(balloon);
        balloon.fallDistance = 60;
        h.runAfterDelay(30, () -> {
            h.assertTrue(balloon.onGround() && balloon.fallDistance == 0 && rider.getVehicle() == balloon, "should have landed");
            float health = rider.getHealth();
            boolean unhurt = health == rider.getMaxHealth();
            rider.discard();
            balloon.discard();
            h.assertTrue(unhurt, "should not hurt: " + health);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void balloonBurnsCoal(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotAirBalloon balloon = balloon(h, 1);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL, 9));
        for (int i = 0; i < 9; i++) {
            balloon.interact(player, InteractionHand.MAIN_HAND);
        }
        h.assertTrue(balloon.fuel() == HotAirBalloon.MOST && player.getMainHandItem().getCount() == 1, "8 pieces fit in");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLUE_DYE));
        balloon.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(balloon.colour() == DyeColor.BLUE && player.getMainHandItem().isEmpty(), "should be blue");
        balloon.interact(player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getVehicle() == balloon, "should be in it");
        h.runAfterDelay(5, () -> {
            h.assertTrue(balloon.fuel() == HotAirBalloon.MOST && !balloon.isBurning(), "burns only when asked");
            balloon.setFuel(1);
            player.getInventory().setItem(0, new ItemStack(Items.CHARCOAL, 2)); // first, so that nothing picked up from another test burns before it
            player.setJumping(true);
        });
        h.runAfterDelay(15, () -> {
            h.assertTrue(balloon.isBurning() && balloon.fuel() < HotAirBalloon.COAL && balloon.fuel() > HotAirBalloon.COAL - 20 && player.getInventory().getItem(0).getCount() == 1,
                    "takes the next piece from the pilot: " + balloon.fuel());
            HotAirBalloon loaded = ModEntities.HOT_AIR_BALLOON.get().create(h.getLevel());
            loaded.load(balloon.saveWithoutId(new CompoundTag()));
            h.assertTrue(loaded.colour() == DyeColor.BLUE && loaded.fuel() == balloon.fuel() && balloon.getPickResult().get(DataComponents.BASE_COLOR) == DyeColor.BLUE, "should be saved");
            player.stopRiding();
            Vec3 out = player.position();
            balloon.discard();
            h.assertTrue(out.distanceTo(balloon.position()) < 3 && Math.abs(out.y - balloon.getY()) < 0.6, "gets out beside it, not on top: " + out.subtract(balloon.position()));
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void balloonFlies(GameTestHelper h) {
        Vec3 up = Vec3.ZERO, down = Vec3.ZERO;
        for (int i = 0; i < 200; i++) {
            up = HotAirBalloon.fly(up, true, false, 0, 1, -90);
            down = HotAirBalloon.fly(down, false, false, 0, 0, 0);
        }
        h.assertTrue(up.y > 0.2 && up.y < 0.3 && up.x > 0.2 && up.x < 0.3 && Math.abs(up.z) < 0.001, "to the east and up: " + up);
        h.assertTrue(down.y < -0.1 && down.y > -0.2 && down.x == 0, "sinks: " + down);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void balloonNeedsRoom(GameTestHelper h) {
        BlockPos.betweenClosed(1, 0, 1, 6, 0, 6).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = ModItems.HOT_AIR_BALLOON.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos floor = h.absolutePos(new BlockPos(4, 0, 4));
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.upFromBottomCenterOf(floor, 1), Direction.UP, floor, false));
        h.setBlock(4, 4, 4, Blocks.STONE);
        stack.useOn(context);
        h.assertTrue(stack.getCount() == 1, "not under a low roof");
        h.setBlock(4, 4, 4, Blocks.AIR);
        stack.useOn(context);
        var there = h.getLevel().getEntitiesOfClass(HotAirBalloon.class, h.getBounds());
        there.forEach(HotAirBalloon::discard);
        h.assertTrue(stack.isEmpty() && there.size() == 1, "should stand there");
        h.succeed();
    }
}
