package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.bronze.CrucibleMenu;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.MetalChestMenu;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Menu types. Their screens are registered in the client entry point. */
public final class ModMenus {
    public static final DeferredHolder<MenuType<?>, MenuType<BloomeryMenu>> BLOOMERY =
            ModRegistries.MENU_TYPES.register("bloomery", () -> new MenuType<>(BloomeryMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> CRUCIBLE =
            ModRegistries.MENU_TYPES.register("crucible", () -> new MenuType<>(CrucibleMenu::new, FeatureFlags.VANILLA_SET));

    public static final Map<ChestMetal, DeferredHolder<MenuType<?>, MenuType<MetalChestMenu>>> METAL_CHESTS = metalChests();

    private static Map<ChestMetal, DeferredHolder<MenuType<?>, MenuType<MetalChestMenu>>> metalChests() {
        Map<ChestMetal, DeferredHolder<MenuType<?>, MenuType<MetalChestMenu>>> menus = new EnumMap<>(ChestMetal.class);
        for (ChestMetal metal : ChestMetal.values()) {
            menus.put(metal, ModRegistries.MENU_TYPES.register(metal.id(),
                    () -> new MenuType<>((id, inventory) -> new MetalChestMenu(metal, id, inventory), FeatureFlags.VANILLA_SET)));
        }
        return menus;
    }

    private ModMenus() {}

    static void init() {}
}
