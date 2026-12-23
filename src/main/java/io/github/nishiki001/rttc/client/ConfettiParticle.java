package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** A bit of paper: flies fast at first, then sways down and lies on the floor for a while. */
final class ConfettiParticle extends TextureSheetParticle {
    private static final int[] COLOURS = {0xE8403A, 0xF2C230, 0x58C040, 0x3C8CE8, 0xE05CC0, 0xF08030, 0x40D0D0, 0xF4F4F4};
    private static final int LIFE = 100, MANY = 40;
    /** For each block a tick of its speed, and how far apart they fly for it. */
    private static final double MORE = 60, SPREAD = 0.28;

    private final float sway = this.random.nextFloat() * Mth.TWO_PI;
    private final float spin = (this.random.nextFloat() - 0.5F) * 0.6F;

    private ConfettiParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        super(level, x, y, z);
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.lifetime = LIFE + this.random.nextInt(LIFE);
        this.quadSize = 0.05F + this.random.nextFloat() * 0.03F;
        this.gravity = 0.18F;
        this.friction = 0.88F;
        this.roll = this.oRoll = this.random.nextFloat() * Mth.TWO_PI;
        int colour = COLOURS[this.random.nextInt(COLOURS.length)];
        setColor((colour >> 16 & 255) / 255F, (colour >> 8 & 255) / 255F, (colour & 255) / 255F);
    }

    /** The payload's two places are where it starts, and where that would be after one tick. */
    static void burst(FlashPayload flash) {
        ClientLevel level = Minecraft.getInstance().level;
        RandomSource random = level.random;
        Vec3 from = new Vec3(flash.from()), speed = new Vec3(flash.to()).subtract(from);
        double fast = speed.length();
        for (int i = (int) (MANY + MORE * fast); i > 0; i--) {
            Vec3 own = speed.scale(0.4 + 0.8 * random.nextDouble()).add(new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(SPREAD * fast));
            level.addParticle(ModParticles.CONFETTI.get(), from.x, from.y, from.z, own.x, own.y, own.z);
        }
    }

    @Override
    public void tick() {
        this.oRoll = this.roll;
        if (!this.onGround) {
            this.roll += this.spin;
            this.xd += Mth.sin(this.sway + this.age * 0.2F) * 0.003;
            this.zd += Mth.cos(this.sway + this.age * 0.17F) * 0.003;
        }
        super.tick();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public ConfettiParticle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            ConfettiParticle paper = new ConfettiParticle(level, x, y, z, dx, dy, dz);
            paper.pickSprite(this.sprites);
            return paper;
        }
    }
}
