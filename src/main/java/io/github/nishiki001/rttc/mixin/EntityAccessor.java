package io.github.nishiki001.rttc.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A fish that is only drawn lies on its side unless it believes that it is in water. */
@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("wasTouchingWater")
    void rttc$setInWater(boolean inWater);
}
