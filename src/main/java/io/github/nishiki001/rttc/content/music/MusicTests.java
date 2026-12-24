package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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

    /** Tuned with a click that puts nothing on the phonograph, hung up, and heard from the beginning. A broken one is forgotten, and so are too many. */
    @GameTest(template = "empty")
    public static void speakerJoins(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3), wall = new BlockPos(5, 2, 3), speaker = wall.above();
        h.setBlock(pos, ModBlocks.PHONOGRAPH.get());
        h.setBlock(wall, Blocks.STONE);
        PhonographBlockEntity phonograph = h.getBlockEntity(pos);
        phonograph.setTheItem(ModItems.RECORDS.getLast().toStack());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = ModItems.SPEAKER.toStack(4);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos at = h.absolutePos(pos);
        stack.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        h.assertTrue(stack.has(ModDataComponents.LINK) && stack.getCount() == 4, "should be tuned");
        h.runAfterDelay(3, () -> {
            h.assertTrue(phonograph.isPlaying(), "should play");
            h.placeAt(player, stack, wall, Direction.UP);
            h.assertBlockPresent(ModBlocks.SPEAKER.get(), speaker);
            h.assertTrue(phonograph.speakers().size() == 1 && !phonograph.isPlaying(), "should know it, and begin again");
        });
        h.runAfterDelay(6, () -> {
            h.assertTrue(phonograph.isPlaying(), "should play again");
            Speakers copy = new Speakers(at);
            CompoundTag tag = phonograph.saveWithoutMetadata(h.getLevel().registryAccess());
            copy.load(tag);
            List<BlockPos> heard = new ArrayList<>();
            copy.forEach(h.getLevel(), heard::add);
            h.assertTrue(heard.equals(List.of(h.absolutePos(speaker))), "should remember where it is");
            h.assertTrue(!copy.add(h.getLevel(), new SpeakerBlockEntity(at.above(Speakers.RANGE), ModBlocks.SPEAKER.get().defaultBlockState())), "too far away");
            h.setBlock(speaker, Blocks.AIR);
            h.setBlock(speaker, ModBlocks.SPEAKER.get().defaultBlockState().setValue(SpeakerBlock.FACING, Direction.UP)); // another one, which plays nothing
            phonograph.speakers().forEach(h.getLevel(), gone -> h.fail("there is none any more"));
            h.assertTrue(phonograph.speakers().size() == 0, "should forget it");
            h.succeed();
        });
    }

    /** Without anything to play it hangs there all the same. */
    @GameTest(template = "empty")
    public static void speakerAlone(GameTestHelper h) {
        BlockPos wall = new BlockPos(3, 2, 3);
        h.setBlock(wall, Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = ModItems.SPEAKER.toStack(2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.placeAt(player, stack, wall, Direction.UP);
        h.assertBlockPresent(ModBlocks.SPEAKER.get(), wall.above());
        stack.set(ModDataComponents.LINK, GlobalPos.of(h.getLevel().dimension(), h.absolutePos(wall))); // it was there once
        h.setBlock(wall.above(), Blocks.AIR);
        h.placeAt(player, stack, wall, Direction.UP);
        h.assertBlockPresent(ModBlocks.SPEAKER.get(), wall.above());
        h.succeed();
    }

    /** A sequencer plays on with a speaker, also after that is broken. */
    @GameTest(template = "empty")
    public static void speakerOnSequencer(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3), speaker = new BlockPos(5, 2, 3);
        SequencerBlockEntity sequencer = sequencer(h, pos);
        h.setBlock(speaker, ModBlocks.SPEAKER.get().defaultBlockState().setValue(SpeakerBlock.FACING, Direction.UP));
        h.assertTrue(sequencer.speakers().add(h.getLevel(), h.<SpeakerBlockEntity>getBlockEntity(speaker)), "should fit");
        Tune tune = Tune.EMPTY.at(Tune.FASTEST);
        for (int step = 0; step < Tune.STEPS; step++) {
            tune = tune.with(0, step);
        }
        sequencer.setTune(tune);
        sequencer.turnOn(h.getLevel(), true);
        h.runAfterDelay(15, () -> h.assertTrue(sequencer.speakers().size() == 1, "should still know it"));
        h.runAfterDelay(16, () -> h.setBlock(speaker, Blocks.AIR));
        h.runAfterDelay(30, () -> {
            h.assertTrue(sequencer.speakers().size() == 0 && sequencer.isPlaying(), "should forget it and play on");
            h.succeed();
        });
    }

    /** The nearest plays it, even a pig. */
    @GameTest(template = "empty")
    public static void thereminHearsTheNearest(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.THEREMIN.get());
        h.useBlock(at, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertBlockProperty(at, ThereminBlock.ON, true);
        BlockPos real = h.absolutePos(at);
        h.assertTrue(ThereminBlock.player(h.getLevel(), real) == null, "nobody is there");
        Mob far = h.spawnWithNoFreeWill(EntityType.PIG, at.east(2)), near = h.spawnWithNoFreeWill(EntityType.PIG, at.west());
        h.assertTrue(ThereminBlock.player(h.getLevel(), real) == near, "the nearer one");
        Vec3 middle = Vec3.atCenterOf(real);
        h.assertTrue(ThereminBlock.loudness(near, middle) == 1 && ThereminBlock.loudness(far, middle) > 0.3F && ThereminBlock.loudness(far, middle) < 0.7F, "how loud");
        near.setXRot(-90);
        far.setXRot(4.5F);
        h.assertTrue(ThereminBlock.note(near) == 12 && ThereminBlock.note(far) == -1 && ThereminBlock.pitch(12) == 2, "an octave up, and a real note");
        h.succeed();
    }
}
