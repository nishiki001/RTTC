package io.github.nishiki001.rttc.content.paint;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/** One block for all colours. Right-click with dye changes it, and the item remembers it. */
public abstract class DyedBlock extends Block {
    public static final EnumProperty<DyeColor> COLOUR = EnumProperty.create("colour", DyeColor.class);

    protected DyedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COLOUR, DyeColor.WHITE));
    }

    /** So that new ones stack with those that have been taken down. */
    public static Item.Properties item() {
        return new Item.Properties().component(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(COLOUR, DyeColor.WHITE));
    }

    public static DyeColor colour(ItemStack stack) {
        DyeColor colour = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(COLOUR);
        return colour == null ? DyeColor.WHITE : colour;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOUR);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return dye(stack, state, level, pos, player, hit);
    }

    /** For useItemOn, also of blocks that can't extend this one but have its {@link #COLOUR}. */
    public static ItemInteractionResult dye(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(stack.getItem() instanceof DyeItem dye) || dye.getDyeColor() == state.getValue(COLOUR) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(COLOUR, dye.getDyeColor()));
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return stackOf(state);
    }

    /** With the colour of this one. */
    public static ItemStack stackOf(BlockState state) {
        ItemStack stack = new ItemStack(state.getBlock());
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(COLOUR, state));
        return stack;
    }
}
