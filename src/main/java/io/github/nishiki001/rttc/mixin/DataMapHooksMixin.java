package io.github.nishiki001.rttc.mixin;

import io.github.nishiki001.rttc.content.copper.PlainCopper;
import io.github.nishiki001.rttc.world.classic.ClassicWorld;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DataMapHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In Classic worlds, vanilla copper has no next or previous stage and no waxed form. Everything asks these four methods: random ticks, axes,
 * honeycomb and lightning. Emptying the data maps isn't enough, because NeoForge then falls back to vanilla's own tables.
 */
@Mixin(DataMapHooks.class)
public abstract class DataMapHooksMixin {
    @Inject(method = {"getNextOxidizedStage", "getPreviousOxidizedStage", "getBlockWaxed", "getBlockUnwaxed"},
            at = @At("HEAD"), cancellable = true)
    private static void rttc$plainCopper(Block block, CallbackInfoReturnable<Block> cir) {
        if (ClassicWorld.active() && PlainCopper.isVanilla(block)) {
            cir.setReturnValue(null);
        }
    }
}
