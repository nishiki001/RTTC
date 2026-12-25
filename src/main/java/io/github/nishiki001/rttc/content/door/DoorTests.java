package io.github.nishiki001.rttc.content.door;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
}
