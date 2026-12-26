package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModSounds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

/** sounds.json */
public class ModSoundProvider extends SoundDefinitionsProvider {
    public ModSoundProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    public void registerSounds() {
        add(ModSounds.STEAM_WHISTLE, SoundDefinition.definition().subtitle("subtitles.rttc.steam_whistle")
                .with(sound(RTTC.id("steam_whistle")).attenuationDistance(ModSounds.WHISTLE_RANGE)));
        add(ModSounds.CALLIOPE, SoundDefinition.definition().subtitle("subtitles.rttc.calliope").with(sound(RTTC.id("calliope")).attenuationDistance(ModSounds.CALLIOPE_RANGE)));
        add(ModSounds.DIESEL_ENGINE, SoundDefinition.definition().subtitle("subtitles.rttc.diesel_engine").with(sound(RTTC.id("diesel_engine")).attenuationDistance(ModSounds.ENGINE_RANGE)));
        add(ModSounds.FLAPS, SoundDefinition.definition().subtitle("subtitles.rttc.flaps").with(sound(ModSounds.FLAPS.getId())));
        ModSounds.ALARMS.forEach(alarm -> add(alarm, SoundDefinition.definition().subtitle("subtitles.rttc.alarm").with(sound(alarm.getId()).attenuationDistance(ModSounds.ALARM_RANGE))));
        ModSounds.RECORDS.forEach(record -> add(record, SoundDefinition.definition().with(sound(record.getId().withPath(path -> path.replace(".", "/"))).stream())));
    }
}
