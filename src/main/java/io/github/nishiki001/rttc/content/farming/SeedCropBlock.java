package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** Grows like wheat, out of a seed of its own. */
public class SeedCropBlock extends CropBlock {
    private final Supplier<? extends ItemLike> seed;

    public SeedCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(properties);
        this.seed = seed;
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return simpleCodec(p -> new SeedCropBlock(this.seed, p));
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seed.get();
    }
}
