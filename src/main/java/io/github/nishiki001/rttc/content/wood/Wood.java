package io.github.nishiki001.rttc.content.wood;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Locale;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Every kind of planks that {@link TwoWoodsBlock parquet} can be made of. */
public enum Wood implements StringRepresentable {
    OAK(() -> Blocks.OAK_PLANKS), SPRUCE(() -> Blocks.SPRUCE_PLANKS), BIRCH(() -> Blocks.BIRCH_PLANKS), JUNGLE(() -> Blocks.JUNGLE_PLANKS), ACACIA(() -> Blocks.ACACIA_PLANKS),
    DARK_OAK(() -> Blocks.DARK_OAK_PLANKS), MANGROVE(() -> Blocks.MANGROVE_PLANKS), CHERRY(() -> Blocks.CHERRY_PLANKS), BAMBOO(() -> Blocks.BAMBOO_PLANKS),
    CRIMSON(() -> Blocks.CRIMSON_PLANKS), WARPED(() -> Blocks.WARPED_PLANKS), WALNUT(ModBlocks.TIMBER.get(Timber.WALNUT).planks()), MAPLE(ModBlocks.TIMBER.get(Timber.MAPLE).planks()),
    TREATED(ModBlocks.TREATED_PLANKS);

    private final Supplier<? extends Block> planks;

    Wood(Supplier<? extends Block> planks) {
        this.planks = planks;
    }

    public Block planks() {
        return this.planks.get();
    }

    /** For the models. */
    public ResourceLocation texture() {
        String path = "block/" + getSerializedName() + "_planks";
        return ordinal() < WALNUT.ordinal() ? ResourceLocation.withDefaultNamespace(path) : RTTC.id(path);
    }

    /** What these planks are, or null if they are none of these. */
    @Nullable
    public static Wood of(ItemStack stack) {
        for (Wood wood : values()) {
            if (stack.is(wood.planks().asItem())) {
                return wood;
            }
        }
        return null;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
