package io.github.nishiki001.rttc.content.storage;

import net.minecraft.world.level.material.MapColor;

/** What holds the planks of a crate together, from small to big. Each is made from the one before. */
public enum CrateMaterial {
    WOOD("wooden", "Wooden", 32, MapColor.WOOD),
    COPPER("copper", "Copper", 64, MapColor.COLOR_ORANGE),
    IRON("iron", "Iron", 128, MapColor.METAL),
    BRONZE("bronze", "Bronze", 256, MapColor.TERRACOTTA_YELLOW),
    STEEL("steel", "Steel", 512, MapColor.COLOR_GRAY),
    DIAMOND("diamond", "Diamond", 2048, MapColor.DIAMOND);

    public final String prefix, englishName;
    public final int stacks;
    public final MapColor color;

    CrateMaterial(String prefix, String englishName, int stacks, MapColor color) {
        this.prefix = prefix;
        this.englishName = englishName;
        this.stacks = stacks;
        this.color = color;
    }
}
