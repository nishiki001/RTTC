package io.github.nishiki001.rttc.content.stoneage;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

/**
 * Flint: RTTC's first tool tier, replacing wood. Same harvest level as wood (mines stone and coal), a bit tougher
 * (96 uses vs 59) and a touch faster; repaired with flint.
 */
public final class FlintTier {
    public static final Tier FLINT = new SimpleTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 96, 2.5F, 0.5F, 12,
            () -> Ingredient.of(Items.FLINT));

    private FlintTier() {}
}
