package io.github.nishiki001.rttc.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Buzzes about and changes its mind all the time. */
final class BeeParticle extends TextureSheetParticle {
    private static final double SPEED = 0.06;
    private static final int LIFE = 60, TURN = 6;

    private BeeParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.lifetime = LIFE / 2 + this.random.nextInt(LIFE);
        this.quadSize = 0.07F;
        this.friction = 1;
        turn();
    }

    private void turn() {
        this.xd = (this.random.nextDouble() - 0.5) * 2 * SPEED;
        this.yd = (this.random.nextDouble() - 0.5) * SPEED;
        this.zd = (this.random.nextDouble() - 0.5) * 2 * SPEED;
    }

    @Override
    public void tick() {
        if (this.age % TURN == 0) {
            turn();
        }
        super.tick();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public BeeParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            BeeParticle bee = new BeeParticle(level, x, y, z);
            bee.pickSprite(this.sprites);
            return bee;
        }
    }
}
