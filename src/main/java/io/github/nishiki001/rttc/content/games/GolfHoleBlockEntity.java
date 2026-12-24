package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Remembers who needed the fewest strokes. */
public class GolfHoleBlockEntity extends GameBlockEntity {
    public GolfHoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GOLF_HOLE.get(), pos, state, BestList.fewest());
    }

    /** Without a player if they have left in the meantime. */
    void sink(@Nullable Player player, int strokes, GolfRound round) {
        this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.8F, 1.6F);
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.rttc.golf." + (strokes == 1 ? "hole_in_one" : "in"), strokes, round.holes(), round.strokes()), true);
            finish(player, strokes);
        }
    }
}
