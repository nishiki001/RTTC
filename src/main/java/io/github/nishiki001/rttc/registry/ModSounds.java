package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Our own sounds, made by scripts/sound. What they consist of is in ModSoundProvider. */
public final class ModSounds {
    /** In blocks. */
    public static final int WHISTLE_RANGE = 96;
    public static final DeferredHolder<SoundEvent, SoundEvent> STEAM_WHISTLE =
            ModRegistries.SOUND_EVENTS.register("steam_whistle", () -> SoundEvent.createFixedRangeEvent(RTTC.id("steam_whistle"), WHISTLE_RANGE));

    private ModSounds() {}

    static void init() {}
}
