package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Where rockets go: no air, no weather apart from the {@link DustStorm}, and everybody is lighter. */
public enum Planet implements StringRepresentable {
    MOON(-0.6, 8, 1, 6000, 400), MARS(-0.4, 4, 0.5, 12_000, 1200), BELT(-0.9, 40, 0.25, 18_000, 1500);

    public final ResourceKey<Level> level;
    /** Off the weight, and blocks one may fall further. */
    public final double gravity, fall;
    /** What is left of the sun for a solar panel. */
    public final double sun;
    /** In ticks: how long a rocket is away without anybody, and how long somebody sits in it one way, after the climb. */
    final int flight, ride;

    Planet(double gravity, double fall, double sun, int flight, int ride) {
        this.level = ResourceKey.create(Registries.DIMENSION, RTTC.id(id()));
        this.gravity = gravity;
        this.fall = fall;
        this.sun = sun;
        this.flight = flight;
        this.ride = ride;
    }

    private String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String getSerializedName() {
        return id();
    }

    /** What others have left there. */
    public ResourceKey<Structure> ruin() {
        return ResourceKey.create(Registries.STRUCTURE, RTTC.id(id() + "_ruin"));
    }

    /** With an article where it has one. */
    public Component title() {
        return Component.translatable("planet.rttc." + id());
    }

    /** All worlds share the weather of the first one, but it never gets here. On Mars, the dust has lightning of its own. */
    public static boolean hasLightning(Level level) {
        Planet planet = of(level);
        return planet == null ? level.isThundering() : planet == MARS && DustStorm.now(level) == 1;
    }

    /** Null at home. */
    @Nullable
    public static Planet of(Level level) {
        for (Planet planet : values()) {
            if (planet.level == level.dimension()) {
                return planet;
            }
        }
        return null;
    }
}
