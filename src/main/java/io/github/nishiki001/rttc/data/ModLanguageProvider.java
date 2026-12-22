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
        add("block.rttc.smouldering_log_pile", "Smouldering Log Pile");
        add("block.rttc.charcoal_pile", "Charcoal Pile");
        add("block.rttc.bloomery", "Bloomery");
        add("message.rttc.charcoal_pit.lit", "The charcoal pit is smouldering (%s logs).");
        add("message.rttc.charcoal_pit.gap", "The pile needs cover at %s, %s, %s.");
        add("item.rttc.fire_starter", "Fire Starter");
        add("item.rttc.adobe", "Adobe");
        add("item.rttc.adobe_brick", "Adobe Brick");
        add("block.rttc.adobe_bricks", "Adobe Bricks");
        add("message.rttc.multiblock.missing", "Missing: %s. Green sparkles show where.");
        add("message.rttc.multiblock.count", "%s %s");
        add("message.rttc.multiblock.blocked", "Something is in the way. Smoke shows where.");
        add("message.rttc.multiblock.unloaded", "Part of it is too far away.");
        add("gui.rttc.bloomery.fuel", "Charcoal: %s / %s");
        add("gui.rttc.bloomery.ignite", "Click with a fire starter or flint and steel");
        add("gui.rttc.bloomery.already_lit", "Burning");
        add("gui.rttc.bloomery.no_ore", "Needs raw iron");
        add("gui.rttc.bloomery.no_fuel", "Needs charcoal");
        add("gui.rttc.bloomery.take_ingots", "Take the iron out first");
        add("jei.rttc.multiblock", "Multiblock Structure");
        add("jei.rttc.multiblock.layers", "Layers shown, from the bottom. Click to step through them, drag the structure to turn it.");
        add("jei.rttc.bloomery.lighter", "Click the flame icon with this to light it");
        add("jei.rttc.bloomery.time", "%s s");
    }
}
