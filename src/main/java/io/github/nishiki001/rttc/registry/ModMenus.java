package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.bronze.CrucibleMenu;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Menu types. Their screens are registered in the client entry point. */
public final class ModMenus {
    public static final DeferredHolder<MenuType<?>, MenuType<BloomeryMenu>> BLOOMERY =
            ModRegistries.MENU_TYPES.register("bloomery", () -> new MenuType<>(BloomeryMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> CRUCIBLE =
            ModRegistries.MENU_TYPES.register("crucible", () -> new MenuType<>(CrucibleMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {}

    static void init() {}
}
