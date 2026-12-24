package io.github.nishiki001.rttc.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.MobBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** What is in a bucket. */
@Mixin(MobBucketItem.class)
public interface MobBucketItemAccessor {
    @Accessor("type")
    EntityType<?> rttc$type();
}
