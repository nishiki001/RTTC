package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
 * The Alpha-style greens, only in Classic worlds: brightened copies of vanilla's foliage textures (see
 * {@link BrightenedTextures}), flat-lit leaves, and birch and spruce that follow the biome. Every other world keeps the
 * plain look. The greens themselves are grass_color/foliage_color in the rttc: biomes.
 */
public final class ClassicLook {
    /**
     * Vanilla block textures and how much brighter the Classic copy is. Grass: vanilla's mean of 147 becomes the 204 the
     * grass tints are calibrated for. Leaves: the brightest pixel (187, spruce 154) becomes white.
     */
    public static final Map<Float, List<String>> BRIGHTENED = Map.of(
            1.384F, List.of("grass_block_top", "grass_block_side_overlay", "short_grass", "tall_grass_top", "tall_grass_bottom",
                    "fern", "large_fern_top", "large_fern_bottom"),
            1.364F, List.of("oak_leaves", "birch_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "vine"),
            1.656F, List.of("spruce_leaves"));
    private static final List<Block> BLOCKS = List.of(Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN,
            Blocks.LARGE_FERN, Blocks.POTTED_FERN, Blocks.OAK_LEAVES, Blocks.BIRCH_LEAVES, Blocks.SPRUCE_LEAVES,
            Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE);
    /** For items: grass_color and foliage_color of data/rttc/worldgen/biome/plains.json. */
    private static final int GRASS = 0x9DEE62;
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
        BRIGHTENED.values().stream().flatMap(List::stream).map(t -> ResourceLocation.withDefaultNamespace("block/" + t))
                .forEach(id -> bright.put(id, event.getTextureGetter().apply(
                        new Material(TextureAtlas.LOCATION_BLOCKS, BrightenedTextures.brightId(id)))));
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (Block block : BLOCKS) {
            boolean flatLit = block instanceof LeavesBlock;
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                models.computeIfPresent(BlockModelShaper.stateToModelLocation(state), (id, m) -> new ClassicLookModel(m, bright, flatLit));
            }
            if (block.asItem() != Items.AIR) {
                models.computeIfPresent(ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(block.asItem())),
                        (id, m) -> new ClassicLookModel(m, bright, flatLit));
            }
        }
        RTTC.LOGGER.debug("Classic look: {} brightened sprites", bright.size());
    }

    static void blockColors(RegisterColorHandlersEvent.Block event) {
        // vanilla hardcodes these two; in Classic they follow the biome, shifted a little so the trees stay distinct
        event.register((state, level, pos, tint) -> active && level != null && pos != null
                ? birch(BiomeColors.getAverageFoliageColor(level, pos)) : FoliageColor.getBirchColor(), Blocks.BIRCH_LEAVES);
        event.register((state, level, pos, tint) -> active && level != null && pos != null
                ? spruce(BiomeColors.getAverageFoliageColor(level, pos)) : FoliageColor.getEvergreenColor(), Blocks.SPRUCE_LEAVES);
    }

    static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? GRASS : GrassColor.getDefaultColor()),
                Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.TALL_GRASS, Blocks.LARGE_FERN);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? FOLIAGE : FoliageColor.getDefaultColor()),
                Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? birch(FOLIAGE) : FoliageColor.getBirchColor()), Blocks.BIRCH_LEAVES);
        event.register((stack, tint) -> FastColor.ARGB32.opaque(active ? spruce(FOLIAGE) : FoliageColor.getEvergreenColor()), Blocks.SPRUCE_LEAVES);
    }

    private static int birch(int rgb) {
        return shift(rgb, 1.25F, 1.0F, 1.0F); // a bit yellower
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
