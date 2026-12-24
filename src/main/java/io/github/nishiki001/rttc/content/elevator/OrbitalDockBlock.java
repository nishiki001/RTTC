package io.github.nishiki001.rttc.content.elevator;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Where the tunnel of a {@link SpaceElevatorBlock} comes down on another planet. It needs no power. */
public class OrbitalDockBlock extends SkyStationBlock {
    private static final String FLOOR = "MMMMMMM", NONE = "       ", RING = "TN   NT";
    private static final String[] LEGS = {"B     B", NONE, NONE, NONE, NONE, NONE, "B     B"};
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(FLOOR, FLOOR, FLOOR, "IMMNMMO", FLOOR, FLOOR, "MMMCMMM")
            .layer(LEGS).layer(LEGS).layer(LEGS)
            .layer("TTTTTTT", "TNNNNNT", RING, RING, RING, "TNNNNNT", "TTTTTTT")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('B', ModBlocks.STEEL_BEAM).block('T', ModBlocks.TITANIUM_SHELL).block('N', ModBlocks.FUSION_COIL)
            .block('I', ModBlocks.ITEM_HATCH).block('O', ModBlocks.ITEM_HATCH).build();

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
