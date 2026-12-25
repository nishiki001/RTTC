package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.content.builder.WallWork;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bars that one kind of creature walks through as if they weren't there. Its shape does it all, so there is nothing to tick or to save. */
public class SortingGateBlock extends IronBarsBlock {
    public static final EnumProperty<Who> WHO = EnumProperty.create("who", Who.class);
    /** Gates that change together. */
    private static final int MOST = 64;

    public enum Who implements StringRepresentable {
        /** Also what they ride or lead. */
        PLAYERS(false, entity -> entity instanceof Player || entity.getFirstPassenger() instanceof Player || entity instanceof Leashable led && led.getLeashHolder() instanceof Player),
        ADULTS(true, entity -> entity instanceof Animal animal && !animal.isBaby()),
        YOUNG(true, entity -> entity instanceof Animal animal && animal.isBaby()),
        MONSTERS(true, entity -> entity instanceof Enemy),
        ITEMS(false, entity -> entity instanceof ItemEntity || entity instanceof ExperienceOrb);

        /** Whether these look for their own way. */
        private final boolean walk;
        private final Predicate<Entity> passes;

        Who(boolean walk, Predicate<Entity> passes) {
            this.walk = walk;
            this.passes = passes;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public SortingGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(WHO, Who.ADULTS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WHO);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context instanceof EntityCollisionContext who && who.getEntity() != null && state.getValue(WHO).passes.test(who.getEntity()) ? Shapes.empty() : super.getCollisionShape(state, level, pos, context);
    }

    /** The game doesn't say who asks. So the others walk up to it as well, and stand there. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(WHO).walk;
    }

    /** One that is put next to another belongs to it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        for (Direction side : Direction.values()) {
            BlockState next = context.getLevel().getBlockState(context.getClickedPos().relative(side));
            if (next.is(this)) {
                return state.setValue(WHO, next.getValue(WHO));
            }
        }
        return state;
    }

    /** Another one in the hand is for building on. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.is(this.asItem()) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Who next = Who.values()[(state.getValue(WHO).ordinal() + 1) % Who.values().length];
            Direction front = state.getValue(EAST) || state.getValue(WEST) ? Direction.NORTH : Direction.EAST;
            WallWork.walk(level, pos, front, MOST, at -> {
                level.setBlock(at, level.getBlockState(at).setValue(WHO, next), Block.UPDATE_ALL);
                return WallWork.Step.DONE;
            });
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, 0.8F);
            player.displayClientMessage(Component.translatable("message.rttc.sorting_gate." + next.getSerializedName()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
