package io.github.nishiki001.rttc.content.orchard;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.grower.TreeGrower;

/** What grows on trees. The shape of each tree is in worldgen/configured_feature; only the walnut has a wood of our own. */
public enum Fruit {
    APPLE(() -> Blocks.OAK_LOG), LEMON(() -> Blocks.BIRCH_LOG), MANGO(() -> Blocks.JUNGLE_LOG), WALNUT(() -> ModBlocks.TIMBER.get(Timber.WALNUT).log().get());

    public final String id = name().toLowerCase(Locale.ROOT);
    public final Supplier<Block> log;
    public final TreeGrower grower = new TreeGrower(RTTC.MODID + "_" + this.id, Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id(this.id + "_tree"))), Optional.empty());

    Fruit(Supplier<Block> log) {
        this.log = log;
    }

    public Item item() {
        return switch (this) {
            case APPLE -> Items.APPLE;
            case LEMON -> ModItems.LEMON.get();
            case MANGO -> ModItems.MANGO.get();
            case WALNUT -> ModItems.WALNUT.get();
        };
    }
}
