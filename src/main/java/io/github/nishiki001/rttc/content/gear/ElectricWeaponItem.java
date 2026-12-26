package io.github.nishiki001.rttc.content.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/** An electric tool that also hurts, and no more than a hand when it is empty. */
public class ElectricWeaponItem extends ElectricToolItem {
    /** Together with that of the hand. A sword of netherite has 8. */
    public static final int SWORD_DAMAGE = 10;

    private final ItemAttributeModifiers attributes;

    /** damage is what it adds to that of the hand. */
    protected ElectricWeaponItem(Tool tool, ToolTier tier, int damage, Properties properties) {
        super(tool, tier, properties);
        this.attributes = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }

    /** Sweeps like every sword. */
    public static ElectricWeaponItem sword(Properties properties) {
        return new ElectricWeaponItem(SwordItem.createToolProperties(), ToolTier.STEEL, SWORD_DAMAGE - 1, properties) {
            @Override
            public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
                return ItemAbilities.DEFAULT_SWORD_ACTIONS.contains(ability) && works(stack);
            }

            @Override
            public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
                return !player.isCreative();
            }
        };
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return works(stack) ? this.attributes : ItemAttributeModifiers.EMPTY;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.hasInfiniteMaterials()) {
            pay(stack);
        }
        return true;
    }
}
