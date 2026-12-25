package io.github.nishiki001.rttc.content.thermal;

import io.github.nishiki001.rttc.RTTC;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** How hot a block is, from 1 to 4, or how cold, from -1 to -4. A data map, so that packs can add blocks. */
public record Warmth(int value) {
    public static final Codec<Warmth> CODEC = Codec.intRange(-4, 4).xmap(Warmth::new, Warmth::value);
    public static final DataMapType<Block, Warmth> MAP = DataMapType.builder(RTTC.id("warmth"), Registries.BLOCK, CODEC).build();

    /** 0 for most. Only a source counts of a liquid, and only a fire that burns. */
    public static int of(BlockState state) {
        Warmth warmth = state.getBlockHolder().getData(MAP);
        boolean counts = warmth != null && (state.getFluidState().isEmpty() || state.getFluidState().isSource()) && state.getOptionalValue(BlockStateProperties.LIT).orElse(true);
        return counts ? warmth.value : 0;
    }
}
