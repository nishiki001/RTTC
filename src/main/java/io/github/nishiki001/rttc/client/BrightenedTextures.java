package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FastColor;

/**
 * Atlas source {@code rttc:brighten}: adds a brighter copy of each texture as a separate sprite ({@link #brightId}), made
 * while the atlas loads; the originals stay as they are. {@link ClassicLook} uses the copies. Vanilla's
 * grey foliage textures are too dark for any biome tint to reach Alpha's greens (a tint can only darken). A tint also gives
 * every shade the same hue, while Alpha's dark grass is greener and its light grass paler, hence a curve per channel:
 * {@code PIVOT * gain * (value / PIVOT) ^ exponent}, in the order red, green, blue.
 * Not for animated textures.
 */
public record BrightenedTextures(List<ResourceLocation> textures, List<Float> gain, List<Float> exponent) implements SpriteSource {
    /** The mean grey of vanilla's grass block top. */
    private static final float PIVOT = 147;
    public static final MapCodec<BrightenedTextures> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.listOf().fieldOf("textures").forGetter(BrightenedTextures::textures),
            Codec.FLOAT.listOf(3, 3).fieldOf("gain").forGetter(BrightenedTextures::gain),
            Codec.FLOAT.listOf(3, 3).fieldOf("exponent").forGetter(BrightenedTextures::exponent)).apply(i, BrightenedTextures::new));
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

    /** The same gain for every channel: brighter, hue unchanged. */
    static BrightenedTextures even(float gain, String... blocks) {
        return new BrightenedTextures(blockTextures(blocks), List.of(gain, gain, gain), List.of(1F, 1F, 1F));
    }

    static List<ResourceLocation> blockTextures(String... blocks) {
        return Stream.of(blocks).map(b -> ResourceLocation.withDefaultNamespace("block/" + b)).toList();
    }

    /** The sprite id of a texture's Classic version: minecraft:block/oak_leaves becomes rttc:classic/block/oak_leaves. */
    public static ResourceLocation brightId(ResourceLocation id) {
        return RTTC.id("classic/" + id.getPath());
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        for (ResourceLocation id : this.textures) {
            ResourceLocation file = TEXTURE_ID_CONVERTER.idToFile(id);
            resources.getResource(file).ifPresentOrElse(
                    resource -> output.add(brightId(id), loader -> load(brightId(id), resource)),
                    () -> RTTC.LOGGER.warn("Cannot brighten missing texture {}", file));
        }
    }

    private SpriteContents load(ResourceLocation id, Resource resource) {
        try (var in = resource.open(); NativeImage original = NativeImage.read(in)) {
            NativeImage bright = original.mappedCopy(this::brighten);
            return new SpriteContents(id, new FrameSize(bright.getWidth(), bright.getHeight()), bright, ResourceMetadata.EMPTY);
        } catch (IOException e) {
            RTTC.LOGGER.error("Cannot brighten texture {}", id, e);
            return null; // the atlas shows the missing texture
        }
    }

    private int brighten(int abgr) {
        return FastColor.ABGR32.color(FastColor.ABGR32.alpha(abgr), curve(2, FastColor.ABGR32.blue(abgr)),
                curve(1, FastColor.ABGR32.green(abgr)), curve(0, FastColor.ABGR32.red(abgr)));
    }

    private int curve(int channel, int value) {
        double curved = PIVOT * this.gain.get(channel) * Math.pow(value / PIVOT, this.exponent.get(channel));
        return (int) Math.min(255, Math.round(curved));
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
