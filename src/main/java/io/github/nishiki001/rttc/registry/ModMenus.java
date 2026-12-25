package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.arcade.ArcadeMenu;
import io.github.nishiki001.rttc.content.bees.HiveMenu;
import io.github.nishiki001.rttc.content.bees.HiveTier;
import io.github.nishiki001.rttc.content.bronze.CrucibleMenu;
import io.github.nishiki001.rttc.content.cultivator.CultivatorMenu;
import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.door.KeypadMenu;
import io.github.nishiki001.rttc.content.electric.AccumulatorMenu;
import io.github.nishiki001.rttc.content.gear.BackpackMenu;
import io.github.nishiki001.rttc.content.logic.StepControllerMenu;
import io.github.nishiki001.rttc.content.music.SequencerMenu;
import io.github.nishiki001.rttc.content.nuclear.ReactorMenu;
import io.github.nishiki001.rttc.content.pipe.SortingPipeMenu;
import io.github.nishiki001.rttc.content.rail.MapMenu;
import io.github.nishiki001.rttc.content.rail.ScheduleMenu;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceMenu;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.MetalChestMenu;
import io.github.nishiki001.rttc.content.wood.WoodworkingMenu;
import io.github.nishiki001.rttc.content.workbench.WorkbenchMenu;
import io.github.nishiki001.rttc.electric.ElectricMenu;
import io.github.nishiki001.rttc.machine.PanelMenu;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Menu types. Their screens are registered in the client entry point. */
public final class ModMenus {
    public static final DeferredHolder<MenuType<?>, MenuType<BloomeryMenu>> BLOOMERY =
            ModRegistries.MENU_TYPES.register("bloomery", () -> new MenuType<>((id, inventory) -> new BloomeryMenu(ModMenus.BLOOMERY.get(), id, inventory), FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<BloomeryMenu>> STEAM_BLOOMERY = ModRegistries.MENU_TYPES.register("steam_bloomery",
            () -> new MenuType<>((id, inventory) -> new BloomeryMenu(ModMenus.STEAM_BLOOMERY.get(), id, inventory), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> CRUCIBLE =
            ModRegistries.MENU_TYPES.register("crucible", () -> new MenuType<>((id, inventory) -> new CrucibleMenu(ModMenus.CRUCIBLE.get(), id, inventory), FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> STEAM_CRUCIBLE = ModRegistries.MENU_TYPES.register("steam_crucible",
            () -> new MenuType<>((id, inventory) -> new CrucibleMenu(ModMenus.STEAM_CRUCIBLE.get(), id, inventory), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<BlastFurnaceMenu>> BLAST_FURNACE =
            ModRegistries.MENU_TYPES.register("blast_furnace", () -> new MenuType<>(BlastFurnaceMenu::new, FeatureFlags.VANILLA_SET));

    /** Of every simple machine. */
    public static final DeferredHolder<MenuType<?>, MenuType<PanelMenu>> PANEL = ModRegistries.MENU_TYPES.register("panel", () -> IMenuTypeExtension.create(PanelMenu::new));

    /** Of every electric machine with one input and one output. */
    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMenu>> ELECTRIC_MACHINE =
            ModRegistries.MENU_TYPES.register("electric_machine", () -> IMenuTypeExtension.create(ElectricMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AccumulatorMenu>> ACCUMULATOR =
            ModRegistries.MENU_TYPES.register("accumulator", () -> new MenuType<>(AccumulatorMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<WorkbenchMenu>> WORKBENCH =
            ModRegistries.MENU_TYPES.register("automatic_workbench", () -> new MenuType<>(WorkbenchMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<WoodworkingMenu>> WOODWORKING_BENCH =
            ModRegistries.MENU_TYPES.register("woodworking_bench", () -> new MenuType<>(WoodworkingMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<MapMenu>> RAIL_MAP = ModRegistries.MENU_TYPES.register("rail_map", () -> new MenuType<>(MapMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<DeskMenu>> STORE_DESK = desk("store_desk"), QUANTUM_STORAGE = desk("quantum_storage");
    public static final DeferredHolder<MenuType<?>, MenuType<ArcadeMenu>> ARCADE =
            ModRegistries.MENU_TYPES.register("arcade_machine", () -> new MenuType<>(ArcadeMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ScheduleMenu>> SCHEDULE = ModRegistries.MENU_TYPES.register("train_schedule", () -> IMenuTypeExtension.create(ScheduleMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SequencerMenu>> SEQUENCER =
            ModRegistries.MENU_TYPES.register("sequencer", () -> new MenuType<>(SequencerMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<StepControllerMenu>> STEP_CONTROLLER =
            ModRegistries.MENU_TYPES.register("step_controller", () -> new MenuType<>(StepControllerMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<KeypadMenu>> KEYPAD =
            ModRegistries.MENU_TYPES.register("keypad", () -> new MenuType<>(KeypadMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<CultivatorMenu>> CULTIVATOR =
            ModRegistries.MENU_TYPES.register("cultivator", () -> new MenuType<>(CultivatorMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ReactorMenu>> REACTOR =
            ModRegistries.MENU_TYPES.register("nuclear_reactor", () -> IMenuTypeExtension.create(ReactorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SortingPipeMenu>> SORTING_PIPE =
            ModRegistries.MENU_TYPES.register("sorting_pipe", () -> new MenuType<>(SortingPipeMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<BackpackMenu>> BACKPACK =
            ModRegistries.MENU_TYPES.register("backpack", () -> IMenuTypeExtension.create(BackpackMenu::new));
    public static final Map<ChestMetal, DeferredHolder<MenuType<?>, MenuType<MetalChestMenu>>> METAL_CHESTS = metalChests();

    public static final Map<HiveTier, DeferredHolder<MenuType<?>, MenuType<HiveMenu>>> HIVES = hives();

    private static Map<HiveTier, DeferredHolder<MenuType<?>, MenuType<HiveMenu>>> hives() {
        Map<HiveTier, DeferredHolder<MenuType<?>, MenuType<HiveMenu>>> menus = new EnumMap<>(HiveTier.class);
        for (HiveTier tier : HiveTier.values()) {
            menus.put(tier, ModRegistries.MENU_TYPES.register(tier.name().toLowerCase(Locale.ROOT), () -> new MenuType<>((id, inventory) -> new HiveMenu(id, inventory, tier), FeatureFlags.VANILLA_SET)));
        }
        return menus;
    }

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

    /** The same menu with another screen. */
    private static DeferredHolder<MenuType<?>, MenuType<DeskMenu>> desk(String name) {
        ResourceKey<MenuType<?>> key = ResourceKey.create(Registries.MENU, RTTC.id(name));
        return ModRegistries.MENU_TYPES.register(name, () -> new MenuType<>((id, inventory) -> new DeskMenu(BuiltInRegistries.MENU.getOrThrow(key), id, inventory, null), FeatureFlags.VANILLA_SET));
    }
}
