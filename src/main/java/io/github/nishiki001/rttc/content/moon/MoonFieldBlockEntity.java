package io.github.nishiki001.rttc.content.moon;

import net.minecraft.network.chat.Component;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Everybody around it is as light as on the moon. With a redstone signal it is off. */
public class MoonFieldBlockEntity extends AuraBlockEntity {
    public static final int WATTS = 500;
    /** In ticks: long enough to land again after a jump out of the field. */
    private static final int LASTS = 100;

    public MoonFieldBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MOON_FIELD.get(), pos, state, WATTS);
    }

    @Override
    protected void second(ServerLevel level, boolean needed) {
        super.second(level, needed && Planet.of(level) != Planet.MOON && !level.hasNeighborSignal(this.worldPosition));
    }

    @Override
    protected void work(ServerLevel level) {
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.worldPosition).inflate(RADIUS))) {
            entity.addEffect(new MobEffectInstance(ModMobEffects.MOON_GRAVITY, LASTS, 0, true, false, true));
        }
    }

    @Override
    public Component describe() {
        return Planet.of(this.level) == Planet.MOON ? Component.translatable("message.rttc.moon_field.moon") : this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.moon_field.stopped") : super.describe();
    }

    @Override
    protected String running() {
        return "message.rttc.moon_field.running";
    }
}
