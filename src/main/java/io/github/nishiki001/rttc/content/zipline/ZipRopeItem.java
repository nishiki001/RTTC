package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** Click one post, then the other. */
public class ZipRopeItem extends Item {
    public ZipRopeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ZipPostBlockEntity post)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            Player player = context.getPlayer();
            String message = tie(level, context.getItemInHand(), post, player != null && player.hasInfiniteMaterials());
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.rttc.zip_line." + message, ZipLine.LONGEST), true);
            }
            level.playSound(null, context.getClickedPos(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** Returns what to tell the player. */
    static String tie(ServerLevel level, ItemStack rope, ZipPostBlockEntity post, boolean free) {
        BlockPos here = post.getBlockPos();
        GlobalPos first = rope.remove(ModDataComponents.LINK);
        ZipPostBlockEntity other = first != null && first.dimension() == level.dimension() && BlockNetworks.loadedChunk(level, first.pos()) != null
                && level.getBlockEntity(first.pos()) instanceof ZipPostBlockEntity found && found != post ? found : null;
        post.check(level);
        if (post.isFull()) {
            return "full";
        }
        if (other == null) {
            rope.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), here));
            return "first";
        }
        if (post.leadsTo(other.getBlockPos())) {
            return "tied_already";
        }
        ZipLine line = ZipLine.between(other.getBlockPos(), here);
        if (line.length() > ZipLine.LONGEST) {
            return "too_long";
        }
        if (!line.isFree(level)) {
            return "blocked";
        }
        if (other.isFull()) {
            return "full";
        }
        post.tie(other);
        if (!free) {
            rope.shrink(1);
        }
        return "tied";
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.LINK);
    }
}
