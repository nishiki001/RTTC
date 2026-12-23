package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** One pipe of a steam organ, with the 25 notes of a note block. */
public class CalliopeBlock extends BlownBlock {
    public static final IntegerProperty NOTE = BlockStateProperties.NOTE;
    /** The note block's one that has the sound's own pitch, an F sharp like the first and the last. */
    private static final int MIDDLE = 12;
    private static final String[] NAMES = {"F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F"};

    public CalliopeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionResult result = super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide && player.isShiftKeyDown()) {
            int note = level.getBlockState(pos).getValue(NOTE);
            player.displayClientMessage(Component.translatable("message.rttc.calliope.note", note, NAMES[note % NAMES.length]), true);
        }
        return result;
    }

    @Override
    protected IntegerProperty note() {
        return NOTE;
    }

    @Override
    protected int halfTones(BlockState state) {
        return state.getValue(NOTE) - MIDDLE;
    }

    @Override
    protected SoundEvent sound() {
        return ModSounds.CALLIOPE.get();
    }

    @Override
    protected int steam() {
        return WhistleBlockEntity.BLOW / 8;
    }
}
