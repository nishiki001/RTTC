package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.joml.Vector3f;

/** Holds a creature, a boat or something that lies around in the air, as long as the button is down. Let go while you turn, and it flies. */
public class TractorBeamItem extends ChargedItem {
    public static final int CAPACITY = 200_000, JOULES = 100;
    private static final double RANGE = 16, LOST = RANGE + 8, HELD = 3, PULL = 0.25, FASTEST = 1.4;
    private static final int LONG = 72_000, SPARKS = 4;
    private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(0.6F, 0.95F, 0.35F), 0.8F);

    public TractorBeamItem(Properties properties) {
        super(CAPACITY, properties);
    }

    /** Neither players nor what carries one, and no bosses. Carts belong to their rails. */
    static boolean canHold(Entity entity) {
        return entity.isAlive() && !entity.isSpectator() && (entity instanceof LivingEntity || entity instanceof Boat || entity instanceof ItemEntity)
                && !entity.isPassenger() && !entity.getType().is(Tags.EntityTypes.BOSSES) && entity.getSelfAndPassengers().noneMatch(Player.class::isInstance);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.hasInfiniteMaterials() && EnergyItem.energy(stack) < JOULES) {
            player.displayClientMessage(Component.translatable("item.rttc.mining_laser.empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        Vec3 from = player.getEyePosition();
        Vec3 end = level.clip(new ClipContext(from, from.add(player.getLookAngle().scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, from, end, new AABB(from, end).inflate(1), TractorBeamItem::canHold, 0.3F);
        if (hit == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            player.setData(ModAttachments.IN_BEAM, hit.getEntity().getId());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.5F, 1.6F);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) {
            return;
        }
        Entity held = level.getEntity(player.getData(ModAttachments.IN_BEAM));
        if (held == null || !canHold(held) || held.distanceTo(player) > LOST || !player.hasInfiniteMaterials() && EnergyItem.drain(stack, JOULES) < JOULES) {
            player.stopUsingItem();
            return;
        }
        Vec3 eyes = player.getEyePosition(), middle = held.getBoundingBox().getCenter();
        Vec3 way = eyes.add(player.getLookAngle().scale(HELD + held.getBbWidth())).subtract(middle).scale(PULL);
        held.setDeltaMovement(way.length() > FASTEST ? way.normalize().scale(FASTEST) : way);
        held.hurtMarked = true;
        held.resetFallDistance();
        if (remaining % 2 == 0) {
            Vec3 hand = eyes.add(0, -0.4, 0);
            for (int i = 1; i <= SPARKS; i++) {
                Vec3 at = hand.lerp(middle, (i - level.random.nextDouble()) / SPARKS);
                server.sendParticles(GREEN, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return LONG;
    }
}
