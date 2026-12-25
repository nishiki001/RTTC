package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class HandTruckTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3), FLOOR = new BlockPos(6, 1, 6);

    /** As the server does it with a player's click. */
    private static InteractionResult click(ServerPlayer player, BlockPos pos, Direction side) {
        return player.gameMode.useItemOn(player, player.serverLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).relative(side, 0.5), side, pos, false));
    }

    private static ServerPlayer player(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setPos(h.absoluteVec(new Vec3(4.5, 2, 4.5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.HAND_TRUCK.toStack());
        return player;
    }

    /** One half of a double chest, saved with the player in between, and turned with the player. */
    @GameTest(template = "empty")
    public static void handTruckCarriesAChest(GameTestHelper h) {
        ServerPlayer player = player(h);
        ServerLevel level = h.getLevel();
        player.setYRot(Direction.EAST.toYRot());
        BlockPos at = h.absolutePos(AT);
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST);
        level.setBlockAndUpdate(at, chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        BlockPos other = at.relative(ChestBlock.getConnectedDirection(level.getBlockState(at)));
        level.setBlockAndUpdate(other, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        ((ChestBlockEntity) level.getBlockEntity(at)).setItem(5, new ItemStack(Items.DIAMOND, 7));
        click(player, at, Direction.UP);
        h.assertTrue(HandTruckItem.isLoaded(player.getMainHandItem()) && level.getBlockState(at).isAir(), "should be on the truck");
        h.assertTrue(level.getBlockState(other).getValue(ChestBlock.TYPE) == ChestType.SINGLE, "the other half stays");
        h.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(4)).isEmpty(), "nothing drops");

        Tag saved = player.getMainHandItem().save(level.registryAccess());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.parse(level.registryAccess(), saved).orElseThrow());
        player.setYRot(Direction.SOUTH.toYRot());
        click(player, h.absolutePos(FLOOR), Direction.UP);
        BlockPos there = h.absolutePos(FLOOR.above());
        h.assertTrue(level.getBlockEntity(there) instanceof ChestBlockEntity down && down.getItem(5).is(Items.DIAMOND) && down.getItem(5).getCount() == 7, "everything is in it");
        h.assertTrue(level.getBlockState(there).getValue(ChestBlock.FACING) == Direction.NORTH, "looks at the player");
        h.assertFalse(HandTruckItem.isLoaded(player.getMainHandItem()), "empty again");
        level.getServer().getPlayerList().remove(player);
        h.succeed();
    }

    /** Slow with a chest and not without one. Into no wall, onto nobody, and no truck within a truck. */
    @GameTest(template = "empty")
    public static void handTruckHasLimits(GameTestHelper h) {
        ServerPlayer player = player(h);
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(AT);
        ItemStack truck = player.getMainHandItem();
        h.setBlock(AT, Blocks.SPAWNER);
        click(player, at, Direction.UP);
        h.assertFalse(HandTruckItem.isLoaded(truck), "not a spawner");
        h.setBlock(AT, Blocks.BARREL);
        click(player, at, Direction.UP);
        h.assertTrue(HandTruckItem.isLoaded(truck) && !truck.canFitInsideContainerItems(), "a barrel");
        player.setPos(h.absoluteVec(new Vec3(1.5, 2, 1.5)));
        click(player, h.absolutePos(new BlockPos(1, 1, 1)), Direction.UP);
        h.assertTrue(HandTruckItem.isLoaded(truck), "not onto the player");
        h.setBlock(AT, Blocks.CHEST);
        ((ChestBlockEntity) level.getBlockEntity(at)).setItem(0, truck.copy());
        ItemStack second = ModItems.HAND_TRUCK.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, second);
        click(player, at, Direction.UP);
        h.assertTrue(!HandTruckItem.isLoaded(second) && level.getBlockState(at).is(Blocks.CHEST), "a loaded truck is in it");
        h.assertFalse(player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "not slow yet");
        h.onEachTick(() -> truck.getItem().inventoryTick(truck, level, player, 0, false));
        h.succeedWhen(() -> {
            h.assertTrue(player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "slow");
            level.getServer().getPlayerList().remove(player);
        });
    }
}
