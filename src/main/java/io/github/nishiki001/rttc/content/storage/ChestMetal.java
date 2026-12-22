package io.github.nishiki001.rttc.content.storage;

import net.minecraft.world.level.material.MapColor;

/** What the metal chests are made of, from small to big. More than 7 rows wouldn't fit the smallest window. */
public enum ChestMetal {
    COPPER("copper", "Copper", 9, 5, MapColor.COLOR_ORANGE),
    IRON("iron", "Iron", 9, 7, MapColor.METAL),
    BRONZE("bronze", "Bronze", 12, 7, MapColor.TERRACOTTA_YELLOW);

    public final String prefix, englishName;
    public final int columns, rows;
    public final MapColor color;

    ChestMetal(String prefix, String englishName, int columns, int rows, MapColor color) {
        this.prefix = prefix;
        this.englishName = englishName;
        this.columns = columns;
        this.rows = rows;
        this.color = color;
    }

    public int size() {
        return this.columns * this.rows;
    }

    /** Of the chest, its menu and its texture. */
    public String id() {
        return this.prefix + "_chest";
    }
}
