package io.github.nishiki001.rttc.content.rail;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Puts one of our carts on a rail. Vanilla's MinecartItem only knows vanilla's carts. */
public class CartItem extends Item {
    private final Supplier<? extends EntityType<? extends AbstractMinecart>> type;

    public CartItem(Supplier<? extends EntityType<? extends AbstractMinecart>> type, Properties properties) {
        super(properties.stacksTo(1));
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.RAILS)) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerLevel server) {
            AbstractMinecart cart = this.type.get().create(server);
            boolean slope = state.getBlock() instanceof BaseRailBlock rail && rail.getRailDirection(state, level, pos, null).isAscending();
            cart.moveTo(pos.getX() + 0.5, pos.getY() + 0.0625 + (slope ? 0.5 : 0), pos.getZ() + 0.5);
            cart.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
            server.addFreshEntity(cart);
            server.gameEvent(GameEvent.ENTITY_PLACE, pos, GameEvent.Context.of(context.getPlayer(), server.getBlockState(pos.below())));
        }
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
