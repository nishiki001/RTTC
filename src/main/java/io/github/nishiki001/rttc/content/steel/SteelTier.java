package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

/** Between iron and diamond: lasts three times as long as iron (750 uses) and digs faster, but only what iron can dig. */
public final class SteelTier {
    public static final Tier STEEL = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 750, 7.0F, 2.5F, 12, () -> Ingredient.of(ModTags.STEEL_INGOTS));

    private SteelTier() {}
}
