package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** Grows like wheat; gives string. */
public class FlaxBlock extends CropBlock {
    public static final MapCodec<FlaxBlock> CODEC = simpleCodec(FlaxBlock::new);

    public FlaxBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.FLAX_SEEDS;
    }
}
