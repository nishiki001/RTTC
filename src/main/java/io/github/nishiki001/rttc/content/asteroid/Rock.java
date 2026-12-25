package io.github.nishiki001.rttc.content.asteroid;

import io.github.nishiki001.rttc.RTTC;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** What kind of asteroid it catches. Each has a loot table for what is in it. */
public enum Rock {
    METAL(60), ICE(40), CRYSTAL(120);

    /** With full power. */
    public final int seconds;
    public final ResourceKey<LootTable> loot;

    Rock(int seconds) {
        this.seconds = seconds;
        this.loot = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("asteroids/" + id()));
    }

    String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Rock of(int number) {
        return values()[Math.floorMod(number, values().length)];
    }
}
