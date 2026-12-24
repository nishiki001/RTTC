package io.github.nishiki001.rttc.content.cannon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/** An upright gun out of coils. It shoots its load to wherever somebody lights a {@link SupplyFlareItem flare} of it. */
public class SupplyCannonBlock extends FacingElectricBlock implements MultiblockController {
    /** While it could shoot. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller back to the middle, and from there up to above the muzzle. */
    public static final int RADIUS = 2, MUZZLE = 9;
    private static final String NONE = "     ", LEGS = "B   B";
    private static final String[] BARREL = {NONE, " MMM ", " M.M ", " MMM ", NONE}, COIL = {NONE, " NNN ", " N.N ", " NNN ", NONE};
    private static final String[] FOOT = {LEGS, " MMM ", " M.M ", " MMM ", LEGS};
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WMMMW", "WMMMW", "WMMMW", "WWCWW")
            .layer(FOOT).layer(FOOT).layer(COIL).layer(BARREL).layer(COIL).layer(BARREL).layer(COIL)
            .layer(NONE, " TTT ", " T.T ", " TTT ", NONE)
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('B', ModBlocks.STEEL_BEAM).block('N', ModBlocks.WINDING).block('T', ModBlocks.TITANIUM_SHELL)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public SupplyCannonBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SupplyCannonBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SupplyCannonBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** For {@link SupplyCannonBlockEntity#triggerEvent}. */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int value) {
        BlockEntity cannon = level.getBlockEntity(pos);
        return cannon != null && cannon.triggerEvent(id, value);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SupplyCannonBlockEntity cannon) {
            for (int slot = 0; slot < cannon.items.getSlots(); slot++) {
                popResource(level, pos, cannon.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
