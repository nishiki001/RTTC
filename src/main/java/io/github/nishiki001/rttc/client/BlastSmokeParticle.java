package io.github.nishiki001.rttc.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Keeps its speed until it has risen high enough, then hangs there and fades. */
final class BlastSmokeParticle extends TextureSheetParticle {
    private static final int LIFE = 200, FADE = 60, RISE = 90, BURN = 70;

    private BlastSmokeParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        super(level, x, y, z);
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.friction = 1;
        this.hasPhysics = false;
        this.lifetime = LIFE - this.random.nextInt(FADE);
        this.quadSize = 2.5F + 2 * this.random.nextFloat();
        this.roll = this.oRoll = Mth.HALF_PI * this.random.nextInt(4);
        color();
    }

    private void color() {
        float heat = Math.max(0, 1 - this.age / (float) BURN), grey = 0.25F + 0.1F * (this.quadSize - 2.5F);
        setColor(Mth.lerp(heat, grey, 1), Mth.lerp(heat, grey, 0.75F), Mth.lerp(heat * heat, grey, 0.3F));
        setAlpha(Math.min(1, (this.lifetime - this.age) / (float) FADE));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age > RISE) {
            this.friction = 0.93F;
        }
        color();
    }

    @Override
    protected int getLightColor(float partialTick) {
        return this.age < BURN ? 0xF000F0 : super.getLightColor(partialTick);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public BlastSmokeParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            BlastSmokeParticle particle = new BlastSmokeParticle(level, x, y, z, dx, dy, dz);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
