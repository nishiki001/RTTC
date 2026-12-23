package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.content.electric.Landmarks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Copies the blocks between landmarks when it is used on the middle one. Used up by a {@link BuilderBlock}, which gives it back. */
public class BlueprintItem extends Item {
    /** How high it looks without a fourth landmark. */
    static final int HEIGHT = 16;
    private static final int REST = 20;

    public BlueprintItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player == null || !context.getLevel().getBlockState(pos).is(ModBlocks.LANDMARK)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level && !player.getCooldowns().isOnCooldown(this)) {
            player.getCooldowns().addCooldown(this, REST); // it can be 36000 blocks
            player.displayClientMessage(copy(level, pos, player, context.getItemInHand()), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    private static Component copy(ServerLevel level, BlockPos corner, Player player, ItemStack stack) {
        BoundingBox marked = Landmarks.from(level, corner);
        if (marked == null) {
            return Component.translatable("message.rttc.blueprint.no_landmarks");
        }
        BoundingBox area = marked.getYSpan() > 1 ? marked : new BoundingBox(marked.minX(), marked.minY(), marked.minZ(), marked.maxX(), marked.minY() + HEIGHT - 1, marked.maxZ());
        Direction look = player.getDirection();
        Plan plan = Plan.scan(level, area, look);
        if (plan == null) {
            return Component.translatable("message.rttc.blueprint.empty");
        }
        ItemStack written = new ItemStack(ModItems.BLUEPRINT.get());
        Blueprint blueprint = plan.write(level.getServer());
        written.set(ModDataComponents.BLUEPRINT, blueprint);
        stack.shrink(1);
        if (player.getInventory().getFreeSlot() < 0 || !player.getInventory().add(written)) { // in creative mode, add() throws away what has no room
            player.drop(written, false);
        }
        level.playSound(null, corner, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1, 1);
        return Component.translatable("message.rttc.blueprint.copied", blueprint.width(), blueprint.depth(), blueprint.height());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        Blueprint blueprint = stack.get(ModDataComponents.BLUEPRINT);
        if (blueprint == null) {
            lines.add(Component.translatable("item.rttc.blueprint.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        lines.add(Component.translatable("item.rttc.blueprint.size", blueprint.width(), blueprint.depth(), blueprint.height()).withStyle(ChatFormatting.GRAY));
        for (Blueprint.Need need : blueprint.needs()) {
            lines.add(Component.translatable("item.rttc.blueprint.need", need.count(), need.item().getDescription()).withStyle(ChatFormatting.DARK_AQUA));
        }
        if (blueprint.more() > 0) {
            lines.add(Component.translatable("item.rttc.blueprint.more", blueprint.more()).withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.BLUEPRINT);
    }
}
