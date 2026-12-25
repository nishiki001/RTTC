package io.github.nishiki001.rttc.content.door;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DoorTests {
    private static final BlockPos DOOR = new BlockPos(3, 2, 3), WALL = DOOR.east(), PAD = WALL.north();

    private DoorTests() {}

    private static KeypadMenu type(KeypadBlockEntity keypad, Player player, String code) {
        KeypadMenu menu = new KeypadMenu(1, keypad);
        code.chars().forEach(digit -> menu.clickMenuButton(player, digit - '0'));
        menu.clickMenuButton(player, KeypadMenu.ENTER);
        return menu;
    }

    /** The first code counts, a wrong one opens nothing and locks it for a while, and clients never hear it. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void keypadOpensDoor(GameTestHelper h) {
        h.setBlock(DOOR.below(), Blocks.STONE);
        h.setBlock(DOOR, ModBlocks.STEEL_DOOR.get());
        h.setBlock(DOOR.above(), ModBlocks.STEEL_DOOR.get().defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        h.setBlock(WALL, Blocks.STONE);
        h.setBlock(PAD, ModBlocks.KEYPAD.get().defaultBlockState().setValue(KeypadBlock.FACING, Direction.NORTH));
        KeypadBlockEntity keypad = h.getBlockEntity(PAD);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        KeypadMenu menu = new KeypadMenu(1, keypad);
        h.assertTrue(menu.state() == KeypadMenu.NEW && !menu.clickMenuButton(player, -1) && !menu.clickMenuButton(player, 99), "should want a new code");
        type(keypad, player, "");
        h.assertFalse(keypad.hasCode(), "nothing is no code");
        type(keypad, player, "120456789"); // the last digit is too many
        h.assertBlockProperty(PAD, KeypadBlock.POWERED, false);
        var registries = h.getLevel().registryAccess();
        h.assertTrue(keypad.getUpdateTag(registries).isEmpty() && keypad.getUpdatePacket() == null, "clients shouldn't know the code");
        CompoundTag saved = keypad.saveWithoutMetadata(registries);
        h.assertTrue(saved.getString("code").equals("12045678"), "is " + saved);
        keypad.loadWithComponents(saved, registries);
        h.assertTrue(type(keypad, player, "1").state() == KeypadMenu.WRONG, "wrong");
        h.assertTrue(type(keypad, player, "12045678").state() == KeypadMenu.WRONG, "locked for a moment");
        h.assertBlockProperty(DOOR, DoorBlock.OPEN, false);
        h.runAfterDelay(KeypadBlockEntity.LOCKED + 1, () -> {
            type(keypad, player, "12045678");
            h.assertBlockProperty(DOOR, DoorBlock.OPEN, true);
        });
        h.runAfterDelay(KeypadBlockEntity.LOCKED + KeypadBlock.OPEN + 5, () -> {
            h.assertBlockProperty(DOOR, DoorBlock.OPEN, false);
            type(keypad, player, "12045678");
            h.assertBlockProperty(DOOR, DoorBlock.OPEN, true);
            h.setBlock(WALL, Blocks.AIR); // it falls off
            h.assertBlockPresent(Blocks.AIR, PAD);
            h.assertBlockProperty(DOOR, DoorBlock.OPEN, false);
            h.succeed();
        });
    }

    /** A signal opens it for a while, somebody in it keeps it open, a hand only opens it from inside, and it comes and goes in one piece. */
    @GameTest(template = "empty", timeoutTicks = 600)
    public static void vaultDoorKeepsStrangersOut(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        Vec3 out = h.absoluteVec(new Vec3(3.5, 2, 1.5)), in = h.absoluteVec(new Vec3(3.5, 2, 6.5));
        BlockPos ground = h.absolutePos(DOOR.below()), corner = DOOR.east().above(2), signal = DOOR.west(2).above();
        player.moveTo(out.x, out.y, out.z, Direction.SOUTH.toYRot(), 0);
        ItemStack stack = new ItemStack(ModItems.VAULT_DOOR.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false);
        h.setBlock(corner, Blocks.STONE);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertBlockPresent(Blocks.AIR, DOOR); // no room
        h.setBlock(corner, Blocks.AIR);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        BlockPos.betweenClosed(DOOR.west(), corner).forEach(pos -> h.assertBlockPresent(ModBlocks.VAULT_DOOR.get(), pos));
        h.assertTrue(stack.getCount() == 1, "one item");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(DOOR, player);
        h.assertBlockProperty(DOOR, VaultDoorBlock.OPEN, false); // from outside
        h.setBlock(signal, Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(corner, VaultDoorBlock.OPEN, true);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, DOOR);
        h.startSequence().thenIdle(VaultDoorBlockEntity.TIME + 5).thenExecute(() -> {
            h.assertBlockProperty(DOOR, VaultDoorBlock.MOVING, false);
            h.setBlock(signal, Blocks.AIR);
            h.assertBlockProperty(DOOR, VaultDoorBlock.OPEN, true); // for a while
        }).thenIdle(VaultDoorBlockEntity.STAY + VaultDoorBlockEntity.TIME + 10).thenExecute(() -> {
            h.assertBlockProperty(DOOR, VaultDoorBlock.OPEN, false);
            h.assertBlockProperty(DOOR, VaultDoorBlock.MOVING, true); // the pig
            pig.discard();
        }).thenIdle(3).thenExecute(() -> {
            h.assertBlockProperty(DOOR, VaultDoorBlock.MOVING, false);
            player.setPos(in);
            h.useBlock(DOOR, player);
            h.assertBlockProperty(DOOR, VaultDoorBlock.OPEN, true); // from inside
            h.getLevel().destroyBlock(h.absolutePos(corner), true);
            BlockPos.betweenClosed(DOOR.west(), corner).forEach(pos -> h.assertBlockPresent(Blocks.AIR, pos));
            h.assertItemEntityCountIs(ModItems.VAULT_DOOR.get(), DOOR, 4, 1);
        }).thenSucceed();
    }
}
