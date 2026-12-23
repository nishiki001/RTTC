package io.github.nishiki001.rttc.content.steel;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.multiblock.FireboxBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Bakes coal into coke. It has no screen: click it with coal, with an empty hand for the coke, and with a bucket for the creosote. */
public class CokeOvenBlock extends FireboxBlock implements MultiblockController {
    public static final MapCodec<CokeOvenBlock> CODEC = simpleCodec(CokeOvenBlock::new);
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("FFF", "FFF", "FCF")
            .layer("FFF", "F.F", "FFF")
            .layer("FFF", "FHF", "FFF")
            .controller('C').block('F', ModBlocks.KILN_BRICKS, ModBlocks.FIRE_BRICKS).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public CokeOvenBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CokeOvenBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((CokeOvenBlockEntity) be).serverTick();
    }

    /** The hatch in the middle of the top layer, for the creosote. */
    static BlockPos hatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above(2);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof CokeOvenBlockEntity oven ? MachineFilling.use(stack, level, player, hand, oven.tank, oven.items)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Gives out what is done, or else tells how it is doing. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))
                && level.getBlockEntity(pos) instanceof CokeOvenBlockEntity oven) {
            ItemStack made = oven.items.extractItem(CokeOvenBlockEntity.OUTPUT, Integer.MAX_VALUE, false);
            if (made.isEmpty()) {
                player.displayClientMessage(oven.describe(), true);
            } else {
                ItemHandlerHelper.giveItemToPlayer(player, made);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CokeOvenBlockEntity oven) {
            popResource(level, pos, oven.items.getStackInSlot(CokeOvenBlockEntity.INPUT));
            popResource(level, pos, oven.items.getStackInSlot(CokeOvenBlockEntity.OUTPUT));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void animateTop(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockPos top = hatch(state, pos).above();
        level.addParticle(ParticleTypes.LARGE_SMOKE, top.getX() + random.nextDouble(), top.getY() + 0.05, top.getZ() + random.nextDouble(), 0, 0.03, 0);
    }
}
