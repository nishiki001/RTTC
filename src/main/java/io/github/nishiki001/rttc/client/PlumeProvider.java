package io.github.nishiki001.rttc.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Steam: a campfire's smoke, but larger and white. */
final class PlumeProvider extends CampfireSmokeParticle.SignalProvider {
    private static final float SIZE = 2.2F, DARKEST = 0.88F;
    private static final int SHORTEST = 100, LONGEST = 180;

    PlumeProvider(SpriteSet sprites) {
        super(sprites);
    }

    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        RandomSource random = level.random;
        Particle puff = super.createParticle(type, level, x, y, z, xSpeed, ySpeed, zSpeed).scale(SIZE * (0.7F + 0.6F * random.nextFloat()));
        float shade = Mth.lerp(random.nextFloat(), DARKEST, 1);
        puff.setColor(shade, shade, shade);
        puff.setLifetime(random.nextIntBetweenInclusive(SHORTEST, LONGEST));
        return puff;
    }
}
