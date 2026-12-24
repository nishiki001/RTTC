package io.github.nishiki001.rttc.content.climate;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.world.classic.ClassicBiomeSource;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;

/** What a {@link TerraformerBlock} can make of the land. */
enum LandClimate {
    MEADOW("plains"), FOREST("forest"), JUNGLE("jungle"), DESERT("desert"), SNOW("snowy_plains"),
    /** As the world was made. */
    ORIGINAL(null);

    enum Ground {
        GREEN, SAND, KEEP
    }

    @Nullable
    private final String biome;

    LandClimate(@Nullable String biome) {
        this.biome = biome;
    }

    Component title() {
        return Component.translatable("gui.rttc.terraformer." + name().toLowerCase(Locale.ROOT));
    }

    /** For a place in quarts, which are four blocks. In a Classic world one of ours, with the old colours. */
    Holder<Biome> biome(ServerLevel level, int x, int y, int z) {
        BiomeSource source = level.getChunkSource().getGenerator().getBiomeSource();
        if (this.biome == null) {
            return source.getNoiseBiome(x, y, z, level.getChunkSource().randomState().sampler());
        }
        ResourceLocation id = source instanceof ClassicBiomeSource ? RTTC.id(this.biome) : ResourceLocation.withDefaultNamespace(this.biome);
        return level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, id));
    }

    Ground ground(Holder<Biome> biome) {
        if (this != ORIGINAL) {
            return this == DESERT ? Ground.SAND : Ground.GREEN;
        }
        if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BADLANDS)) {
            return Ground.KEEP;
        }
        return biome.is(id -> id.location().getPath().equals(DESERT.biome)) ? Ground.SAND : Ground.GREEN;
    }
}
