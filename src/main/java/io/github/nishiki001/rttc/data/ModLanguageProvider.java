package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** en_us. The only source of assets/rttc/lang/en_us.json (no hand-written copy). */
public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, RTTC.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        // ENTRIES
    }
}
