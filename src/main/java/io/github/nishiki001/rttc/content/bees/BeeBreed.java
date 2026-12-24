package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Everything that is different between swarms. Nothing about a swarm is hidden: two of the same breed are the same. */
public enum BeeBreed implements StringRepresentable {
    MEADOW(null, null, BeeClimate.MILD, BeeClimate.HOT, BeeHumidity.FRESH),
    FOREST(null, null, BeeClimate.COLD, BeeClimate.MILD, BeeHumidity.DAMP),
    DUNE(null, null, BeeClimate.HOT, BeeClimate.HOT, BeeHumidity.DRY),
    ORCHARD(MEADOW, FOREST, BeeClimate.MILD, BeeClimate.MILD, BeeHumidity.FRESH),
    GOLDEN(MEADOW, DUNE, BeeClimate.MILD, BeeClimate.HOT, BeeHumidity.DRY),
    DUSK(FOREST, DUNE, BeeClimate.COLD, BeeClimate.HOT, BeeHumidity.FRESH),
    ROYAL(ORCHARD, DUSK, BeeClimate.MILD, BeeClimate.MILD, BeeHumidity.DAMP),
    // these are bred and live only in a grand apiary, and their combs have raw materials in them
    SMOKY(FOREST, GOLDEN, BeeClimate.MILD, BeeClimate.HOT, BeeHumidity.DRY),
    RUSTY(DUNE, SMOKY, BeeClimate.HOT, BeeClimate.HOT, BeeHumidity.DAMP),
    VERDIGRIS(ORCHARD, RUSTY, BeeClimate.MILD, BeeClimate.MILD, BeeHumidity.DAMP),
    FROST(FOREST, ROYAL, BeeClimate.COLD, BeeClimate.COLD, BeeHumidity.FRESH),
    EMBER(DUSK, RUSTY, BeeClimate.HOT, BeeClimate.HOT, BeeHumidity.DRY),
    GILDED(ROYAL, RUSTY, BeeClimate.MILD, BeeClimate.HOT, BeeHumidity.FRESH),
    CRYSTAL(FROST, EMBER, BeeClimate.MILD, BeeClimate.MILD, BeeHumidity.DRY),
    FALLOUT(EMBER, GILDED, BeeClimate.HOT, BeeClimate.HOT, BeeHumidity.FRESH),
    VOID(DUSK, CRYSTAL, BeeClimate.COLD, BeeClimate.COLD, BeeHumidity.DAMP);

    public static final List<BeeBreed> WILD = List.of(MEADOW, FOREST, DUNE);
    private static final int FULL_SPEED = 100, HALF_SPEED = 50;

    /** From two swarms that are close together, or null for those from the wild. */
    @Nullable
    public final BeeBreed mother, father;
    /** Where they feel well. */
    public final Set<BeeClimate> climates;
    public final BeeHumidity humidity;
    public final String id = name().toLowerCase(Locale.ROOT);

    BeeBreed(@Nullable BeeBreed mother, @Nullable BeeBreed father, BeeClimate coldest, BeeClimate hottest, BeeHumidity humidity) {
        this.mother = mother;
        this.father = father;
        this.climates = EnumSet.range(coldest, hottest);
        this.humidity = humidity;
    }

    /** What comes out of two neighbours: another swarm of the same breed, a new breed, or null. */
    @Nullable
    public static BeeBreed cross(BeeBreed one, BeeBreed other) {
        if (one == other) {
            return one;
        }
        for (BeeBreed breed : values()) {
            if (breed.mother == one && breed.father == other || breed.mother == other && breed.father == one) {
                return breed;
            }
        }
        return null;
    }

    @Nullable
    public static BeeBreed of(ItemStack stack) {
        return stack.getItem() instanceof SwarmItem swarm ? swarm.breed : null;
    }

    /** Whether only a grand apiary is good enough for them. */
    public boolean isPicky() {
        return ordinal() > ROYAL.ordinal();
    }

    public boolean isAwake(boolean day, boolean rain) {
        return (day || this == DUNE || this == DUSK || this == ROYAL) && (!rain || this == FOREST || this == DUSK || this == ROYAL);
    }

    /** In percent: all in a climate they like, half in the next one, nothing beyond that. */
    public int speedIn(BeeClimate climate, boolean insulated) {
        int steps = this.climates.stream().mapToInt(liked -> Math.abs(liked.ordinal() - climate.ordinal())).min().orElseThrow() - (insulated ? 1 : 0);
        return steps <= 0 ? FULL_SPEED : steps == 1 ? HALF_SPEED : 0;
    }

    public ItemStack combs() {
        int count = this == ORCHARD || this == ROYAL ? 2 : 1;
        return this == MEADOW ? new ItemStack(Items.HONEYCOMB, count) : ModItems.COMBS.get(this).toStack(count);
    }

    /** How much faster than with one kind of flower. */
    public int speed(int kinds) {
        int counted = Math.min(kinds, HiveBlockEntity.MOST_FLOWERS);
        return this == GOLDEN ? 2 * counted : counted;
    }

    public Component title() {
        return Component.translatable("bees.rttc." + this.id);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}
