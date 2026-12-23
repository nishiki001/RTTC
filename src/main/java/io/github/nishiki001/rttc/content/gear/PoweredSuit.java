package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModArmorMaterials;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * Tiered powered armour: protects poorly when empty, gains full armour and toughness while charged, and takes a
 * fraction off every armour-mitigated hit at a cost that grows faster for heavy hits.
 */
public final class PoweredSuit {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<ArmorItem.Type, Integer> DIAMOND_ARMOR = Map.of(
            ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3);
    private static final int SECOND = 20;
    /** Damage at which the extra cost per point of damage doubles. */
    public static final double HEAVY_SCALE = 20;
    /** Oxygen used per second when breathing from the suit, and refilled per second inside an oxygen vent's room, in mB. */
    public static final int OXYGEN_PER_SECOND = 1, OXYGEN_REFILL = 20;

    public enum Tier {
        VOLT(ModArmorMaterials.VOLT, 400_000, 1000, 0.20, DIAMOND_ARMOR, 2, 0, 0),
        ECLIPSE(ModArmorMaterials.ECLIPSE, 1_600_000, 1000, 0.40, DIAMOND_ARMOR, 3, 0.1, 2000);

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
        /** Knockback resistance of each piece while charged (0.1 matches netherite). */
        public final double knockbackResistance;
        /** Oxygen held by the chestplate, in mB; 0 if the tier has no air supply. */
        public final int oxygen;

        Tier(DeferredHolder<ArmorMaterial, ArmorMaterial> material, int capacity, int joulesPerDamage, double reduction,
                Map<ArmorItem.Type, Integer> armor, float toughness, double knockbackResistance, int oxygen) {
            this.material = material;
            this.capacity = capacity;
            this.joulesPerDamage = joulesPerDamage;
            this.reduction = reduction;
            this.armor = armor;
            this.toughness = toughness;
            this.knockbackResistance = knockbackResistance;
            this.oxygen = oxygen;
        }

        public int armor(ArmorItem.Type type) {
            return this.armor.getOrDefault(type, 0);
        }
    }

    /** Fill-only oxygen tank on suit chestplates with an air supply. */
    public static final class OxygenTank extends FluidHandlerItemStack {
        public OxygenTank(ItemStack stack, int capacity) {
            super(ModDataComponents.FLUID, stack, capacity);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return fluid.is(ModFluids.OXYGEN);
        }

        @Override
        public boolean canDrainFluidType(FluidStack fluid) {
            return false;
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

    /** Oxygen currently stored on a suit chestplate, in mB. */
    public static int oxygen(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.FLUID, SimpleFluidContent.EMPTY);
        return content.is(ModFluids.OXYGEN) ? content.getAmount() : 0;
    }

    /** Oxygen capacity of {@code stack} in mB, or 0 if it holds no oxygen. */
    public static int oxygenCapacity(ItemStack stack) {
        if (stack.getItem() instanceof PoweredArmorItem armor && armor.getType() == ArmorItem.Type.CHESTPLATE) {
            Tier tier = tier(stack);
            return tier != null ? tier.oxygen : 0;
        }
        return 0;
    }

    private static void setOxygen(ItemStack stack, int amount) {
        if (amount > 0) {
            stack.set(ModDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(ModFluids.OXYGEN, amount)));
        } else {
            stack.remove(ModDataComponents.FLUID);
        }
    }

    /** Adds up to {@code amount} mB of oxygen to {@code stack} and returns how much fit. */
    public static int fillOxygen(ItemStack stack, int amount) {
        int cap = oxygenCapacity(stack);
        if (cap <= 0 || amount <= 0) {
            return 0;
        }
        int had = oxygen(stack), added = Math.min(amount, cap - had);
        if (added > 0) {
            setOxygen(stack, had + added);
        }
        return added;
    }

    /** Fills energy and, on an oxygen-bearing chestplate, oxygen. */
    public static ItemStack full(ItemStack stack) {
        EnergyItem.full(stack);
        fillOxygen(stack, Integer.MAX_VALUE);
        return stack;
    }

    public static int oxygenRoom(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        int cap = oxygenCapacity(chest);
        return cap > 0 ? Math.max(0, cap - oxygen(chest)) : 0;
    }

    public static void refillOxygen(Player player, int amount) {
        if (amount > 0) {
            fillOxygen(player.getItemBySlot(EquipmentSlot.CHEST), amount);
        }
    }

    /** Gives air on the Moon and under water when helmet and chestplate are both charged and the chestplate has oxygen. */
    public static void breathe(LivingBreatheEvent event, Player player) {
        if (event.canBreathe()) {
            return;
        }
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD), chest = player.getItemBySlot(EquipmentSlot.CHEST);
        Tier headTier = tier(helmet), chestTier = tier(chest);
        if (headTier == null || headTier.oxygen <= 0 || chestTier == null || chestTier.oxygen <= 0
                || EnergyItem.energy(helmet) <= 0 || EnergyItem.energy(chest) <= 0) {
            return;
        }
        int left = oxygen(chest);
        if (left <= 0) {
            return;
        }
        event.setCanBreathe(true);
        if (!player.level().isClientSide && player.tickCount % SECOND == 0 && !player.hasInfiniteMaterials()) {
            setOxygen(chest, left - OXYGEN_PER_SECOND);
        }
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
        double extraKnockback = tier.knockbackResistance - armor.getMaterial().value().knockbackResistance();
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation id = RTTC.id("powered_suit." + type.getName());
        if (extraArmor > 0) {
            event.addModifier(Attributes.ARMOR, new AttributeModifier(id, extraArmor, AttributeModifier.Operation.ADD_VALUE), slot);
        }
        if (extraToughness > 0) {
            event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, extraToughness, AttributeModifier.Operation.ADD_VALUE), slot);
        }
        if (extraKnockback > 0) {
            event.addModifier(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, extraKnockback, AttributeModifier.Operation.ADD_VALUE), slot);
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
