package io.github.nishiki001.rttc.content.worldgen;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** What others have left behind: a jigsaw structure with one piece, picked from a pool. */
public final class Ruins {
    public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/ruin"));

    /** Of the bunker, which is a structure of its own: rarer, and underground. */
    public static final ResourceKey<LootTable> BUNKER_LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/bunker"));

    /** Of what stands on the moon. */
    public static final ResourceKey<LootTable> MOON_LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/moon_ruin"));

    /** Of what lies on Mars. */
    public static final ResourceKey<LootTable> MARS_LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/mars_ruin"));

    /** Of what drifts between the asteroids. */
    public static final ResourceKey<LootTable> BELT_LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("chests/belt_ruin"));

    private Ruins() {}
}
