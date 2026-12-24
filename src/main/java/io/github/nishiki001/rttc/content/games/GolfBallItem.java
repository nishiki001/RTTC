package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GolfBallItem extends Item {
    public static final int WHITE = 0xFFF4F4F0;
    private static final double ALONE = 64;

    public GolfBallItem(Properties properties) {
        super(properties);
    }

    /** Lays it on the ground. One that still lies around goes back first. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        Vec3 at = context.getClickLocation();
        if (player == null || context.getClickedFace() != Direction.UP || !level.noCollision(AABB.ofSize(at.add(0, GolfBall.SIZE / 2, 0), GolfBall.SIZE, GolfBall.SIZE, GolfBall.SIZE).deflate(1.0E-3))) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            GolfBall other = GolfBall.of(player, ALONE);
            if (other != null) {
                other.goBack(other.item().copy());
            }
            level.addFreshEntity(new GolfBall(level, player, at, context.getItemInHand()));
            level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
        context.getItemInHand().consume(1, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Sneaking begins a new round. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive() || !stack.has(ModDataComponents.GOLF_ROUND)) {
            return InteractionResultHolder.pass(stack);
        }
        stack.remove(ModDataComponents.GOLF_ROUND);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.rttc.golf.new_round"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        GolfRound round = stack.get(ModDataComponents.GOLF_ROUND);
        if (round != null) {
            lines.add(Component.translatable("message.rttc.golf.round", round.holes(), round.strokes()).withStyle(ChatFormatting.GRAY));
        }
    }
}
