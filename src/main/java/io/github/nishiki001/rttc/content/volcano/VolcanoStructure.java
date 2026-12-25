package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.registry.ModWorldgen;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** One volcano, on dry ground that isn't too steep. */
public class VolcanoStructure extends Structure {
    public static final MapCodec<VolcanoStructure> CODEC = simpleCodec(VolcanoStructure::new);
    private static final int SMALLEST = 40, LARGEST = 50, STEEP = 22;

    public VolcanoStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ(), radius = Mth.nextInt(context.random(), SMALLEST, LARGEST);
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int ground = context.chunkGenerator().getFirstFreeHeight(x + i * radius, z + j * radius, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
                low = Math.min(low, ground);
                high = Math.max(high, ground);
            }
        }
        if (low < context.chunkGenerator().getSeaLevel() || high - low > STEEP) {
            return Optional.empty();
        }
        BlockPos middle = new BlockPos(x, low, z);
        long seed = context.random().nextLong();
        int bottom = context.heightAccessor().getMinBuildHeight();
        return Optional.of(new GenerationStub(middle, pieces -> pieces.addPiece(new VolcanoPiece(middle, radius, bottom, seed))));
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.VOLCANO_STRUCTURE.get();
    }
}
