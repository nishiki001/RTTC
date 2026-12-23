package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Loud and long, for the end of a shift. */
public class WhistleBlock extends BlownBlock {
    public static final IntegerProperty NOTE = IntegerProperty.create("note", 0, 4);
    /** Any two of them sound well together. */
    private static final int[] NOTES = {-5, -3, 0, 2, 4};

    public WhistleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(NOTE, 2));
    }

    @Override
    protected IntegerProperty note() {
        return NOTE;
    }

    @Override
    protected int halfTones(BlockState state) {
        return NOTES[state.getValue(NOTE)];
    }

    @Override
    protected SoundEvent sound() {
        return ModSounds.STEAM_WHISTLE.get();
    }

    @Override
    protected int steam() {
        return WhistleBlockEntity.BLOW;
    }
}
