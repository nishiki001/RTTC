package io.github.nishiki001.rttc.content.gear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Unit;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import io.github.nishiki001.rttc.registry.ModDataComponents;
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
        if (has(stack, ModItems.ELECTRIC_LEGGINGS.get())) {
            event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(RTTC.id("electric_leggings"), SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.LEGS);
        } else if (has(stack, ModItems.SPRING_BOOTS.get())) {
            event.addModifier(Attributes.JUMP_STRENGTH, new AttributeModifier(RTTC.id("spring_boots"), SPRING, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
            event.addModifier(Attributes.STEP_HEIGHT, new AttributeModifier(RTTC.id("spring_boots"), STEP, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
        }
    }

    /** Once a second, on the server. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % SECOND != 0) {
            return;
        }
        if (!player.getItemBySlot(EquipmentSlot.HEAD).has(ModDataComponents.NIGHT_VISION_OFF) && use(player, ModItems.GOGGLES.get(), SEEING) > 0) {
            MobEffectInstance potion = player.getEffect(MobEffects.NIGHT_VISION);
            if (potion == null || potion.endsWithin(NIGHT_VISION)) { // or a potion would lose its icon
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION, 0, true, false, false));
            }
        }
        if (player.isSprinting() && !player.isSwimming() && !player.getAbilities().flying && !player.isFallFlying() && !player.isPassenger()) { // also between jumps
            use(player, ModItems.ELECTRIC_LEGGINGS.get(), RUNNING);
        }
    }

    /** Whether it is that, or the piece of a suit that has it built in. */
    private static boolean has(ItemStack stack, PoweredArmorItem gear) {
        PoweredSuit.Tier tier = PoweredSuit.tier(stack);
        return stack.is(gear) || tier != null && tier.gear && ((PoweredArmorItem) stack.getItem()).getType() == gear.getType();
    }

    /** Uses up to so much out of what is worn for that. Returns how much of it there was. */
    private static int use(Player player, PoweredArmorItem gear, int joules) {
        ItemStack worn = player.getItemBySlot(gear.getEquipmentSlot());
        if (!has(worn, gear) || EnergyItem.energy(worn) == 0) {
            return 0;
        }
        return player.hasInfiniteMaterials() ? joules : EnergyItem.drain(worn, joules);
    }

    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            use(player, ModItems.SPRING_BOOTS.get(), JUMP);
        }
    }

    /** They catch every fall that they can pay for, and otherwise a part of it. */
    public static void onFall(LivingFallEvent event) {
        double deep = (event.getDistance() - event.getEntity().getAttributeValue(Attributes.SAFE_FALL_DISTANCE)) * event.getDamageMultiplier(); // none on slime
        if (deep <= 0 || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int needed = Mth.ceil(deep * FALL), paid = use(player, ModItems.SPRING_BOOTS.get(), needed);
        if (paid > 0) {
            event.setDamageMultiplier(event.getDamageMultiplier() * (needed - paid) / needed);
            event.setCanceled(paid == needed);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 1, 1.3F);
        }
    }

    /** Whoever takes the goggles off sees nothing any more, unless they drank a potion. */
    public static void onChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.HEAD && has(event.getFrom(), ModItems.GOGGLES.get()) && !has(event.getTo(), ModItems.GOGGLES.get())) {
            blind(event.getEntity());
        }
    }

    private static void blind(LivingEntity entity) {
        MobEffectInstance effect = entity.getEffect(MobEffects.NIGHT_VISION);
        if (effect != null && effect.isAmbient() && !effect.showIcon() && effect.endsWithin(NIGHT_VISION)) {
            entity.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    /** Switches the goggles or the helmet that is worn off or on again. Returns whether there was one. */
    static boolean switchNightVision(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!has(worn, ModItems.GOGGLES.get())) {
            return false;
        }
        boolean off = !worn.has(ModDataComponents.NIGHT_VISION_OFF);
        if (off) {
            worn.set(ModDataComponents.NIGHT_VISION_OFF, Unit.INSTANCE);
            blind(player);
        } else {
            worn.remove(ModDataComponents.NIGHT_VISION_OFF);
        }
        player.displayClientMessage(Component.translatable("message.rttc.night_vision." + (off ? "off" : "on")), true);
        return true;
    }
}
