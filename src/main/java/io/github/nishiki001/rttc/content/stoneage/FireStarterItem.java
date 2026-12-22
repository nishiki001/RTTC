package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModTags;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/** Two sticks rubbed together: flint and steel for the stone age. Every try wears it down, but only some make fire. */
public class FireStarterItem extends Item {
    public static final int USES = 8;
    public static final float CHANCE = 0.4F;

    public FireStarterItem(Properties properties) {
        super(properties);
    }

    public static boolean isLighter(ItemStack stack) {
        return stack.is(ModTags.FIRE_LIGHTERS);
    }

    /** One try with a fire starter or flint and steel (which always works), with sound and wear. Server only. */
    public static boolean strike(ServerLevel level, Vec3 at, ItemStack stack, @Nullable Player player, Consumer<Item> onBreak) {
        boolean lights = roll(level, at, stack);
        if (lights) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        stack.hurtAndBreak(1, level, player instanceof ServerPlayer p ? p : null, onBreak);
        return lights;
    }

    /** Whether this try makes fire; shows and plays it if not. */
    private static boolean roll(ServerLevel level, Vec3 at, ItemStack stack) {
        if (!(stack.getItem() instanceof FireStarterItem) || level.random.nextFloat() < CHANCE) {
            return true;
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, 1.6F);
        level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.01);
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean canLight = level.getBlockState(pos).getToolModifiedState(context, ItemAbilities.FIRESTARTER_LIGHT, true) != null
                || BaseFireBlock.canBePlacedAt(level, pos.relative(context.getClickedFace()), context.getHorizontalDirection());
        if (!canLight) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) { // the client doesn't know the roll, so it only swings
            if (roll(server, context.getClickLocation(), context.getItemInHand())) {
                if (context.getPlayer() != null) { // flint and steel plays its sound to everyone else
                    context.getPlayer().playNotifySound(SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return Items.FLINT_AND_STEEL.useOn(context); // also wears down the item in hand
            }
            if (context.getPlayer() != null) {
                context.getItemInHand().hurtAndBreak(1, context.getPlayer(), LivingEntity.getSlotForHand(context.getHand()));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ability == ItemAbilities.FIRESTARTER_LIGHT;
    }
}
