package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The spout of a wooden tank on legs, beside the rails. The tank is open, for the rain. */
public class WaterTowerBlock extends FacingElectricBlock implements MultiblockController {
    /** From the spout to the rails: ahead and down. */
    public static final int TO_RAILS = 2, HIGH = 4;
    /** Of the tank, from the spout to its middle, and from its floor to its edge. */
    public static final int TO_MIDDLE = 2, DEEP = 3;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("     ", " L L ", "     ", " L L ", "     ")
            .layer("     ", " L L ", "     ", " L L ", "     ")
            .layer("     ", " L L ", "     ", " L L ", "     ")
            .layer("     ", " L L ", "     ", " L L ", "     ")
            .layer(" PPP ", "PHHHP", "PHHHP", "PHHHP", " PCP ")
            .layer(" PPP ", "P...P", "P...P", "P...P", " PPP ")
            .layer(" PPP ", "P...P", "P...P", "P...P", " PPP ")
            .layer(" PPP ", "P...P", "P...P", "P...P", " PPP ")
            .controller('C')
            .block('L', () -> Blocks.OAK_LOG)
            .block('P', ModBlocks.TREATED_PLANKS)
            .wall('H', ModBlocks.TREATED_PLANKS, List.of(ModBlocks.FLUID_HATCH))
            .clear('.')
            .build();

    public WaterTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(WaterTowerBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTowerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
