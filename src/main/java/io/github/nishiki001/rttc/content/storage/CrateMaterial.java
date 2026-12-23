package io.github.nishiki001.rttc.content.storage;

import net.minecraft.world.level.material.MapColor;

/** What holds the planks of a crate together, from small to big. Each is made from the one before. */
public enum CrateMaterial {
    WOOD("wooden", "Wooden", 32, MapColor.WOOD),
    IRON("iron", "Iron", 128, MapColor.METAL),
    STEEL("steel", "Steel", 512, MapColor.COLOR_GRAY);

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
