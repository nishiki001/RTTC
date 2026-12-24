package io.github.nishiki001.rttc.content.music;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Plays what the phonograph or sequencer plays that its item was tuned to. It does nothing itself: the {@link Speakers} there know it. */
public class SpeakerBlock extends HangingBlock implements EntityBlock {
    public static final MapCodec<SpeakerBlock> CODEC = simpleCodec(SpeakerBlock::new);

    public SpeakerBlock(Properties properties) {
        super(properties, 2, 5);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<SpeakerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpeakerBlockEntity(pos, state);
    }

    /** A record would play on to its end without it. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && !level.isClientSide) {
            level.levelEvent(LevelEvent.SOUND_STOP_JUKEBOX_SONG, pos, 0);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel server && placer instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.rttc.speaker." + connect(server, pos, stack.get(ModDataComponents.LINK))), true);
        }
    }

    /** How that went, as the end of a message. Doesn't load anything. */
    private static String connect(ServerLevel level, BlockPos pos, @Nullable GlobalPos link) {
        if (link == null) {
            return "alone";
        }
        if (!link.dimension().equals(level.dimension()) || !level.isLoaded(link.pos()) || !(level.getBlockEntity(link.pos()) instanceof Speakers.Player player)) {
            return "gone";
        }
        if (!(level.getBlockEntity(pos) instanceof SpeakerBlockEntity speaker) || !player.speakers().add(level, speaker)) {
            return "full";
        }
        level.getBlockEntity(link.pos()).setChanged();
        player.joined(level);
        return "connected";
    }

    /** All of a stack are tuned at once with a click on what they are to play. */
    public static class Item extends BlockItem {
        public Item(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
            Level level = context.getLevel();
            if (context.isSecondaryUseActive() || !(level.getBlockEntity(context.getClickedPos()) instanceof Speakers.Player)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                stack.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), context.getClickedPos()));
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.rttc.speaker.tuned", level.getBlockState(context.getClickedPos()).getBlock().getName()), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return stack.has(ModDataComponents.LINK) || super.isFoil(stack);
        }
    }
}
