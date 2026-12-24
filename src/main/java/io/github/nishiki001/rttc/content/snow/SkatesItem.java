package io.github.nishiki001.rttc.content.snow;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModArmorMaterials;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

/** Boots that are fast on ice and slow elsewhere. */
public class SkatesItem extends ArmorItem {
    private static final ResourceLocation SPEED = RTTC.id("skates");
    static final double ON_ICE = 1, ELSEWHERE = -0.25;
    /** Ice has 0.98, everything else that one walks on 0.8 or less. */
    private static final float SLIPPERY = 0.9F;

    public SkatesItem(Properties properties) {
        super(ModArmorMaterials.SKATES, Type.BOOTS, properties.durability(Type.BOOTS.getDurability(15)));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof LivingEntity wearer && wearer.onGround() && wearer.getItemBySlot(EquipmentSlot.FEET) == stack) {
            var ground = wearer.getOnPos();
            double change = level.getBlockState(ground).getFriction(level, ground, wearer) > SLIPPERY ? ON_ICE : ELSEWHERE;
            AttributeInstance speed = wearer.getAttribute(Attributes.MOVEMENT_SPEED);
            AttributeModifier now = speed.getModifier(SPEED);
            if (now == null || now.amount() != change) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED, change, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
    }

    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.FEET && event.getFrom().getItem() instanceof SkatesItem && !(event.getTo().getItem() instanceof SkatesItem)) {
            event.getEntity().getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED);
        }
    }
}
