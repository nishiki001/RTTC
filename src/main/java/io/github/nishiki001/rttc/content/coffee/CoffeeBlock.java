package io.github.nishiki001.rttc.content.coffee;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** The plant. Its beans are its seeds. */
public class CoffeeBlock extends CropBlock {
    public CoffeeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return simpleCodec(CoffeeBlock::new);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.COFFEE_BEANS;
    }
}
