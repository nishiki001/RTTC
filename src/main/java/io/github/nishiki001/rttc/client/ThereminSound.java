package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.music.ThereminBlock;
import io.github.nishiki001.rttc.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** The tone of one theremin, as long as it is on and near. It glides from note to note. */
final class ThereminSound extends AbstractTickableSoundInstance {
    private static final double FAR = 32;
    private static final float GLIDE = 0.4F, LOUDEST = 0.7F;
    private static final int SHOWS = 6;
    private static final Map<BlockPos, ThereminSound> PLAYING = new HashMap<>();
    private static int clock;

    private final ClientLevel level;
    private final BlockPos pos;
    private final int started = clock;
    private float note;
    private int age;

    private ThereminSound(ClientLevel level, BlockPos pos) {
        super(ModSounds.THEREMIN.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.level = level;
        this.pos = pos;
        this.looping = true;
        this.volume = 0;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
    }

    static void onTick(ClientTickEvent.Post event) {
        if (PLAYING.isEmpty() && ThereminBlock.SEEN.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        clock++;
        PLAYING.values().removeIf(sound -> sound.isStopped() || clock - sound.started > SHOWS && !minecraft.getSoundManager().isActive(sound));
        if (minecraft.level != null) {
            for (BlockPos pos : ThereminBlock.SEEN) {
                if (!PLAYING.containsKey(pos)) {
                    ThereminSound sound = new ThereminSound(minecraft.level, pos);
                    PLAYING.put(pos, sound);
                    minecraft.getSoundManager().play(sound);
                }
            }
        }
        ThereminBlock.SEEN.clear();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        BlockState state = this.level.getBlockState(this.pos);
        if (minecraft.level != this.level || minecraft.player == null || !(state.getBlock() instanceof ThereminBlock) || !state.getValue(ThereminBlock.ON)
                || !minecraft.player.position().closerThan(Vec3.atCenterOf(this.pos), FAR)) {
            stop();
            return;
        }
        this.age++;
        LivingEntity player = ThereminBlock.player(this.level, this.pos);
        float loud = player == null ? 0 : ThereminBlock.loudness(player, Vec3.atCenterOf(this.pos)) * LOUDEST;
        if (player != null) {
            float wanted = ThereminBlock.note(player);
            this.note = this.volume < 0.02F ? wanted : Mth.lerp(GLIDE, this.note, wanted);
            this.pitch = ThereminBlock.pitch(this.note);
        }
        this.volume = Mth.lerp(GLIDE, this.volume, loud);
        if (loud > 0.05F && this.age % SHOWS == 0) {
            this.level.addParticle(ParticleTypes.NOTE, this.x, this.y + 0.6, this.z, (this.note + 12) / 24, 0, 0); // the first number is its colour
        }
    }
}
