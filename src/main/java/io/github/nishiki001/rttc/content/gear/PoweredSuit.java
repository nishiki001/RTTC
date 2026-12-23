package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModArmorMaterials;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * Tiered powered armour: protects poorly when empty, gains full armour and toughness while charged, and takes a
 * fraction off every armour-mitigated hit at a cost that grows faster for heavy hits.
 */
public final class PoweredSuit {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** Damage at which the extra cost per point of damage doubles. */
    public static final double HEAVY_SCALE = 20;

    public enum Tier {
        VOLT(ModArmorMaterials.VOLT, 400_000, 1000, 0.20, Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3), 2);

        public final DeferredHolder<ArmorMaterial, ArmorMaterial> material;
        /** Capacity of one piece, in J. */
        public final int capacity;
        /** Base cost for a whole suit per point of incoming damage, in J. */
        public final int joulesPerDamage;
        /** Fraction of post-armour damage a full charged suit removes. */
        public final double reduction;
        private final Map<ArmorItem.Type, Integer> armor;
        /** Toughness of each piece while charged. */
        public final float toughness;

        Tier(DeferredHolder<ArmorMaterial, ArmorMaterial> material, int capacity, int joulesPerDamage, double reduction, Map<ArmorItem.Type, Integer> armor, float toughness) {
            this.material = material;
            this.capacity = capacity;
            this.joulesPerDamage = joulesPerDamage;
            this.reduction = reduction;
            this.armor = armor;
            this.toughness = toughness;
        }

        public int armor(ArmorItem.Type type) {
            return this.armor.getOrDefault(type, 0);
        }
    }

    private PoweredSuit() {}

    @Nullable
    public static Tier tier(ItemStack stack) {
        if (stack.getItem() instanceof PoweredArmorItem armor) {
            for (Tier tier : Tier.values()) {
                if (armor.getMaterial().is(tier.material.getKey())) {
                    return tier;
                }
            }
        }
        return null;
    }

    /** Share of the suit's reduction and energy cost carried by one slot. */
    public static double share(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD, FEET -> 0.15;
            case CHEST -> 0.40;
            case LEGS -> 0.30;
            default -> 0;
        };
    }

    /** Whole-suit cost in J for a hit of {@code damage} before armour. */
    public static double cost(Tier tier, double damage) {
        return tier.joulesPerDamage * damage * (1 + damage / HEAVY_SCALE);
    }

    public static void onAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof PoweredArmorItem armor) || EnergyItem.energy(stack) == 0) {
            return;
        }
        Tier tier = tier(stack);
        if (tier == null) {
            return;
        }
        ArmorItem.Type type = armor.getType();
        int extraArmor = tier.armor(type) - armor.getDefense();
        float extraToughness = tier.toughness - armor.getMaterial().value().toughness();
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation id = RTTC.id("powered_suit." + type.getName());
        if (extraArmor > 0) {
            event.addModifier(Attributes.ARMOR, new AttributeModifier(id, extraArmor, AttributeModifier.Operation.ADD_VALUE), slot);
        }
        if (extraToughness > 0) {
            event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, extraToughness, AttributeModifier.Operation.ADD_VALUE), slot);
        }
    }

    /** Runs after shield, invulnerability frames and vanilla armour, while final damage can still be lowered. */
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            return;
        }
        DamageContainer hit = event.getContainer(); // what a shield or the moment after the last hit kept off costs nothing
        float incoming = hit.getOriginalDamage() - hit.getBlockedDamage() - hit.getReduction(DamageContainer.Reduction.INVULNERABILITY);
        if (incoming <= 0 || event.getNewDamage() <= 0) {
            return;
        }
        double reduction = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack worn = player.getItemBySlot(slot);
            Tier tier = tier(worn);
            if (tier == null || EnergyItem.energy(worn) <= 0) {
                continue;
            }
            double share = share(slot);
            reduction += tier.reduction * share;
            if (!player.hasInfiniteMaterials()) {
                int joules = (int) Math.min(Integer.MAX_VALUE, Math.round(cost(tier, incoming) * share));
                EnergyItem.drain(worn, joules);
            }
        }
        if (reduction > 0) {
            event.setNewDamage((float) (event.getNewDamage() * Math.max(0, 1 - reduction)));
        }
    }
}
