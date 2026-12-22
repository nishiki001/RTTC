package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.lift.LiftCage;
import io.github.nishiki001.rttc.content.rail.Locomotive;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEntities {
    public static final DeferredHolder<EntityType<?>, EntityType<LiftCage>> LIFT_CAGE = ModRegistries.ENTITY_TYPES.register("lift_cage",
            () -> EntityType.Builder.<LiftCage>of(LiftCage::new, MobCategory.MISC).sized(0.95F, LiftCage.HEIGHT).noSummon().fireImmune()
                    .clientTrackingRange(10).updateInterval(1).build("lift_cage"));

    public static final DeferredHolder<EntityType<?>, EntityType<Locomotive>> LOCOMOTIVE = ModRegistries.ENTITY_TYPES.register("locomotive",
            () -> EntityType.Builder.<Locomotive>of(Locomotive::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("locomotive"));

    private ModEntities() {}

    static void init() {}
}
