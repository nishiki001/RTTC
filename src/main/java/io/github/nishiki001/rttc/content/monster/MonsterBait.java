package io.github.nishiki001.rttc.content.monster;

import com.mojang.serialization.Codec;
import io.github.nishiki001.rttc.RTTC;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** Which monster an item brings back. A data map, so packs can add more. */
public final class MonsterBait {
    private static final Codec<EntityType<?>> CODEC = BuiltInRegistries.ENTITY_TYPE.byNameCodec();
    public static final DataMapType<Item, EntityType<?>> MAP = DataMapType.builder(RTTC.id("monster_bait"), Registries.ITEM, CODEC).synced(CODEC, false).build();

    private MonsterBait() {}

    @Nullable
    public static EntityType<?> of(ItemStack stack) {
        return stack.getItemHolder().getData(MAP);
    }
}
