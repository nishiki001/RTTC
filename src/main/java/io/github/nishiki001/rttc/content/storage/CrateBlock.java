package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.machine.TurnableBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A lot of one kind of item, which can be seen on the front. Clicks on the front put in and take out; broken from another side, it keeps what is inside. */
public class CrateBlock extends TurnableBlock implements EntityBlock {
    public final CrateMaterial material;

    public CrateBlock(CrateMaterial material, Properties properties) {
        super(properties);
        this.material = material;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new CrateBlock(this.material, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrateBlockEntity(pos, state);
    }

    /** What is in the hand goes in. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || hit.getDirection() != state.getValue(FACING) || !(level.getBlockEntity(pos) instanceof CrateBlockEntity crate)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            int taken = crate.insert(stack, false);
            if (taken > 0) {
                stack.shrink(taken);
                thud(level, pos);
            }
            tell(crate, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** With an empty hand everything of its kind goes in, or, when sneaking, it is locked. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || hit.getDirection() != state.getValue(FACING) || !(level.getBlockEntity(pos) instanceof CrateBlockEntity crate)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (!crate.content().isEmpty() && player.isSecondaryUseActive()) {
                crate.toggleLock();
            } else if (!crate.content().isEmpty()) {
                int taken = 0;
                for (ItemStack stack : player.getInventory().items) {
                    int moved = crate.insert(stack, false);
                    stack.shrink(moved);
                    taken += moved;
                }
                if (taken > 0) {
                    thud(level, pos);
                }
            }
            tell(crate, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void thud(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6F, 0.8F);
    }

    private static void tell(CrateBlockEntity crate, Player player) {
        player.displayClientMessage(CrateItem.describe(crate.content(), ((CrateBlock) crate.getBlockState().getBlock()).material), true);
    }

    /** A left-click on the front takes a stack out, or one item when sneaking. Only an empty crate can be broken from there. */
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CrateBlock) || event.getFace() != state.getValue(FACING) || player.isSpectator()
                || !(level.getBlockEntity(pos) instanceof CrateBlockEntity crate) || crate.content().count() == 0) {
            return;
        }
        event.setCanceled(true);
        // this comes before vanilla's own checks
        if (level.isClientSide || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !player.canInteractWithBlock(pos, 1) || !level.mayInteract(player, pos)
                || !crate.isNewClick()) {
            return;
        }
        player.getInventory().placeItemBackInInventory(crate.extract(player.isSecondaryUseActive() ? 1 : Integer.MAX_VALUE, false));
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.6F, 0.8F);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CrateBlockEntity crate ? crate.signal() : 0;
    }
}
