package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;

/** What a {@link LargeBoilerBlock large boiler} is made of. All have the same shape: a firebox of bricks and a tall kettle on it. */
public enum BoilerTier {
    BRONZE(4, 3, 1200, ModBlocks.BRONZE_CASING, ModBlocks.ENCASED_ADOBE_BRICKS),
    STEEL(8, 5, 1800, ModBlocks.MACHINE_CASING, ModBlocks.ENCASED_FIRE_BRICKS);

    /** How many small boilers it is worth, and how many of them it burns the coal of. */
    public final int size, coal;
    /** So many ticks of fire until it makes all of its steam. */
    public final int warmUp;
    public final MultiblockPattern pattern;

    BoilerTier(int size, int coal, int warmUp, Supplier<? extends Block> wall, Supplier<? extends Block> firebox) {
        this.size = size;
        this.coal = coal;
        this.warmUp = warmUp;
        this.pattern = MultiblockPattern.builder()
                .layer("FHF", "FFF", "FCF")
                .layer("WWW", "W.W", "WWW")
                .layer("WWW", "W.W", "WWW")
                .layer("WWW", "WHW", "WWW")
                .controller('C').wall('F', firebox, List.of(ModBlocks.FLUID_HATCH)).block('W', wall).block('H', ModBlocks.FLUID_HATCH).clear('.')
                .build();
    }
}
