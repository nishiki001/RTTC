package io.github.nishiki001.rttc.rope;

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

/** Click one {@link RopeEnd}, then another one of the same kind. */
public class RopeItem extends Item {
    private final String messages;

    /** messages is where the texts are that it tells the player. */
    public RopeItem(String messages, Properties properties) {
        super(properties);
        this.messages = messages;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RopeEnd post) || !post.takes(context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            Player player = context.getPlayer();
            int longest = post.longest(context.getItemInHand()); // before the last one is used up
            String message = tie(level, context.getItemInHand(), post, player != null && player.hasInfiniteMaterials());
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.rttc." + this.messages + "." + message, longest), true);
            }
            level.playSound(null, context.getClickedPos(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** Returns what to tell the player. */
    public static String tie(ServerLevel level, ItemStack rope, RopeEnd post, boolean free) {
        BlockPos here = post.getBlockPos();
        GlobalPos first = rope.remove(ModDataComponents.LINK);
        RopeEnd other = first != null && first.dimension() == level.dimension() && BlockNetworks.loadedChunk(level, first.pos()) != null
                && level.getBlockEntity(first.pos()) instanceof RopeEnd found && found != post && found.getType() == post.getType() ? found : null;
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
        RopeLine line = other.line(here);
        if (line.length() > post.longest(rope)) {
            return "too_long";
        }
        if (!line.isFree(level)) {
            return "blocked";
        }
        if (other.isFull()) {
            return "full";
        }
        String objection = other.objection(level, post);
        if (objection != null) {
            return objection;
        }
        post.tie(other, rope);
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
