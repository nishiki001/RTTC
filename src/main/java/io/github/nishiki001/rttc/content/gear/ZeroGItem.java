package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** A Nova Chestplate that flies like in creative mode. NeoForge's attribute does the flying; only a charged one gives it. */
public class ZeroGItem extends PoweredArmorItem {
    /** In J for each second in the air: 33 minutes. */
    public static final int FLYING = 2000;
    private static final int SECOND = 20;
    /** Seconds before the end at which it warns. */
    private static final int WARNING = 60, LAST_WARNING = 10;
    /** In ticks: time to come down when it is empty. */
    private static final int LANDING = 60 * SECOND;

    public ZeroGItem(Holder<ArmorMaterial> material, Properties properties) {
        super(PoweredSuit.Tier.NOVA, material, Type.CHESTPLATE, properties);
    }

    public static void onAttributes(ItemAttributeModifierEvent event) {
        if (event.getItemStack().getItem() instanceof ZeroGItem && EnergyItem.energy(event.getItemStack()) > 0) {
            event.addModifier(NeoForgeMod.CREATIVE_FLIGHT, new AttributeModifier(RTTC.id("zero_g"), 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        }
    }

    /** Once a second, on the server. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % SECOND != 0 || !player.getAbilities().flying || player.hasInfiniteMaterials() || player.isSpectator()) {
            return;
        }
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(worn.getItem() instanceof ZeroGItem) || EnergyItem.energy(worn) == 0) {
            return;
        }
        int before = EnergyItem.energy(worn) / FLYING;
        EnergyItem.drain(worn, FLYING);
        int left = EnergyItem.energy(worn) / FLYING;
        if (EnergyItem.energy(worn) == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, LANDING, 0, true, false, true));
            player.displayClientMessage(Component.translatable("message.rttc.zero_g.empty").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.6F, 1.6F);
        } else if (before > left && (left == WARNING || left <= LAST_WARNING)) {
            player.displayClientMessage(Component.translatable("message.rttc.zero_g.low", left).withStyle(ChatFormatting.GOLD), true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.rttc.zero_g", Component.keybind("key.jump")).withStyle(ChatFormatting.GRAY));
    }
}
