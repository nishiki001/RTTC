package io.github.nishiki001.rttc.content.bees;

import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** Everything that is different between swarms. Nothing about a swarm is hidden: two of the same breed are the same. */
public enum BeeBreed implements StringRepresentable {
    MEADOW, FOREST, DUNE,
    ORCHARD(MEADOW, FOREST), GOLDEN(MEADOW, DUNE), DUSK(FOREST, DUNE),
    ROYAL(ORCHARD, DUSK);

    public static final List<BeeBreed> WILD = List.of(MEADOW, FOREST, DUNE);
    /** From two swarms that are close together, or null for those from the wild. */
    @Nullable
    public final BeeBreed mother, father;
    public final String id = name().toLowerCase(Locale.ROOT);

    BeeBreed() {
        this(null, null);
    }

    BeeBreed(@Nullable BeeBreed mother, @Nullable BeeBreed father) {
        this.mother = mother;
        this.father = father;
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

    public boolean isAwake(boolean day, boolean rain) {
        return (day || this == DUNE || this == DUSK || this == ROYAL) && (!rain || this == FOREST || this == DUSK || this == ROYAL);
    }

    public int combs() {
        return this == ORCHARD || this == ROYAL ? 2 : 1;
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
