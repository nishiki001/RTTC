package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModArmorMaterials {
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DIVING = ModRegistries.ARMOR_MATERIALS.register("diving",
            () -> new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 2), 9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModTags.BRONZE_INGOTS),
                    List.of(new ArmorMaterial.Layer(RTTC.id("diving"))), 0, 0));

    private ModArmorMaterials() {}

    static void init() {}
}
