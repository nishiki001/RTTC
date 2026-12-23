package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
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
}
