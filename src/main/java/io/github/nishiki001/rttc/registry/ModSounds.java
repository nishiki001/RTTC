package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Our own sounds, made by scripts/sound. What they consist of is in ModSoundProvider. */
public final class ModSounds {
    /** In blocks. */
    public static final int WHISTLE_RANGE = 96;
    public static final DeferredHolder<SoundEvent, SoundEvent> STEAM_WHISTLE =
            ModRegistries.SOUND_EVENTS.register("steam_whistle", () -> SoundEvent.createFixedRangeEvent(RTTC.id("steam_whistle"), WHISTLE_RANGE));

    /** In blocks. */
    public static final int CALLIOPE_RANGE = 64;
    public static final DeferredHolder<SoundEvent, SoundEvent> CALLIOPE =
            ModRegistries.SOUND_EVENTS.register("calliope", () -> SoundEvent.createFixedRangeEvent(RTTC.id("calliope"), CALLIOPE_RANGE));

    /** In blocks, and in ticks until it begins again: it fades into itself. */
    public static final int ENGINE_RANGE = 40, ENGINE_LASTS = 40;
    public static final DeferredHolder<SoundEvent, SoundEvent> DIESEL_ENGINE =
            ModRegistries.SOUND_EVENTS.register("diesel_engine", () -> SoundEvent.createFixedRangeEvent(RTTC.id("diesel_engine"), ENGINE_RANGE));

    /** Of a split-flap board. */
    public static final DeferredHolder<SoundEvent, SoundEvent> FLAPS = ModRegistries.SOUND_EVENTS.register("flaps", id -> SoundEvent.createVariableRangeEvent(id));

    /** In blocks. */
    public static final int ALARM_RANGE = 64;
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> ALARMS = Stream.of("alarm_siren", "alarm_klaxon", "alarm_beeper", "alarm_two_tone")
            .map(name -> ModRegistries.SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(RTTC.id(name), ALARM_RANGE))).toList();

    private ModSounds() {}

    /** Tunes on records. */
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> RECORDS = Stream.of("waltz", "last_train", "night_shift", "assembly_line", "deep_shaft", "harvest", "moonlight", "overdrive")
            .map(name -> ModRegistries.SOUND_EVENTS.register("record." + name, id -> SoundEvent.createVariableRangeEvent(id))).toList();

    static void init() {}
}
