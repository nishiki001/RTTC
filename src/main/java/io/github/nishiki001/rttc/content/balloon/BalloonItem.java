package io.github.nishiki001.rttc.content.balloon;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Unfolds where there is room for all of it. */
public class BalloonItem extends Item {
    public BalloonItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        HotAirBalloon balloon = HotAirBalloon.place(level, context.getClickLocation(), context.getItemInHand());
        if (!level.noCollision(balloon, balloon.getBoundingBox())) {
            if (level.isClientSide && context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.rttc.vehicle.no_room", 3, 6), true);
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            level.addFreshEntity(balloon);
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, balloon.position());
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
