package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModArmorMaterials {
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DIVING = ModRegistries.ARMOR_MATERIALS.register("diving",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 2), 9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModTags.BRONZE_INGOTS),
                    List.of(new ArmorMaterial.Layer(RTTC.id("diving"))), 0, 0));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JETPACK = ModRegistries.ARMOR_MATERIALS.register("jetpack",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.CHESTPLATE, 4), 0, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(RTTC.id("jetpack"))), 0, 0));

    /** Goggles, leggings and spring boots. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ELECTRIC = ModRegistries.ARMOR_MATERIALS.register("electric",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.LEGGINGS, 5, ArmorItem.Type.BOOTS, 2), 0, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(RTTC.id("electric"))), 0, 0));

    /** Uncharged suits protect like leather; charged stats come from PoweredSuit. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> VOLT = suit("volt");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ECLIPSE = suit("eclipse");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NOVA = suit("nova");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ZERO_G = suit("zero_g");

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MOON = ModRegistries.ARMOR_MATERIALS.register("moon",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.BOOTS, 3), 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(ModItems.MOON_ROCK),
                    List.of(new ArmorMaterial.Layer(RTTC.id("moon"))), 0, 0));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SKATES = ModRegistries.ARMOR_MATERIALS.register("skates",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.BOOTS, 1), 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
                    List.of(new ArmorMaterial.Layer(RTTC.id("skates"))), 0, 0));

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> suit(String name) {
        return ModRegistries.ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3, ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 1),
                0, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(RTTC.id(name))), 0, 0));
    }

    private ModArmorMaterials() {}

    static void init() {}
}
