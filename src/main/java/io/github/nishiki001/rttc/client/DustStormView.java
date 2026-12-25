package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.moon.DustStorm;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/** What one sees and hears of a {@link DustStorm}: rust-coloured fog, dust that flies past, and the wind. */
final class DustStormView {
    private static final Vector3f DUST = new Vector3f(0.71F, 0.44F, 0.27F);
    /** How far one sees at its height, in blocks. */
    private static final float NEAR = 2, FAR = 44;
    private static final int GRAINS = 14, AROUND = 14, LIFE = 26;
    private static final double SPEED = 0.9;
    private static final float LOUDEST = 0.45F, INDOORS = 0.3F;
    @Nullable
    private static Howl howl;

    private DustStormView() {}

    static float strength(@Nullable Level level) {
        return level == null ? 0 : (float) DustStorm.now(level);
    }

    /** What the sun leaves of its colour, for the sky as well. */
    static Vec3 colour(ClientLevel level, float partialTick) {
        double day = Math.clamp(Mth.cos(level.getTimeOfDay(partialTick) * Mth.TWO_PI) * 2 + 0.5, 0.06, 1);
        return new Vec3(DUST.x * day, DUST.y * day, DUST.z * day);
    }

    static void onFog(ViewportEvent.RenderFog event) {
        float strength = event.getType() == FogType.NONE ? strength(Minecraft.getInstance().level) : 0;
        if (strength > 0) {
            event.setNearPlaneDistance(Mth.lerp(strength, event.getNearPlaneDistance(), NEAR));
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), Mth.lerp(strength, event.getFarPlaneDistance(), FAR)));
            event.setCanceled(true); // only then it counts
        }
    }

    static void onFogColour(ViewportEvent.ComputeFogColor event) {
        ClientLevel level = Minecraft.getInstance().level;
        float strength = event.getCamera().getFluidInCamera() == FogType.NONE ? strength(level) : 0;
        if (strength > 0) {
            Vec3 dust = colour(level, (float) event.getPartialTick());
            event.setRed(Mth.lerp(strength, event.getRed(), (float) dust.x));
            event.setGreen(Mth.lerp(strength, event.getGreen(), (float) dust.y));
            event.setBlue(Mth.lerp(strength, event.getBlue(), (float) dust.z));
        }
    }

    static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        float strength = strength(minecraft.level);
        if (strength <= 0 || minecraft.isPaused()) {
            return;
        }
        if (howl == null || howl.isStopped() || !minecraft.getSoundManager().isActive(howl)) {
            howl = new Howl(minecraft.level);
            minecraft.getSoundManager().play(howl);
        }
        Vec3 eye = minecraft.gameRenderer.getMainCamera().getPosition();
        RandomSource random = minecraft.level.random;
        for (int i = 0; i < GRAINS * strength; i++) {
            double x = eye.x + (random.nextDouble() * 2 - 1.5) * AROUND, y = eye.y + (random.nextDouble() - 0.4) * AROUND, z = eye.z + (random.nextDouble() * 2 - 1) * AROUND;
            if (y > minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z))) {
                Particle grain = minecraft.particleEngine.createParticle(new DustParticleOptions(DUST, 1 + random.nextFloat()), x, y, z, 0, 0, 0);
                if (grain != null) {
                    grain.setParticleSpeed(SPEED * (0.7 + 0.6 * random.nextDouble()), (random.nextDouble() - 0.5) * 0.08, (random.nextDouble() - 0.5) * 0.2);
                    grain.setLifetime(LIFE);
                }
            }
        }
    }

    /** All around, and softer under a roof. */
    private static final class Howl extends AbstractTickableSoundInstance {
        private static final float CHANGE = 0.05F;
        private final ClientLevel level;

        Howl(ClientLevel level) {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            this.level = level;
            this.looping = true;
            this.relative = true;
            this.volume = 0;
            this.pitch = 0.6F;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Minecraft minecraft = Minecraft.getInstance();
            float strength = strength(this.level);
            if (minecraft.level != this.level || minecraft.player == null || strength <= 0) {
                stop();
                return;
            }
            boolean outside = this.level.canSeeSky(BlockPos.containing(minecraft.player.getEyePosition()));
            this.volume = Mth.lerp(CHANGE, this.volume, strength * LOUDEST * (outside ? 1 : INDOORS));
        }
    }
}
