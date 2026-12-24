package io.github.nishiki001.rttc.content.elevator;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Where the tunnel of a {@link SpaceElevatorBlock} comes down on another planet. It needs no power, but can bring some from home. */
public class OrbitalDockBlock extends SkyStationBlock {
    private static final String FLOOR = "WMMMMMW", EDGE = "WWWWWWW", NONE = "       ", RING = "TN   NT";
    private static final String[] LEGS = {"B     B", NONE, NONE, NONE, NONE, NONE, "B     B"};
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(EDGE, FLOOR, FLOOR, "IMMNMMO", FLOOR, FLOOR, "WWWCWWW")
            .layer(LEGS).layer(LEGS).layer(LEGS)
            .layer("TTTTTTT", "TNNNNNT", RING, RING, RING, "TNNNNNT", "TTTTTTT")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('B', ModBlocks.STEEL_BEAM).block('T', ModBlocks.TITANIUM_SHELL).block('N', ModBlocks.FUSION_COIL)
            .block('I', ModBlocks.ITEM_HATCH).block('O', ModBlocks.ITEM_HATCH)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL)).build();

    public OrbitalDockBlock(Properties properties) {
        super(properties, 3);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(OrbitalDockBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OrbitalDockBlockEntity(pos, state);
    }
}
