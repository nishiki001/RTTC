package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** Carries items, which can be seen in it. Connects to other pipes and to everything with an inventory. */
public class ItemPipeBlock extends PipeShapeBlock implements EntityBlock {
    public final PipeMaterial material;

    public ItemPipeBlock(PipeMaterial material, Properties properties) {
        super(RADIUS, Capabilities.ItemHandler.BLOCK, properties);
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.item_pipe", this.material.speed).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(properties -> new ItemPipeBlock(this.material, properties));
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof ItemPipeBlock;
    }

    @Override
    protected boolean joins(Block pipe) {
        return this.material.connects(((ItemPipeBlock) pipe).material);
    }

    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.ITEM_PIPE.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != type()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((ItemPipeBlockEntity) be).clientTick() : (l, pos, s, be) -> ((ItemPipeBlockEntity) be).serverTick();
    }

    /** Only if things can go another way now, not for a light that goes on. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!state.is(oldState.getBlock()) || PROPERTY_BY_DIRECTION.values().stream().anyMatch(side -> state.getValue(side) != oldState.getValue(side))
                || !state.getOptionalValue(OneWayPipeBlock.OUT).equals(oldState.getOptionalValue(OneWayPipeBlock.OUT))) {
            forgetNetwork(level, pos);
        }
    }

    private static void forgetNetwork(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) {
            server.getExistingData(ModAttachments.PIPE_NETWORKS).ifPresent(networks -> networks.changed(pos));
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe) {
            pipe.dropContents();
        }
        if (!(newState.getBlock() instanceof ItemPipeBlock)) { // else onPlace does it
            forgetNetwork(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
