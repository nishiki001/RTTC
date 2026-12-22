package io.github.nishiki001.rttc.content.fluid;

import net.minecraft.world.level.material.MapColor;

/** What tanks are made of, from small to big. Each is made from the one before. */
public enum TankMaterial {
    GLASS("glass", "Glass", 16, MapColor.NONE),
    COPPER("copper", "Copper", 32, MapColor.COLOR_ORANGE),
    IRON("iron", "Iron", 64, MapColor.METAL),
    BRONZE("bronze", "Bronze", 128, MapColor.TERRACOTTA_YELLOW),
    DIAMOND("diamond", "Diamond", 256, MapColor.DIAMOND);

    public final String prefix, englishName;
    public final int buckets;
    public final MapColor color;

    TankMaterial(String prefix, String englishName, int buckets, MapColor color) {
        this.prefix = prefix;
        this.englishName = englishName;
        this.buckets = buckets;
        this.color = color;
    }
}
