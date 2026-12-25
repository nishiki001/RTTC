package io.github.nishiki001.rttc.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModParticles {
    /** A huge puff that starts as fire and turns to smoke. Also shown with few particles in the settings. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLAST_SMOKE =
            ModRegistries.PARTICLE_TYPES.register("blast_smoke", () -> new SimpleParticleType(true));

    /** Around hives and wild nests. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BEE = ModRegistries.PARTICLE_TYPES.register("bee", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CONFETTI = ModRegistries.PARTICLE_TYPES.register("confetti", () -> new SimpleParticleType(false));

    private ModParticles() {}

    /** Over a cooling tower, seen from far away. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PLUME = ModRegistries.PARTICLE_TYPES.register("plume", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VOLCANO_SMOKE = ModRegistries.PARTICLE_TYPES.register("volcano_smoke", () -> new SimpleParticleType(true));

    static void init() {}
}
