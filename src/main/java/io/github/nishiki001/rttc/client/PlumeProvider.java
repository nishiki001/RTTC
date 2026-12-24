package io.github.nishiki001.rttc.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A campfire's smoke, but white, larger, and gone sooner. */
final class PlumeProvider extends CampfireSmokeParticle.SignalProvider {
    private static final int SHORTEST = 100, LONGEST = 180;
    private static final float SIZE = 2.2F;

    PlumeProvider(SpriteSet sprites) {
        super(sprites);
    }

    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        RandomSource random = level.random;
        Particle puff = super.createParticle(type, level, x, y, z, xSpeed, ySpeed, zSpeed).scale(SIZE * (0.7F + 0.6F * random.nextFloat()));
        float white = 0.88F + 0.12F * random.nextFloat();
        puff.setColor(white, white, white);
        puff.setLifetime(random.nextIntBetweenInclusive(SHORTEST, LONGEST));
        return puff;
    }
}
