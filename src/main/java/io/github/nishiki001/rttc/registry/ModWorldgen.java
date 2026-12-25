package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.bees.WildNestFeature;
import io.github.nishiki001.rttc.content.moon.AsteroidFeature;
import io.github.nishiki001.rttc.content.moon.CraterFeature;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.geothermal.HotSpringFeature;
import io.github.nishiki001.rttc.content.moon.VolcanoFeature;
import io.github.nishiki001.rttc.content.oil.OilWellFeature;
import io.github.nishiki001.rttc.content.salt.SaltFlatFeature;
import io.github.nishiki001.rttc.content.seafloor.BlackSmokerFeature;
import io.github.nishiki001.rttc.content.volcano.VolcanoPiece;
import io.github.nishiki001.rttc.content.volcano.VolcanoStructure;
import io.github.nishiki001.rttc.world.classic.ClassicBiomeSource;
import io.github.nishiki001.rttc.world.classic.ClassicTerrain;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What the world-gen JSON refers to: codec types for the Classic preset ({@code rttc:beta_terrain}, {@code rttc:classic}), and features. */
public final class ModWorldgen {
    public static final DeferredHolder<MapCodec<? extends net.minecraft.world.level.levelgen.DensityFunction>, MapCodec<ClassicTerrain>>
            BETA_TERRAIN = ModRegistries.DENSITY_FUNCTION_TYPES.register("beta_terrain", ClassicTerrain.CODEC::codec);
    public static final DeferredHolder<MapCodec<? extends net.minecraft.world.level.biome.BiomeSource>, MapCodec<ClassicBiomeSource>>
            CLASSIC_BIOME_SOURCE = ModRegistries.BIOME_SOURCES.register("classic", () -> ClassicBiomeSource.CODEC);

    public static final DeferredHolder<Feature<?>, OilWellFeature> OIL_WELL = ModRegistries.FEATURES.register("oil_well", OilWellFeature::new);
    public static final DeferredHolder<Feature<?>, HotSpringFeature> HOT_SPRING = ModRegistries.FEATURES.register("hot_spring", HotSpringFeature::new);
    public static final DeferredHolder<Feature<?>, BlackSmokerFeature> BLACK_SMOKER = ModRegistries.FEATURES.register("black_smoker", BlackSmokerFeature::new);
    public static final DeferredHolder<Feature<?>, SaltFlatFeature> SALT_FLAT = ModRegistries.FEATURES.register("salt_flat", SaltFlatFeature::new);
    public static final DeferredHolder<Feature<?>, CraterFeature> CRATER = ModRegistries.FEATURES.register("crater", CraterFeature::new);
    public static final DeferredHolder<Feature<?>, VolcanoFeature> VOLCANO = ModRegistries.FEATURES.register("volcano", VolcanoFeature::new);
    /** The one in the Overworld is too large for a feature. */
    public static final DeferredHolder<StructureType<?>, StructureType<VolcanoStructure>> VOLCANO_STRUCTURE = ModRegistries.STRUCTURE_TYPES.register("volcano", () -> () -> VolcanoStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> VOLCANO_PIECE = ModRegistries.STRUCTURE_PIECES.register("volcano", () -> (context, tag) -> new VolcanoPiece(tag));

    public static final DeferredHolder<Feature<?>, WildNestFeature> WILD_NEST = ModRegistries.FEATURES.register("wild_nest", WildNestFeature::new);

    public static final DeferredHolder<Feature<?>, AsteroidFeature> ASTEROID = ModRegistries.FEATURES.register("asteroid", AsteroidFeature::new);

    private ModWorldgen() {}

    /** Loads this class so its entries are added before the registers are attached to the bus. */
    static void init() {}
}
