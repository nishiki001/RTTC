package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.lift.LiftCage;
import io.github.nishiki001.rttc.content.rail.DieselLocomotive;
import io.github.nishiki001.rttc.content.rail.SteamLocomotive;
import io.github.nishiki001.rttc.content.rail.TankCart;
import io.github.nishiki001.rttc.content.rail.TunnelBore;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEntities {
    public static final DeferredHolder<EntityType<?>, EntityType<LiftCage>> LIFT_CAGE = ModRegistries.ENTITY_TYPES.register("lift_cage",
            () -> EntityType.Builder.<LiftCage>of(LiftCage::new, MobCategory.MISC).sized(0.95F, LiftCage.HEIGHT).noSummon().fireImmune()
                    .clientTrackingRange(10).updateInterval(1).build("lift_cage"));

    public static final DeferredHolder<EntityType<?>, EntityType<SteamLocomotive>> LOCOMOTIVE = ModRegistries.ENTITY_TYPES.register("locomotive",
            () -> EntityType.Builder.<SteamLocomotive>of(SteamLocomotive::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("locomotive"));

    public static final DeferredHolder<EntityType<?>, EntityType<DieselLocomotive>> DIESEL_LOCOMOTIVE = ModRegistries.ENTITY_TYPES.register("diesel_locomotive",
            () -> EntityType.Builder.<DieselLocomotive>of(DieselLocomotive::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("diesel_locomotive"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankCart>> TANK_CART = ModRegistries.ENTITY_TYPES.register("tank_cart",
            () -> EntityType.Builder.<TankCart>of(TankCart::new, MobCategory.MISC).sized(0.98F, 0.7F).clientTrackingRange(8).build("tank_cart"));

    public static final DeferredHolder<EntityType<?>, EntityType<TunnelBore>> TUNNEL_BORE = ModRegistries.ENTITY_TYPES.register("tunnel_bore",
            () -> EntityType.Builder.<TunnelBore>of(TunnelBore::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("tunnel_bore"));

    private ModEntities() {}

    static void init() {}
}
