package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Comparator;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** What is different on another {@link Planet}: nothing to breathe, and everybody is light. And how one gets there and back. */
public final class Moon {
    private static final ResourceLocation LIGHT = RTTC.id("moon_gravity");
    /** With one less somebody drowns, and their own game shows the bubbles. */
    private static final int LAST_BREATH = -19;
    /** How far from the capsule or Mission Control somebody may get out. */
    private static final int NEAR = 3;

    /** What the line does to them. */
    private static final float PULL = 4;

    private Moon() {}

    /** Before the diving helmet, which helps here as it does under water. */
    public static void onBreathe(LivingBreatheEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        Planet planet = Planet.of(player.level());
        if (player.level().isClientSide) {
            if (planet == null && event.canBreathe()) {
                return;
            }
            if (planet != null || player.getAirSupply() > LAST_BREATH) { // only the server knows where there is air, and tells how much is left
                event.setCanBreathe(true);
                event.setRefillAirAmount(0);
            }
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        AirSupplies supplies = AirSupplies.of(level);
        int room;
        if (player.tickCount % 20 == 0 && (room = PoweredSuit.oxygenRoom(player)) > 0) {
            BlockPos ventPos = supplies.ventAt(player.getEyePosition(), level.getGameTime());
            if (ventPos != null && level.isLoaded(ventPos) && level.getBlockEntity(ventPos) instanceof OxygenVentBlockEntity vent) {
                PoweredSuit.refillOxygen(player, vent.drawOxygen(Math.min(PoweredSuit.OXYGEN_REFILL, room)));
            }
        }
        if (planet == null && event.canBreathe()) {
            return; // almost always
        }
        breathe(event, player, planet, supplies.reach(player.getEyePosition(), level.getGameTime()));
    }

    static void breathe(LivingBreatheEvent event, Player player, @Nullable Planet planet, boolean supplied) {
        if (supplied) {
            event.setCanBreathe(true);
        } else if (planet != null && !player.getAbilities().invulnerable) { // water breathing doesn't help where there is no water
            event.setCanBreathe(false);
        }
        PoweredSuit.breathe(event, player);
    }

    /** Plants need air, too. */
    public static void onCropGrow(CropGrowEvent.Pre event) {
        if (isAirless(event.getLevel(), event.getPos())) {
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        }
    }

    public static void onTreeGrow(BlockGrowFeatureEvent event) {
        if (isAirless(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    public static void onBonemeal(BonemealEvent event) {
        if (isAirless(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    private static boolean isAirless(LevelAccessor in, BlockPos pos) {
        return in instanceof ServerLevel level && Planet.of(level) != null && !AirSupplies.of(level).reach(Vec3.atCenterOf(pos), level.getGameTime());
    }

    /** Also after a change of dimension and when somebody comes back to life. */
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity entity) {
            Planet planet = Planet.of(event.getLevel());
            if (planet != null || entity instanceof Player) {
                setLight(entity, planet);
            }
        }
    }

    static void setLight(LivingEntity entity, @Nullable Planet planet) {
        change(entity, Attributes.GRAVITY, planet == null ? null : new AttributeModifier(LIGHT, planet.gravity, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        change(entity, Attributes.SAFE_FALL_DISTANCE, planet == null ? null : new AttributeModifier(LIGHT, planet.fall, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void change(LivingEntity entity, Holder<Attribute> attribute, @Nullable AttributeModifier modifier) {
        AttributeInstance value = entity.getAttribute(attribute);
        if (value != null && modifier != null) {
            value.addOrUpdateTransientModifier(modifier);
        } else if (value != null) {
            value.removeModifier(LIGHT);
        }
    }

    /** Next to the capsule that belongs to this pad; the first time it lands with them. False if this world has no such planet. */
    static boolean land(ServerPlayer player, MissionControlBlockEntity control) {
        ServerLevel there = player.server.getLevel(control.destination().level);
        if (there == null) {
            return false;
        }
        BlockPos capsule = capsule(there, control);
        if (control.destination() == Planet.BELT) {
            player.setData(ModAttachments.BELT_CAPSULE, capsule);
        }
        go(player, there, spot(there, capsule));
        return true;
    }

    /** Whoever falls out of the asteroid belt hangs on a line: it pulls them back to the capsule they came with. */
    public static void onFallOut(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD) && event.getEntity() instanceof ServerPlayer player && Planet.of(player.level()) == Planet.BELT
                && player.getY() < player.level().getMinBuildHeight()) {
            event.setCanceled(true);
            pullBack(player);
        }
    }

    /** It hurts a little, but never kills. Without the capsule they wake up at home. */
    static void pullBack(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos capsule = player.getExistingData(ModAttachments.BELT_CAPSULE).orElse(null);
        if (capsule == null || !level.getBlockState(capsule).is(ModBlocks.RETURN_CAPSULE)) {
            goHome(player, null);
            return;
        }
        go(player, level, spot(level, capsule));
        player.hurt(level.damageSources().fall(), Math.min(PULL, player.getHealth() - 1));
        player.displayClientMessage(Component.translatable("message.rttc.moon.pulled"), true);
    }

    /** Where it is, or where it has just come down. Loads the place. */
    static BlockPos capsule(ServerLevel there, MissionControlBlockEntity control) {
        GlobalPos home = GlobalPos.of(control.getLevel().dimension(), control.getBlockPos());
        BlockPos known = control.capsule();
        if (known != null && there.getBlockEntity(known) instanceof ReturnCapsuleBlockEntity) {
            return known;
        }
        there.getChunk(home.pos());
        BlockPos pos = there.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, home.pos());
        if (control.destination() == Planet.BELT && pos.getY() <= there.getMinBuildHeight()) {
            pos = AsteroidFeature.home(there, home.pos());
        }
        for (BlockPos below = pos.below(); below.getY() >= there.getMinBuildHeight(); below = below.below()) {
            if (there.getBlockState(below).is(ModBlocks.RETURN_CAPSULE) && there.getBlockEntity(below) instanceof ReturnCapsuleBlockEntity older && home.equals(older.home())) {
                control.setCapsule(below); // of the Mission Control before, perhaps under a roof by now
                return below;
            }
        }
        there.setBlockAndUpdate(pos, ModBlocks.RETURN_CAPSULE.get().defaultBlockState());
        if (there.getBlockEntity(pos) instanceof ReturnCapsuleBlockEntity capsule) {
            capsule.setHome(home);
        }
        control.setCapsule(pos);
        return pos;
    }

    /** In front of Mission Control, or, if that is gone, wherever they would wake up. */
    static void goHome(ServerPlayer player, @Nullable GlobalPos home) {
        ServerLevel level = home == null ? null : player.server.getLevel(home.dimension());
        if (level != null && level.getBlockState(home.pos()).is(ModBlocks.MISSION_CONTROL)) {
            go(player, level, spot(level, home.pos()));
        } else {
            player.stopRiding();
            player.changeDimension(player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING));
        }
    }

    /** To another world, or somewhere else in this one. */
    public static void go(ServerPlayer player, ServerLevel level, Vec3 to) {
        player.stopRiding();
        player.resetFallDistance();
        player.changeDimension(new DimensionTransition(level, to, Vec3.ZERO, player.getYRot(), player.getXRot(), DimensionTransition.PLACE_PORTAL_TICKET));
    }

    /** The nearest place where somebody can stand; on top of it if there is none. */
    public static Vec3 spot(ServerLevel level, BlockPos beside) {
        return StreamSupport.stream(BlockPos.withinManhattan(beside, NEAR, 2, NEAR).spliterator(), false).map(BlockPos::immutable)
                .filter(pos -> isFree(level, pos) && isFree(level, pos.above()) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP))
                .min(Comparator.comparingDouble(pos -> pos.distSqr(beside))).map(Vec3::atBottomCenterOf).orElseGet(() -> Vec3.atBottomCenterOf(beside.above()));
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getFluidState(pos).isEmpty();
    }
}
