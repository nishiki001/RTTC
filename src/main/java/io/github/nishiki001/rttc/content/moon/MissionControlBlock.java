package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The front of the launch pad. The rocket itself isn't made of blocks: it is put together here from what somebody brings. */
public class MissionControlBlock extends FacingElectricBlock implements MultiblockController {
    public static final int HEIGHT = 6;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("AAHAA", "AFFFA", "AFRFA", "AFFFA", "AACAA")
            .layer("M   M", " ... ", " ... ", " ... ", "     ")
            .layer("M   M", " ... ", " ... ", " ... ", "     ")
            .layer("M   M", " ... ", " ... ", " ... ", "     ")
            .layer("M   M", " ... ", " ... ", " ... ", "     ")
            .layer("B   B", " ... ", " ... ", " ... ", "     ")
            .controller('C').block('A', ModBlocks.ASPHALT).block('F', ModBlocks.FIRE_BRICKS).block('R', ModBlocks.REACTOR_CASING).block('H', ModBlocks.FLUID_HATCH).block('M', ModBlocks.MACHINE_CASING)
            .block('B', () -> Blocks.IRON_BARS).clear('.')
            .build();

    public MissionControlBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MissionControlBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    /** The block the rocket stands on. */
    static BlockPos pad(BlockPos pos, Direction facing) {
        return pos.relative(facing.getOpposite(), 2);
    }

    static BlockPos fuelHatch(BlockPos pos, Direction facing) {
        return pos.relative(facing.getOpposite(), 4);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MissionControlBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof MissionControlBlockEntity control ? MachineFilling.use(stack, level, player, hand, control.tank, control.items)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** With an empty hand: what came back, a seat in the rocket, or how it is doing. Sneaking: the button. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player.getMainHandItem().isEmpty() && level.getBlockEntity(pos) instanceof MissionControlBlockEntity control) {
            if (control.unload(player) || control.board(server, player)) {
                return InteractionResult.CONSUME;
            }
            if (player.isSecondaryUseActive()) {
                control.launch(server);
            }
        }
        return Described.use(level, pos, player, this, state.getValue(FACING));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MissionControlBlockEntity control) {
            control.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
