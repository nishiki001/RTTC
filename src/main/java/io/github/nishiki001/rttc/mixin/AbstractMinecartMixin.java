package io.github.nishiki001.rttc.mixin;

import io.github.nishiki001.rttc.content.rail.Trains;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Carts of one train neither push nor block each other: in a curve they come closer than vanilla allows. NeoForge's collision handler can't
 * do this, because there is only one for the whole game and it replaces what vanilla does with all other carts.
 */
@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void rttc$dontPushOwnTrain(Entity other, CallbackInfo ci) {
        if (Trains.areTogether((AbstractMinecart) (Object) this, other)) {
            ci.cancel();
        }
    }

    @Inject(method = "canCollideWith", at = @At("HEAD"), cancellable = true)
    private void rttc$dontBlockOwnTrain(Entity other, CallbackInfoReturnable<Boolean> cir) {
        if (Trains.areTogether((AbstractMinecart) (Object) this, other)) {
            cir.setReturnValue(false);
        }
    }
}
