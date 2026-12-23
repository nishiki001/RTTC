package io.github.nishiki001.rttc.content.orchard;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.grower.TreeGrower;

/** What grows on trees. The shape of each tree is in worldgen/configured_feature; its wood is vanilla's. */
public enum Fruit {
    APPLE(Blocks.OAK_LOG), LEMON(Blocks.BIRCH_LOG), MANGO(Blocks.JUNGLE_LOG);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final Block log;
    public final TreeGrower grower = new TreeGrower(RTTC.MODID + "_" + this.id, Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id(this.id + "_tree"))), Optional.empty());

    Fruit(Block log) {
        this.log = log;
    }

    public Item item() {
        return switch (this) {
            case APPLE -> Items.APPLE;
            case LEMON -> ModItems.LEMON.get();
            case MANGO -> ModItems.MANGO.get();
        };
    }
}
