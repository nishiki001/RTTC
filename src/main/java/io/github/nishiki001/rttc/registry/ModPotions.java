package io.github.nishiki001.rttc.registry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Out of an awkward potion, as all of vanilla's. The Brewing Vat knows them by itself. */
public final class ModPotions {
    private static final int MINUTE = 20 * 60;

    public static final DeferredHolder<Potion, Potion> HASTE = haste("haste", 3 * MINUTE, 0);
    public static final DeferredHolder<Potion, Potion> LONG_HASTE = haste("long_haste", 8 * MINUTE, 0);
    public static final DeferredHolder<Potion, Potion> STRONG_HASTE = haste("strong_haste", 3 * MINUTE / 2, 1);

    private ModPotions() {}

    private static DeferredHolder<Potion, Potion> haste(String id, int ticks, int amplifier) {
        return ModRegistries.POTIONS.register(id, () -> new Potion("rttc.haste", new MobEffectInstance(MobEffects.DIG_SPEED, ticks, amplifier)));
    }

    static void init() {}

    public static void brewing(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder brewing = event.getBuilder();
        brewing.addMix(Potions.AWKWARD, ModItems.GLOWCAP.get(), HASTE);
        brewing.addMix(HASTE, Items.REDSTONE, LONG_HASTE);
        brewing.addMix(HASTE, Items.GLOWSTONE_DUST, STRONG_HASTE);
    }
}
