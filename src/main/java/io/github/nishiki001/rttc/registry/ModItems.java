package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.stoneage.FlintTier;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredItem;

/** Items. Attribute values mirror vanilla's wooden tools; the tier makes the difference. */
public final class ModItems {
    public static final DeferredItem<PickaxeItem> FLINT_PICKAXE = ModRegistries.ITEMS.register("flint_pickaxe",
            () -> new PickaxeItem(FlintTier.FLINT, new Item.Properties().attributes(PickaxeItem.createAttributes(FlintTier.FLINT, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> FLINT_AXE = ModRegistries.ITEMS.register("flint_axe",
            () -> new AxeItem(FlintTier.FLINT, new Item.Properties().attributes(AxeItem.createAttributes(FlintTier.FLINT, 6.0F, -3.2F))));
    public static final DeferredItem<ShovelItem> FLINT_SHOVEL = ModRegistries.ITEMS.register("flint_shovel",
            () -> new ShovelItem(FlintTier.FLINT, new Item.Properties().attributes(ShovelItem.createAttributes(FlintTier.FLINT, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> FLINT_HOE = ModRegistries.ITEMS.register("flint_hoe",
            () -> new HoeItem(FlintTier.FLINT, new Item.Properties().attributes(HoeItem.createAttributes(FlintTier.FLINT, 0.0F, -3.0F))));
    public static final DeferredItem<SwordItem> FLINT_SWORD = ModRegistries.ITEMS.register("flint_sword",
            () -> new SwordItem(FlintTier.FLINT, new Item.Properties().attributes(SwordItem.createAttributes(FlintTier.FLINT, 3, -2.4F))));

    public static final DeferredItem<net.minecraft.world.item.BlockItem> WORK_STUMP =
            ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WORK_STUMP);

    public static final DeferredItem<net.minecraft.world.item.BlockItem> BLOOMERY =
            ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BLOOMERY);

    private ModItems() {}

    static void init() {}
}
