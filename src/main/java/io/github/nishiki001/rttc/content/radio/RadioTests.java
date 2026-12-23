package io.github.nishiki001.rttc.content.radio;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Every test has colours of its own, because the air is the same for all of them. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class RadioTests {
    private static final String EMPTY = "empty";
    private static final BlockPos SENDER = new BlockPos(1, 1, 1), RECEIVER = new BlockPos(5, 1, 5);

    private RadioTests() {}

    private static void place(GameTestHelper h, BlockPos pos, boolean sends, DyeColor colour) {
        h.setBlock(pos, ModBlocks.RADIO.get().defaultBlockState().setValue(RadioBlock.SENDS, sends));
        h.<RadioBlockEntity>getBlockEntity(pos).setColour(h.getLevel(), 0, colour);
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void radioCarriesASignal(GameTestHelper h) {
        BlockPos second = SENDER.east(3), other = RECEIVER.west(3);
        place(h, SENDER, true, DyeColor.RED);
        place(h, second, true, DyeColor.RED);
        place(h, RECEIVER, false, DyeColor.RED);
        place(h, other, false, DyeColor.BLUE);
        h.setBlock(SENDER.north(), Blocks.REDSTONE_BLOCK);
        h.setBlock(second.north(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.assertTrue(h.getLevel().getBestNeighborSignal(h.absolutePos(RECEIVER.above())) == 15, "should give it to all sides");
            h.assertBlockProperty(other, RadioBlock.POWER, 0);
            h.getLevel().removeBlockEntity(h.absolutePos(SENDER)); // as a nuke does it
            h.setBlock(SENDER, Blocks.AIR);
        });
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.<RadioBlockEntity>getBlockEntity(second).setColour(h.getLevel(), 1, DyeColor.LIME);
        });
        h.runAfterDelay(15, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0);
            h.setBlock(second, Blocks.AIR);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void radioSwitchesOver(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = h.absolutePos(RECEIVER);
        place(h, SENDER, true, DyeColor.GREEN);
        place(h, RECEIVER, true, DyeColor.WHITE);
        h.setBlock(SENDER.north(), Blocks.REDSTONE_BLOCK);
        // the front faces north, so the left knob is in the east
        ItemStack dye = new ItemStack(Items.GREEN_DYE, 2);
        BlockHitResult left = new BlockHitResult(Vec3.atLowerCornerOf(at).add(0.9, 0.5, 0.25), Direction.NORTH, at, false);
        h.getBlockState(RECEIVER).useItemOn(dye, h.getLevel(), player, InteractionHand.MAIN_HAND, left);
        h.getBlockState(RECEIVER).useItemOn(dye, h.getLevel(), player, InteractionHand.MAIN_HAND, left);
        RadioBlockEntity radio = h.getBlockEntity(RECEIVER);
        h.assertTrue(radio.colour(0) == DyeColor.GREEN && radio.colour(2) == DyeColor.WHITE && dye.getCount() == 1, "one dye for the left knob");
        h.getBlockState(RECEIVER).useWithoutItem(h.getLevel(), player, left);
        h.runAfterDelay(5, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 15);
            h.setBlock(SENDER, Blocks.AIR);
        });
        h.runAfterDelay(10, () -> {
            h.assertBlockProperty(RECEIVER, RadioBlock.POWER, 0);
            h.succeed();
        });
    }

    /** What an unloaded transmitter sent last is still there after a restart. */
    @GameTest(template = EMPTY)
    public static void radioWavesAreSaved(GameTestHelper h) {
        RadioWaves waves = new RadioWaves();
        BlockPos pos = h.absolutePos(SENDER);
        waves.send(h.getLevel(), pos, 77, 9);
        waves.send(h.getLevel(), pos.east(), 77, 4);
        RadioWaves loaded = RadioWaves.load(waves.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.strength(77) == 9 && loaded.strength(78) == 0, "should be the same");
        loaded.send(h.getLevel(), pos, 77, 0);
        h.assertTrue(loaded.strength(77) == 4, "the weaker one is left");
        h.succeed();
    }
}
