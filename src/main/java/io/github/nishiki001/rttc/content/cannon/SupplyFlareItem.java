package io.github.nishiki001.rttc.content.cannon;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Click a {@link SupplyCannonBlock supply cannon} with it, and from then on it calls that one: lit anywhere under the same sky, the cannon shoots its load there. */
public class SupplyFlareItem extends ItemNameBlockItem {
    public SupplyFlareItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** First, or the cannon would open its screen. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof SupplyCannonBlockEntity)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            stack.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), pos.immutable()));
            tell(context.getPlayer(), Component.translatable("message.rttc.supply_flare.linked"));
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Only the server knows whether the cannon can shoot, so the client doesn't place it by itself. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getLevel().isClientSide ? InteractionResult.SUCCESS : super.useOn(context);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (!(context.getLevel() instanceof ServerLevel level) || !context.canPlace()) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = context.getClickedPos();
        SupplyCannonBlockEntity cannon = cannon(level, context.getItemInHand());
        Component problem = cannon == null ? Component.translatable("message.rttc.supply_flare." + (context.getItemInHand().has(ModDataComponents.LINK) ? "gone" : "not_linked"))
                : level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) > pos.getY() ? Component.translatable("message.rttc.supply_flare.no_sky") : cannon.check();
        if (problem != null) {
            tell(context.getPlayer(), problem);
            return InteractionResult.FAIL;
        }
        InteractionResult result = super.place(context);
        if (result.consumesAction() && level.getBlockEntity(pos) instanceof SupplyPodBlockEntity pod) {
            cannon.shoot(pod.items);
            tell(context.getPlayer(), Component.translatable("message.rttc.supply_flare.coming"));
        }
        return result;
    }

    /** Loads the place, but only for a player's click. Null if there is none any more, or it is under another sky. */
    @Nullable
    private static SupplyCannonBlockEntity cannon(ServerLevel level, ItemStack stack) {
        GlobalPos link = stack.get(ModDataComponents.LINK);
        return link != null && link.dimension() == level.dimension() && level.getBlockEntity(link.pos()) instanceof SupplyCannonBlockEntity cannon ? cannon : null;
    }

    private static void tell(@Nullable Player player, Component message) {
        if (player != null) {
            player.displayClientMessage(message, true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        GlobalPos link = stack.get(ModDataComponents.LINK);
        lines.add((link == null ? Component.translatable("tooltip.rttc.supply_flare")
                : Component.translatable("tooltip.rttc.linking_tool", link.pos().getX(), link.pos().getY(), link.pos().getZ())).withStyle(ChatFormatting.GRAY));
    }
}
