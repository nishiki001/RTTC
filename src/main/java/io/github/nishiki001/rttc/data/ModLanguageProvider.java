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
        add("itemGroup.rttc", "RTTC");
        add("generator.rttc.classic", "Classic");
        add("item.rttc.flint_pickaxe", "Flint Pickaxe");
        add("item.rttc.flint_axe", "Flint Axe");
        add("item.rttc.flint_shovel", "Flint Shovel");
        add("item.rttc.flint_hoe", "Flint Hoe");
        add("item.rttc.flint_sword", "Flint Sword");
        add("block.rttc.work_stump", "Work Stump");
        add("block.rttc.smouldering_log_pile", "Smouldering Log Pile");
        add("block.rttc.charcoal_pile", "Charcoal Pile");
        add("block.rttc.bloomery", "Bloomery");
        add("message.rttc.charcoal_pit.lit", "The charcoal pit is smouldering (%s logs).");
        add("message.rttc.charcoal_pit.gap", "The pile needs cover at %s, %s, %s.");
        add("message.rttc.charcoal_pit.too_big", "Too many logs for one pit (max %s).");
        add("message.rttc.bloomery.full", "The bloomery is full.");
        add("message.rttc.bloomery.already_lit", "The bloomery is already burning.");
        add("message.rttc.bloomery.no_ore", "Put raw iron or iron ore in first.");
        add("message.rttc.bloomery.need_fuel", "Needs as much fuel as ore (%s ore, %s fuel).");
        add("message.rttc.bloomery.take_ingots", "Take the iron out first.");
        add("message.rttc.bloomery.status", "Ore %s · fuel %s · iron %s");
        add("message.rttc.bloomery.status_lit", "Burning · ore %s · fuel %s · iron %s");
    }
}
