package io.github.nishiki001.rttc.content.elevator;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A tower of three storeys, open in the middle, where it presses a tunnel of plasma up into space. It pays for both ends. */
public class SpaceElevatorBlock extends SkyStationBlock {
    private static final String NONE = "           ", FLOOR = "WMMMMMMMMMW", COILS = "WMMMNNNMMMW";
    private static final String[] BROAD = {"BB       BB", "B         B", NONE, NONE, NONE, NONE, NONE, NONE, NONE, "B         B", "BB       BB"};
    private static final String[] MIDDLE = {NONE, " BB     BB ", " B       B ", NONE, NONE, NONE, NONE, NONE, " B       B ", " BB     BB ", NONE};
    private static final String[] NARROW = {NONE, NONE, "  B     B  ", NONE, NONE, NONE, NONE, NONE, "  B     B  ", NONE, NONE};
    private static final String[] TIP = {NONE, NONE, NONE, "   B   B   ", NONE, NONE, NONE, "   B   B   ", NONE, NONE, NONE};
    private static final String SIDES = " T       T ", INNER = "  T     T  ", RING = "   N   N   ";
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWWWWWWWW", FLOOR, FLOOR, FLOOR, COILS, "IMMMNNNMMMO", COILS, FLOOR, FLOOR, FLOOR, "WWWWWCWWWWW")
            .layer(BROAD).layer(BROAD).layer(BROAD).layer(BROAD)
            .layer("B         B", " TTTTTTTTT ", SIDES, SIDES, SIDES, SIDES, SIDES, SIDES, SIDES, " TTTTTTTTT ", "B         B")
            .layer(MIDDLE).layer(MIDDLE).layer(MIDDLE).layer(MIDDLE)
            .layer(NONE, " B       B ", "  TTTTTTT  ", INNER, INNER, INNER, INNER, INNER, "  TTTTTTT  ", " B       B ", NONE)
            .layer(NARROW).layer(NARROW).layer(NARROW).layer(NARROW)
            .layer(NONE, NONE, "  B     B  ", "   NNNNN   ", RING, RING, RING, "   NNNNN   ", "  B     B  ", NONE, NONE)
            .layer(TIP).layer(TIP).layer(TIP)
            .layer(NONE, NONE, NONE, "   NNNNN   ", RING, RING, RING, "   NNNNN   ", NONE, NONE, NONE)
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('B', ModBlocks.STEEL_BEAM).block('T', ModBlocks.TITANIUM_SHELL).block('N', ModBlocks.FUSION_COIL)
            .block('I', ModBlocks.ITEM_HATCH).block('O', ModBlocks.ITEM_HATCH).wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL)).build();

    public SpaceElevatorBlock(Properties properties) {
        super(properties, 5);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SpaceElevatorBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpaceElevatorBlockEntity(pos, state);
    }
}
