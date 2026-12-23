package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What turns in a steam turbine. A better one makes more of the same steam. */
public enum TurbineRotor implements StringRepresentable {
    NONE(0), BRONZE(96_000), STEEL(110_000), TITANIUM(122_000);

    public final int watts;

    TurbineRotor(int watts) {
        this.watts = watts;
    }

    public Item item() {
        return switch (this) {
            case NONE -> Items.AIR;
            case BRONZE -> ModItems.BRONZE_ROTOR.get();
            case STEEL -> ModItems.STEEL_ROTOR.get();
            case TITANIUM -> ModItems.TITANIUM_ROTOR.get();
        };
    }

    /** NONE for everything that isn't one. */
    static TurbineRotor of(ItemStack stack) {
        for (TurbineRotor rotor : values()) {
            if (rotor != NONE && stack.is(rotor.item())) {
                return rotor;
            }
        }
        return NONE;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
