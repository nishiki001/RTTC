package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.mixin.ServerGamePacketListenerAccessor;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Lifts whoever wears it and holds jump. As with everything else in vanilla the client moves its player; it tells the server when the jets go
 * on and off, and the server uses the energy, softens the fall and shows it to the others.
 */
public class JetpackItem extends ArmorItem implements EnergyItem {
    /** In J: 100 seconds in the air. */
    public static final int CAPACITY = 200_000, PER_TICK = 100;
    private static final double LIFT = 0.15, TOP_SPEED = 0.4, SOFT_LANDING = -0.6;
    private static final float STEER = 0.02F;
    private static final int SOUND_INTERVAL = 5;

    public JetpackItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.CHESTPLATE, properties);
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    /** Whether the one that is worn could lift its player now. */
    private static boolean canFly(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        return worn.is(ModItems.JETPACK) && EnergyItem.energy(worn) >= PER_TICK && !player.getAbilities().flying && !player.isPassenger() && !player.isSpectator()
                && !player.isInWater() && !player.isFallFlying();
    }

    /** On the client, for its own player, before it moves. */
    public static boolean fly(Player player, boolean jumping, float left, float forward) {
        boolean on = jumping && canFly(player);
        if (on) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, Math.max(motion.y, Math.min(motion.y + LIFT, TOP_SPEED)), motion.z);
            player.moveRelative(STEER, new Vec3(left, 0, forward));
        }
        return on;
    }

    /** On the server. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(ModAttachments.JETS_ON) || !player.getData(ModAttachments.JETS_ON) || !canFly(player)) {
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            EnergyItem.drain(player.getItemBySlot(EquipmentSlot.CHEST), PER_TICK);
        }
        if (player.getKnownMovement().y > SOFT_LANDING) { // it takes a moment to stop a long fall
            player.resetFallDistance();
        }
        if (player.connection != null) {
            ((ServerGamePacketListenerAccessor) player.connection).rttc$setAboveGroundTickCount(0); // or it would be kicked for flying
        }
        ServerLevel level = player.serverLevel();
        Vec3 back = Vec3.directionFromRotation(0, player.yBodyRot).scale(-0.35);
        Vec3 side = new Vec3(-back.z, 0, back.x).scale(0.45);
        for (int i = -1; i <= 1; i += 2) {
            level.sendParticles(ParticleTypes.SMOKE, player.getX() + back.x + i * side.x, player.getY() + 0.7, player.getZ() + back.z + i * side.z, 1, 0.02, 0.05, 0.02, 0.01);
        }
        if (level.getGameTime() % SOUND_INTERVAL == 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.08F, 0.6F + level.random.nextFloat() * 0.1F);
        }
    }

    /** The client begins with a new player there, whose jets are off. */
    public static void onTravel(PlayerEvent.PlayerChangedDimensionEvent event) {
        event.getEntity().setData(ModAttachments.JETS_ON, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return EnergyItem.filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    /** From the client: its jets went on or off. */
    public record Jets(boolean on) implements CustomPacketPayload {
        public static final Type<Jets> TYPE = new Type<>(RTTC.id("jets"));
        private static final StreamCodec<ByteBuf, Jets> CODEC = ByteBufCodecs.BOOL.map(Jets::new, Jets::on);

        public static void register(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToServer(TYPE, CODEC, (jets, context) -> context.player().setData(ModAttachments.JETS_ON, jets.on));
        }

        @Override
        public Type<Jets> type() {
            return TYPE;
        }
    }
}
