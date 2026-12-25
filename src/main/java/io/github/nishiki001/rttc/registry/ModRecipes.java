package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.collider.CollidingRecipe;
import io.github.nishiki001.rttc.content.news.PrintingRecipe;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.CentrifugeBlockEntity;
import io.github.nishiki001.rttc.content.bees.CentrifugingRecipe;
import io.github.nishiki001.rttc.content.bronze.AlloyingRecipe;
import io.github.nishiki001.rttc.content.builder.BlueprintCopyingRecipe;
import io.github.nishiki001.rttc.content.electric.CopyingRecipe;
import io.github.nishiki001.rttc.content.electric.ElectricSmeltingRecipe;
import io.github.nishiki001.rttc.content.electric.ElectrolyzingRecipe;
import io.github.nishiki001.rttc.content.electric.MaceratingRecipe;
import io.github.nishiki001.rttc.content.electric.MaceratorBlockEntity;
import io.github.nishiki001.rttc.content.electric.PressingRecipe;
import io.github.nishiki001.rttc.content.farming.CanningRecipe;
import io.github.nishiki001.rttc.content.kinetic.MillingRecipe;
import io.github.nishiki001.rttc.content.kinetic.SawingRecipe;
import io.github.nishiki001.rttc.content.leaching.LeachingRecipe;
import io.github.nishiki001.rttc.content.leather.TanningRecipe;
import io.github.nishiki001.rttc.content.saucer.TradingRecipe;
import io.github.nishiki001.rttc.content.steam.HammeringRecipe;
import io.github.nishiki001.rttc.content.steam.StampingRecipe;
import io.github.nishiki001.rttc.content.steel.CokingRecipe;
import io.github.nishiki001.rttc.content.storage.UpgradeRecipe;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Recipe types of our machines, with their serializers. */
public final class ModRecipes {
    public static final DeferredHolder<RecipeType<?>, RecipeType<SawingRecipe>> SAWING =
            ModRegistries.RECIPE_TYPES.register("sawing", () -> RecipeType.simple(RTTC.id("sawing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SawingRecipe>> SAWING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("sawing", () -> new Serializer<>(SawingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<MillingRecipe>> MILLING =
            ModRegistries.RECIPE_TYPES.register("milling", () -> RecipeType.simple(RTTC.id("milling")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MillingRecipe>> MILLING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("milling", () -> new Serializer<>(MillingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<TanningRecipe>> TANNING =
            ModRegistries.RECIPE_TYPES.register("tanning", () -> RecipeType.simple(RTTC.id("tanning")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TanningRecipe>> TANNING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("tanning", () -> new Serializer<>(TanningRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<UpgradeRecipe>> UPGRADE_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("upgrade", UpgradeRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlueprintCopyingRecipe>> BLUEPRINT_COPYING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("blueprint_copying", () -> new SimpleCraftingRecipeSerializer<>(BlueprintCopyingRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CanningRecipe>> CANNING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("canning", () -> new SimpleCraftingRecipeSerializer<>(CanningRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<HammeringRecipe>> HAMMERING =
            ModRegistries.RECIPE_TYPES.register("hammering", () -> RecipeType.simple(RTTC.id("hammering")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HammeringRecipe>> HAMMERING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("hammering", () -> new Serializer<>(HammeringRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<LeachingRecipe>> LEACHING =
            ModRegistries.RECIPE_TYPES.register("leaching", () -> RecipeType.simple(RTTC.id("leaching")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LeachingRecipe>> LEACHING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("leaching", () -> new Serializer<>(LeachingRecipe::new));
    public static final DeferredHolder<RecipeType<?>, RecipeType<StampingRecipe>> STAMPING =
            ModRegistries.RECIPE_TYPES.register("stamping", () -> RecipeType.simple(RTTC.id("stamping")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StampingRecipe>> STAMPING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("stamping", () -> new Serializer<>(StampingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<AlloyingRecipe>> ALLOYING =
            ModRegistries.RECIPE_TYPES.register("alloying", () -> RecipeType.simple(RTTC.id("alloying")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlloyingRecipe>> ALLOYING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("alloying", AlloyingRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CokingRecipe>> COKING =
            ModRegistries.RECIPE_TYPES.register("coking", () -> RecipeType.simple(RTTC.id("coking")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CokingRecipe>> COKING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("coking", CokingRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MaceratingRecipe>> MACERATING =
            ModRegistries.RECIPE_TYPES.register("macerating", () -> RecipeType.simple(RTTC.id("macerating")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MaceratingRecipe>> MACERATING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("macerating", () -> new ProcessingRecipe.ExtrasSerializer<>(MaceratingRecipe::new, MaceratorBlockEntity.OUTPUTS));

    public static final DeferredHolder<RecipeType<?>, RecipeType<PressingRecipe>> PRESSING =
            ModRegistries.RECIPE_TYPES.register("pressing", () -> RecipeType.simple(RTTC.id("pressing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PressingRecipe>> PRESSING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("pressing", () -> new Serializer<>(PressingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<ElectrolyzingRecipe>> ELECTROLYZING =
            ModRegistries.RECIPE_TYPES.register("electrolyzing", () -> RecipeType.simple(RTTC.id("electrolyzing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElectrolyzingRecipe>> ELECTROLYZING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("electrolyzing", ElectrolyzingRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CopyingRecipe>> COPYING =
            ModRegistries.RECIPE_TYPES.register("copying", () -> RecipeType.simple(RTTC.id("copying")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CopyingRecipe>> COPYING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("copying", () -> new Serializer<>(CopyingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<ElectricSmeltingRecipe>> ELECTRIC_SMELTING =
            ModRegistries.RECIPE_TYPES.register("electric_smelting", () -> RecipeType.simple(RTTC.id("electric_smelting")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ElectricSmeltingRecipe>> ELECTRIC_SMELTING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("electric_smelting", () -> new Serializer<>(ElectricSmeltingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<CentrifugingRecipe>> CENTRIFUGING =
            ModRegistries.RECIPE_TYPES.register("centrifuging", () -> RecipeType.simple(RTTC.id("centrifuging")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CentrifugingRecipe>> CENTRIFUGING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("centrifuging", () -> new ProcessingRecipe.ExtrasSerializer<>(CentrifugingRecipe::new, CentrifugeBlockEntity.OUTPUTS));

    public static final DeferredHolder<RecipeType<?>, RecipeType<PrintingRecipe>> PRINTING =
            ModRegistries.RECIPE_TYPES.register("printing", () -> RecipeType.simple(RTTC.id("printing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PrintingRecipe>> PRINTING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("printing", () -> new Serializer<>(PrintingRecipe::new));

    public static final DeferredHolder<RecipeType<?>, RecipeType<TradingRecipe>> TRADING =
            ModRegistries.RECIPE_TYPES.register("trading", () -> RecipeType.simple(RTTC.id("trading")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TradingRecipe>> TRADING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("trading", () -> new Serializer<>(TradingRecipe::new));
    public static final DeferredHolder<RecipeType<?>, RecipeType<CollidingRecipe>> COLLIDING =
            ModRegistries.RECIPE_TYPES.register("colliding", () -> RecipeType.simple(RTTC.id("colliding")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CollidingRecipe>> COLLIDING_SERIALIZER =
            ModRegistries.RECIPE_SERIALIZERS.register("colliding", () -> new Serializer<>(CollidingRecipe::new));

    /** Vanilla's, whose constructor is protected. */
    private static final class Serializer<T extends SingleItemRecipe> extends SingleItemRecipe.Serializer<T> {
        Serializer(SingleItemRecipe.Factory<T> factory) {
            super(factory);
        }
    }

    private ModRecipes() {}

    static void init() {}
}
