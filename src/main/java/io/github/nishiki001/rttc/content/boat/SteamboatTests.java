package io.github.nishiki001.rttc.content.boat;

import io.github.nishiki001.rttc.machine.VehicleItem;
import net.minecraft.nbt.CompoundTag;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SteamboatTests {
    private static final String EMPTY = "empty";

    private SteamboatTests() {}

    /** Burns coal only while somebody goes ahead with it, nothing but coal, and gives everything back when it is broken. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void steamboatBurnsCoal(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosed(0, 2, 0, 7, 2, 7).forEach(pos -> h.setBlock(pos, pos.getX() % 7 == 0 || pos.getZ() % 7 == 0 ? Blocks.STONE : Blocks.WATER));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(h.absoluteVec(new Vec3(4, 4, 4)));
        player.setXRot(90);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.STEAMBOAT.get()));
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getMainHandItem().isEmpty(), "should be on the water");
        Steamboat boat = h.getEntities(ModEntities.STEAMBOAT.get()).getFirst();
        boat.setItem(3, new ItemStack(Items.OAK_PLANKS, 5));
        player.setPos(boat.position());
        player.startRiding(boat, true);
        h.onEachTick(() -> {
            if (boat.isVehicle()) {
                boat.setPaddleState(true, true); // what the client says
            }
        });
        h.runAfterDelay(20, () -> {
            h.assertTrue(!boat.isSteaming() && boat.getItem(3).getCount() == 5, "no coal, no steam");
            boat.setItem(5, new ItemStack(Items.COAL, 2));
        });
        h.runAfterDelay(40, () -> {
            h.assertTrue(boat.isSteaming() && boat.getItem(5).getCount() == 1, "one piece burns");
            player.stopRiding();
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(!boat.isSteaming() && boat.getItem(5).getCount() == 1, "nobody steers it");
            boat.hurt(h.getLevel().damageSources().playerAttack(player), 100);
            h.assertItemEntityPresent(ModItems.STEAMBOAT.get(), new BlockPos(4, 2, 4), 3);
            h.assertItemEntityPresent(Items.COAL, new BlockPos(4, 2, 4), 3);
            h.assertItemEntityPresent(Items.OAK_PLANKS, new BlockPos(4, 2, 4), 3);
            h.succeed();
        });
    }

    /** A wooden boat would break. The coal that burns is still burning after loading. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void steamboatSurvivesFall(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Steamboat boat = VehicleItem.at(ModEntities.STEAMBOAT.get(), h.getLevel(), h.absoluteVec(new Vec3(4, 6, 4)), 0);
        h.getLevel().addFreshEntity(boat);
        h.runAfterDelay(30, () -> {
            h.assertTrue(boat.onGround(), "should be on the ground");
            boat.fallDistance = 10; // now that it knows it is on land; vanilla looks at that first
        });
        h.runAfterDelay(35, () -> {
            h.assertTrue(boat.isAlive() && boat.fallDistance == 0, "should have landed");
            CompoundTag tag = boat.saveWithoutId(new CompoundTag());
            tag.putInt("burning", 77);
            boat.load(tag);
            h.assertTrue(boat.saveWithoutId(new CompoundTag()).getInt("burning") == 77, "should remember the fire");
            h.succeed();
        });
    }
}
