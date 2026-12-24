package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MusicTests {
    private MusicTests() {}

    /** Every record has its song. One goes in, plays, is quiet with a signal, begins again, and comes out. */
    @GameTest(template = "empty")
    public static void phonographPlays(GameTestHelper h) {
        ModItems.RECORDS.forEach(record -> h.assertTrue(JukeboxSong.fromStack(h.getLevel().registryAccess(), record.toStack()).isPresent(), record.getId() + " has no song"));
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.PHONOGRAPH.get());
        PhonographBlockEntity phonograph = h.getBlockEntity(pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.RECORDS.getLast().toStack());
        h.useBlock(pos, player);
        h.assertTrue(player.getMainHandItem().isEmpty(), "should take the record");
        h.runAfterDelay(3, () -> {
            h.assertTrue(phonograph.isPlaying() && phonograph.signal() == ModItems.RECORDS.size(), "should play");
            h.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
        });
        h.runAfterDelay(6, () -> {
            h.assertFalse(phonograph.isPlaying(), "should be quiet");
            h.setBlock(pos.above(), Blocks.AIR);
        });
        h.runAfterDelay(9, () -> {
            h.assertTrue(phonograph.isPlaying(), "should begin again");
            h.useBlock(pos, player);
            h.assertTrue(player.getInventory().contains(ModItems.RECORDS.getLast().toStack()) && !phonograph.isPlaying(), "should give it back");
            h.assertBlockProperty(pos, PhonographBlock.HAS_RECORD, false);
            h.succeed();
        });
    }

    private static SequencerBlockEntity sequencer(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos, ModBlocks.SEQUENCER.get().defaultBlockState().setValue(SequencerBlock.FACING, Direction.SOUTH));
        return h.getBlockEntity(pos);
    }

    /** The lights go on and off in time, each on its own side, and two sequencers are always at the same step. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void sequencerKeepsTime(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3), other = new BlockPos(3, 2, 6), left = pos.west(), back = pos.north();
        SequencerBlockEntity one = sequencer(h, pos), two = sequencer(h, other);
        h.setBlock(left, Blocks.REDSTONE_LAMP);
        h.setBlock(back, Blocks.REDSTONE_LAMP);
        h.setBlock(other.west(), Blocks.REDSTONE_LAMP);
        Tune tune = Tune.EMPTY.at(6);
        for (int step = 0; step < Tune.STEPS; step += 2) {
            tune = tune.with(Tune.TONES, step).with(0, step);
        }
        one.setTune(tune);
        two.setTune(tune);
        one.turnOn(h.getLevel(), true);
        h.runAfterDelay(9, () -> h.setBlock(other, h.getBlockState(other).setValue(SequencerBlock.LIT, true))); // as a builder does it
        int[] changes = {0};
        boolean[] was = {false};
        h.onEachTick(() -> {
            boolean lit = h.getBlockState(left).getValue(RedstoneLampBlock.LIT);
            changes[0] += h.getTick() > 40 && lit != was[0] ? 1 : 0;
            was[0] = lit;
            h.assertTrue(!h.getBlockState(back).getValue(RedstoneLampBlock.LIT), "nothing for the back");
        });
        h.runAfterDelay(41 + 8 * 12, () -> {
            h.assertTrue(changes[0] >= 14 && changes[0] <= 17, "8 times on and off, but changed " + changes[0]); // lamps go off 2 ticks late
            h.assertTrue(one.isLight(0) == two.isLight(0), "both at the same step");
            one.turnOn(h.getLevel(), false);
            h.runAfterDelay(8, () -> {
                h.assertTrue(!h.getBlockState(left).getValue(RedstoneLampBlock.LIT), "off");
                h.succeed();
            });
        });
    }

    /** From the screen, and what comes from a cheating client. The item keeps the tune. */
    @GameTest(template = "empty")
    public static void sequencerIsWritten(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        SequencerBlockEntity sequencer = sequencer(h, pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        SequencerMenu menu = new SequencerMenu(1, sequencer);
        h.assertTrue(menu.clickMenuButton(player, SequencerMenu.button(2, 15)) && menu.isOn(2, 15) && !menu.isOn(2, 14), "on");
        h.assertTrue(menu.clickMenuButton(player, SequencerMenu.button(2, 15)) && sequencer.tune().equals(Tune.EMPTY), "off again");
        h.assertTrue(!menu.clickMenuButton(player, -1) && !menu.clickMenuButton(player, SequencerMenu.CLEAR + 1), "no such button");
        for (int i = 0; i < 20; i++) {
            menu.clickMenuButton(player, SequencerMenu.FASTER);
        }
        h.assertTrue(menu.pace() == Tune.FASTEST, "not faster than that");
        menu.clickMenuButton(player, SequencerMenu.button(Tune.ROWS - 1, 0));
        Tune tune = sequencer.tune();
        ItemStack stack = new ItemStack(ModItems.SEQUENCER.get());
        stack.applyComponents(sequencer.collectComponents());
        h.assertTrue(tune.equals(stack.get(ModDataComponents.TUNE)), "the item has it");
        CompoundTag saved = sequencer.saveWithoutMetadata(h.getLevel().registryAccess());
        SequencerBlockEntity loaded = new SequencerBlockEntity(pos, h.getBlockState(pos));
        loaded.loadWithComponents(saved, h.getLevel().registryAccess());
        h.assertTrue(loaded.tune().equals(tune), "and after loading");
        h.succeed();
    }
}
