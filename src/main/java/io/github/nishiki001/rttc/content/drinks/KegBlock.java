package io.github.nishiki001.rttc.content.drinks;

import java.util.List;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Put fruit in, come back later, and bring cups and friends. */
public class KegBlock extends TurnableBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 15, 15);

    public KegBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(KegBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KegBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Brew brew = List.of(Brew.values()).stream().filter(b -> stack.is(b.ingredient())).findFirst().orElse(null);
        if (brew == null && !stack.is(ModItems.CUP) || !(level.getBlockEntity(pos) instanceof KegBlockEntity keg)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (brew == null) {
            ItemStack drink = keg.tap();
            if (!drink.isEmpty()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, drink));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 0.8F);
                return ItemInteractionResult.SUCCESS;
            }
        } else if (keg.isEmpty() && (stack.getCount() >= KegBlockEntity.FRUIT || player.hasInfiniteMaterials())) {
            ItemStack left = stack.getCraftingRemainingItem();
            stack.consume(KegBlockEntity.FRUIT, player);
            if (!left.isEmpty() && !player.hasInfiniteMaterials()) {
                player.getInventory().placeItemBackInInventory(left.copyWithCount(KegBlockEntity.FRUIT));
            }
            keg.fill(brew);
            level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 1, 1);
        }
        player.displayClientMessage(keg.describe(), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        KegContent content = stack.get(ModDataComponents.KEG);
        if (content != null) {
            lines.add(Component.translatable("message.rttc.keg.ready", content.brew().title(), content.cups()).withStyle(ChatFormatting.GRAY));
        }
    }
}
