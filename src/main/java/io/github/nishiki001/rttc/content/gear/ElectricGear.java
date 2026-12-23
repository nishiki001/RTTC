package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What goggles, leggings and spring boots do. Running and jumping are vanilla's attributes, which only a charged one gives, so the clients know them, too. */
public final class ElectricGear {
    /** In J: 1000 seconds in the dark. */
    public static final int GOGGLES = 100_000, SEEING = 100;
    /** 500 seconds of running, or 1000 jumps. */
    public static final int LEGGINGS = 200_000, RUNNING = 400;
    public static final int BOOTS = 200_000, JUMP = 200, FALL = 200;
    private static final int SECOND = 20;
    /** Longer than the 10 seconds at whose end the view begins to flicker. */
    private static final int NIGHT_VISION = 13 * SECOND;
    private static final double SPEED = 0.35, SPRING = 0.17, STEP = 0.4;

    private ElectricGear() {}

    public static void onAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof PoweredArmorItem) || EnergyItem.energy(stack) == 0) {
            return;
        }
        if (stack.is(ModItems.ELECTRIC_LEGGINGS)) {
            event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(RTTC.id("electric_leggings"), SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.LEGS);
        } else if (stack.is(ModItems.SPRING_BOOTS)) {
            event.addModifier(Attributes.JUMP_STRENGTH, new AttributeModifier(RTTC.id("spring_boots"), SPRING, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
            event.addModifier(Attributes.STEP_HEIGHT, new AttributeModifier(RTTC.id("spring_boots"), STEP, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
        }
    }

    /** Once a second, on the server. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % SECOND != 0) {
            return;
        }
        if (use(player, EquipmentSlot.HEAD, ModItems.GOGGLES.get(), SEEING)) {
            MobEffectInstance potion = player.getEffect(MobEffects.NIGHT_VISION);
            if (potion == null || potion.endsWithin(NIGHT_VISION)) { // or a potion would lose its icon
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION, 0, true, false, false));
            }
        }
        if (player.isSprinting() && !player.isSwimming() && !player.getAbilities().flying && !player.isFallFlying() && !player.isPassenger()) { // also between jumps
            use(player, EquipmentSlot.LEGS, ModItems.ELECTRIC_LEGGINGS.get(), RUNNING);
        }
    }

    /** Uses up to so much out of what is worn there. Returns whether there was anything in it. */
    private static boolean use(Player player, EquipmentSlot slot, PoweredArmorItem item, int joules) {
        ItemStack worn = player.getItemBySlot(slot);
        return worn.is(item) && EnergyItem.energy(worn) > 0 && (player.hasInfiniteMaterials() || EnergyItem.drain(worn, joules) > 0);
    }

    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            use(player, EquipmentSlot.FEET, ModItems.SPRING_BOOTS.get(), JUMP);
        }
    }

    /** They catch every fall while there is anything in them. */
    public static void onFall(LivingFallEvent event) {
        double deep = (event.getDistance() - event.getEntity().getAttributeValue(Attributes.SAFE_FALL_DISTANCE)) * event.getDamageMultiplier(); // none on slime
        if (deep > 0 && event.getEntity() instanceof ServerPlayer player && use(player, EquipmentSlot.FEET, ModItems.SPRING_BOOTS.get(), (int) (deep * FALL))) {
            event.setCanceled(true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 1, 1.3F);
        }
    }

    /** Whoever takes the goggles off sees nothing any more, unless they drank a potion. */
    public static void onChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.HEAD && event.getFrom().is(ModItems.GOGGLES) && !event.getTo().is(ModItems.GOGGLES)) {
            MobEffectInstance effect = event.getEntity().getEffect(MobEffects.NIGHT_VISION);
            if (effect != null && effect.isAmbient() && !effect.showIcon() && effect.endsWithin(NIGHT_VISION)) {
                event.getEntity().removeEffect(MobEffects.NIGHT_VISION);
            }
        }
    }
}
