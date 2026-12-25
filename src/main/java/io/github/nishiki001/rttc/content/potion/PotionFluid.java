package io.github.nishiki001.rttc.content.potion;

import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/** A potion in a tank or a pipe: one fluid that carries what a bottle carries. */
public final class PotionFluid {
    /** In mB, as for other mods' bottles of water and honey. */
    public static final int BOTTLE = FluidType.BUCKET_VOLUME / 4;

    private PotionFluid() {}

    public static FluidStack of(PotionContents contents, int amount) {
        FluidStack fluid = new FluidStack(ModFluids.POTION, amount);
        fluid.set(DataComponents.POTION_CONTENTS, contents);
        return fluid;
    }

    public static PotionContents contents(FluidStack fluid) {
        return fluid.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    /** With its strength, which a bottle only says in its tooltip. */
    public static Component name(PotionContents contents) {
        MutableComponent name = Component.translatable(Potion.getName(contents.potion(), "item.minecraft.potion.effect."));
        int strength = strength(contents);
        return strength == 0 ? name : name.append(" ").append(Component.translatable("potion.potency." + strength));
    }

    private static int strength(PotionContents contents) {
        for (MobEffectInstance effect : contents.getAllEffects()) {
            return effect.getAmplifier();
        }
        return 0;
    }

    /** How long it works after a bottle, in ticks. 0 if it does everything at once, or nothing. */
    static int lasts(PotionContents contents) {
        int longest = 0;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (!effect.getEffect().value().isInstantenous()) {
                longest = Math.max(longest, effect.isInfiniteDuration() ? Integer.MAX_VALUE : effect.getDuration());
            }
        }
        return longest;
    }
}
