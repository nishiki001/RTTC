package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * The Alpha-style look, only in Classic worlds: old gravel, brightened copies of vanilla's foliage textures (see
 * {@link BrightenedTextures}), flat-lit grass and leaves, and birch and spruce that follow the biome. Every other world keeps the
 * plain look. The greens themselves are grass_color/foliage_color in the rttc: biomes.
 */
public final class ClassicLook {
    /**
     * Vanilla block textures and their Classic copies. Grass: curves fitted shade by shade to Alpha's grass (plus 5%, as daylight renders a bit dark), for the lime
     * grass_color, whose blue is high enough that the lightest shades don't run out of it and turn yellow. Leaves: the brightest pixel (187, spruce 154) becomes white.
     */
    public static final List<BrightenedTextures> BRIGHTENED = List.of(
            new BrightenedTextures(Stream.concat(Stream.of(RTTC.id("block/lawn_light"), RTTC.id("block/lawn_dark")), BrightenedTextures.blockTextures("grass_block_top", "grass_block_side_overlay", "short_grass",
                    "tall_grass_top", "tall_grass_bottom", "fern", "large_fern_top", "large_fern_bottom").stream()).toList(),
                    List.of(1.316F, 1.35F, 1.073F), List.of(1.26F, 0.76F, 1.97F)),
            BrightenedTextures.even(1.364F, "oak_leaves", "birch_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "vine"),
            BrightenedTextures.even(1.656F, "spruce_leaves"));
    /** Beta's gravel, extracted by scripts/art/classic_copper.py. */
    public static final ResourceLocation GRAVEL = ResourceLocation.withDefaultNamespace("block/gravel");
    private static final List<Block> BLOCKS = List.of(Blocks.GRAVEL, Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN,
            Blocks.LARGE_FERN, Blocks.POTTED_FERN, Blocks.OAK_LEAVES, Blocks.BIRCH_LEAVES, Blocks.SPRUCE_LEAVES,
            Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE);
    /** For items: grass_color and foliage_color of data/rttc/worldgen/biome/plains.json. */
    private static final int GRASS = 0x9DEE78;
    private static final int FOLIAGE = 0x68FF4B;

    private static volatile boolean active; // read by chunk-building threads

    private ClassicLook() {}

    static boolean active() {
        return active;
    }

    /** Main thread. Rebuilds the visible chunks if the look changed after they were built. */
    static void setActive(boolean classic) {
        if (active != classic) {
            active = classic;
            Minecraft.getInstance().levelRenderer.allChanged();
        }
    }

    static void wrapModels(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, TextureAtlasSprite> bright = new HashMap<>();
        Stream.concat(Stream.of(GRAVEL), BRIGHTENED.stream().flatMap(b -> b.textures().stream()))
                .forEach(id -> bright.put(id, event.getTextureGetter().apply(
                        new Material(TextureAtlas.LOCATION_BLOCKS, BrightenedTextures.brightId(id)))));
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (Block block : Stream.concat(BLOCKS.stream(), Stream.of(ModBlocks.LAWN.get())).toList()) {
            boolean flatLit = block instanceof LeavesBlock || block == Blocks.GRASS_BLOCK || block == ModBlocks.LAWN.get();
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                models.computeIfPresent(BlockModelShaper.stateToModelLocation(state), (id, m) -> new ClassicLookModel(m, bright, flatLit));
            }
            if (block.asItem() != Items.AIR) {
                models.computeIfPresent(ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(block.asItem())),
                        (id, m) -> new ClassicLookModel(m, bright, flatLit));
            }
        }
        RTTC.LOGGER.debug("Classic look: {} sprites", bright.size());
    }

    static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level != null && pos != null ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor(), ModBlocks.LAWN.get());
        // vanilla hardcodes these two; in Classic they follow the biome, shifted a little so the trees stay distinct
        event.register((state, level, pos, tint) -> active && level != null && pos != null
                ? birch(BiomeColors.getAverageFoliageColor(level, pos)) : FoliageColor.getBirchColor(), Blocks.BIRCH_LEAVES);
        event.register((state, level, pos, tint) -> active && level != null && pos != null
                ? spruce(BiomeColors.getAverageFoliageColor(level, pos)) : FoliageColor.getEvergreenColor(), Blocks.SPRUCE_LEAVES);
    }

    static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? GRASS : GrassColor.getDefaultColor()),
                Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.TALL_GRASS, Blocks.LARGE_FERN, ModBlocks.LAWN.get());
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? FOLIAGE : FoliageColor.getDefaultColor()),
                Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? birch(FOLIAGE) : FoliageColor.getBirchColor()), Blocks.BIRCH_LEAVES);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? spruce(FOLIAGE) : FoliageColor.getEvergreenColor()), Blocks.SPRUCE_LEAVES);
    }

    private static int birch(int rgb) {
        return shift(rgb, 1.1F, 0.85F, 1.1F); // a bit darker and duller
    }

    private static int spruce(int rgb) {
        return shift(rgb, 0.75F, 0.82F, 0.9F); // darker and cooler
    }

    private static int shift(int rgb, float r, float g, float b) {
        return FastColor.ARGB32.color(255, Math.min(255, Math.round(FastColor.ARGB32.red(rgb) * r)),
                Math.min(255, Math.round(FastColor.ARGB32.green(rgb) * g)),
                Math.min(255, Math.round(FastColor.ARGB32.blue(rgb) * b)));
    }
}
