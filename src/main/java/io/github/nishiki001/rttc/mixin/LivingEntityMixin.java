package io.github.nishiki001.rttc.mixin;

import io.github.nishiki001.rttc.content.comfort.SleepingBagBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla lays everybody as high as its own beds are, so they would float over a sleeping bag. There is no event or method of the block for it. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "setPosToBed", at = @At("TAIL"))
    private void rttc$lieInSleepingBag(BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().getBlockState(pos).getBlock() instanceof SleepingBagBlock) {
            self.setPos(self.getX(), pos.getY() + SleepingBagBlock.LYING, self.getZ());
        }
    }
}
