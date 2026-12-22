package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import java.util.List;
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
 * while the atlas loads; the originals stay as they are. {@link ClassicLook} uses the copies. Vanilla's grey foliage textures are too dark for any biome tint to reach Alpha's greens (a tint can only darken).
 * Not for animated textures.
 */
public record BrightenedTextures(List<ResourceLocation> textures, float gain) implements SpriteSource {
    public static final MapCodec<BrightenedTextures> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.listOf().fieldOf("textures").forGetter(BrightenedTextures::textures),
            Codec.FLOAT.fieldOf("gain").forGetter(BrightenedTextures::gain)).apply(i, BrightenedTextures::new));
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

    /** The sprite id of a texture's brighter copy: minecraft:block/oak_leaves becomes rttc:classic/block/oak_leaves. */
    static ResourceLocation brightId(ResourceLocation id) {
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
        return FastColor.ABGR32.color(FastColor.ABGR32.alpha(abgr), scale(FastColor.ABGR32.blue(abgr)),
                scale(FastColor.ABGR32.green(abgr)), scale(FastColor.ABGR32.red(abgr)));
    }

    private int scale(int channel) {
        return Math.min(255, Math.round(channel * this.gain));
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
