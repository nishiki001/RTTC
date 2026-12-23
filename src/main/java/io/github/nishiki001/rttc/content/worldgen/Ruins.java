package io.github.nishiki001.rttc.content.worldgen;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** What others have left behind: a jigsaw structure with one piece, picked from a pool. */
public final class Ruins {
    public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/ruin"));

    private Ruins() {}
}
