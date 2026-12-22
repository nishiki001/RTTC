package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.farming.Trees;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Cuts down the whole tree above the log that it cuts, unless you sneak. Also hurts. */
public class ChainsawItem extends ElectricToolItem {
    private static final ItemAttributeModifiers CUTS = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();

    private boolean felling; // breaking the rest of the tree comes back here for every log

    public ChainsawItem(Properties properties) {
        super(new Tool(List.of(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, SPEED), Tool.Rule.overrideSpeed(BlockTags.LEAVES, SPEED)), 1, 0), properties);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        super.mineBlock(stack, level, state, pos, miner);
        if (miner instanceof ServerPlayer player && !this.felling && !player.isShiftKeyDown() && state.is(BlockTags.LOGS)) {
            this.felling = true;
            try {
                fell(stack, player, Trees.find(player.serverLevel(), pos));
            } finally {
                this.felling = false;
            }
        }
        return true;
    }

    /** As if the player broke every log, so that whatever protects an area can say no. The leaves fall by themselves. */
    private void fell(ItemStack stack, ServerPlayer player, LongList tree) {
        for (int i = 1; i < tree.size() && works(stack); i++) {
            BlockPos part = BlockPos.of(tree.getLong(i));
            if (!player.level().getBlockState(part).is(BlockTags.LOGS)) {
                return; // the logs come first
            }
            player.gameMode.destroyBlock(part);
        }
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return works(stack) ? CUTS : ItemAttributeModifiers.EMPTY;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.hasInfiniteMaterials()) {
            pay(stack);
        }
        return true;
    }
}
