package io.github.nishiki001.rttc.client;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Alpha-style foliage tints. Birch and spruce follow the biome's foliage colour (vanilla hardcodes a dull olive and a
 * dark blue-green), shifted a little so the trees stay easy to tell apart. Items use the Classic plains colours.
 */
final class FoliageColors {
    /** Same values as grass_color and foliage_color in data/rttc/worldgen/biome/plains.json. */
    private static final int GRASS = 0x9DEE62;
    private static final int FOLIAGE = 0x68FF4B;

    private FoliageColors() {}

    static void blocks(RegisterColorHandlersEvent.Block event) {
        event.register(shifted(1.25F, 1.0F, 1.0F), Blocks.BIRCH_LEAVES);
        event.register(shifted(0.75F, 0.82F, 0.9F), Blocks.SPRUCE_LEAVES);
    }

    static void items(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> FastColor.ARGB32.opaque(GRASS),
                Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.TALL_GRASS, Blocks.LARGE_FERN);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(FOLIAGE), Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES,
                Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE);
        event.register((stack, tint) -> shift(FOLIAGE, 1.25F, 1.0F, 1.0F), Blocks.BIRCH_LEAVES);
        event.register((stack, tint) -> shift(FOLIAGE, 0.75F, 0.82F, 0.9F), Blocks.SPRUCE_LEAVES);
    }

    private static BlockColor shifted(float r, float g, float b) {
        return (state, level, pos, tint) -> shift(level != null && pos != null
                ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(), r, g, b);
    }

    private static int shift(int rgb, float r, float g, float b) {
        return FastColor.ARGB32.color(255, Math.min(255, Math.round(FastColor.ARGB32.red(rgb) * r)),
                Math.min(255, Math.round(FastColor.ARGB32.green(rgb) * g)),
                Math.min(255, Math.round(FastColor.ARGB32.blue(rgb) * b)));
    }
}
