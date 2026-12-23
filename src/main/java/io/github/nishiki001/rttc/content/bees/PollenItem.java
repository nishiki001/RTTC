package io.github.nishiki001.rttc.content.bees;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;

/** Bone meal for 3 × 3 plants at once. */
public class PollenItem extends Item {
    private static final int PARTICLES = 15;

    public PollenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos middle = context.getClickedPos();
        boolean any = false;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) {
            boolean grew = BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, pos, context.getPlayer());
            any |= grew;
            if (grew && level instanceof ServerLevel) {
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos.immutable(), PARTICLES);
            }
        }
        if (!any) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
