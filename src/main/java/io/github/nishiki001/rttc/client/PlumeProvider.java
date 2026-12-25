package io.github.nishiki001.rttc.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** A campfire's smoke, but larger, and in another shade. */
final class PlumeProvider extends CampfireSmokeParticle.SignalProvider {
    private final float size, darkest, lightest;
    private final int shortest, longest;

    private PlumeProvider(SpriteSet sprites, float size, float darkest, float lightest, int shortest, int longest) {
        super(sprites);
        this.size = size;
        this.darkest = darkest;
        this.lightest = lightest;
        this.shortest = shortest;
        this.longest = longest;
    }

    static PlumeProvider steam(SpriteSet sprites) {
        return new PlumeProvider(sprites, 2.2F, 0.88F, 1, 100, 180);
    }

    static PlumeProvider volcano(SpriteSet sprites) {
        return new PlumeProvider(sprites, 8, 0.22F, 0.5F, 260, 400);
    }

    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        RandomSource random = level.random;
        Particle puff = super.createParticle(type, level, x, y, z, xSpeed, ySpeed, zSpeed).scale(this.size * (0.7F + 0.6F * random.nextFloat()));
        float shade = Mth.lerp(random.nextFloat(), this.darkest, this.lightest);
        puff.setColor(shade, shade, shade);
        puff.setLifetime(random.nextIntBetweenInclusive(this.shortest, this.longest));
        return puff;
    }
}
