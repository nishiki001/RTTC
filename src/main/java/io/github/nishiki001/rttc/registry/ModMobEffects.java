package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMobEffects {
    public static final DeferredHolder<MobEffect, MobEffect> MOON_GRAVITY = ModRegistries.MOB_EFFECTS.register("moon_gravity", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xDEDACA) {}
            .addAttributeModifier(Attributes.GRAVITY, RTTC.id("moon_field"), Planet.MOON.gravity, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, RTTC.id("moon_field"), Planet.MOON.fall, AttributeModifier.Operation.ADD_VALUE));

    /** Does nothing by itself: how long it lasts is how hot somebody is. */
    public static final DeferredHolder<MobEffect, MobEffect> SAUNA_HEAT = ModRegistries.MOB_EFFECTS.register("sauna_heat", () -> new MobEffect(MobEffectCategory.NEUTRAL, 0xDE5428) {});

    private ModMobEffects() {}

    /** Loads this class so its entries are added before the registers are attached to the bus. */
    static void init() {}
}
