package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

/** For tests: how a planet would look, without going there. */
record Land(NoiseBasedChunkGenerator generator, RandomState random) {
    static Land of(ServerLevel level, String planet, long seed) {
        var registries = level.registryAccess();
        var settings = registries.registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(ResourceKey.create(Registries.NOISE_SETTINGS, RTTC.id(planet)));
        var biome = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, RTTC.id(planet)));
        return new Land(new NoiseBasedChunkGenerator(new FixedBiomeSource(biome), settings), RandomState.create(settings.value(), registries.lookupOrThrow(Registries.NOISE), seed));
    }

    /** Without making chunks. The density falls evenly with the height, by 1 in 64 blocks. */
    int height(int x, int z) {
        return Mth.floor(88 + 64 * this.random.router().finalDensity().compute(new DensityFunction.SinglePointContext(x, 88, z)));
    }

    /** Where its biomes are, from the same file as in a real world. */
    static BiomeSource regions(ServerLevel level, String planet) throws IOException {
        try (var reader = level.getServer().getResourceManager().openAsReader(RTTC.id("dimension/" + planet + ".json"))) {
            var source = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("generator").get("biome_source");
            return BiomeSource.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), source).getOrThrow();
        }
    }
}
