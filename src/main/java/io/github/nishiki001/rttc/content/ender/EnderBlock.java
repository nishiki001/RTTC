package io.github.nishiki001.rttc.content.ender;

import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.machine.Described;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A door to one of the {@link EnderChannels}: the one of its colour. */
public abstract class EnderBlock extends DyedBlock implements Described.ByPlace {
    protected EnderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.invalidateCapabilities(pos); // another colour leads somewhere else
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        level.invalidateCapabilities(pos); // it has no block entity that would do it
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(channel(colour(stack)).withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent channel(DyeColor colour) {
        return Component.translatable("tooltip.rttc.ender_channel", Component.translatable("color.minecraft." + colour.getName()));
    }

    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        return channel(level.getBlockState(pos).getValue(COLOUR));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.PORTAL, pos.getX() + random.nextDouble(), pos.getY() + 1, pos.getZ() + random.nextDouble(), 0, -0.4, 0);
    }
}
