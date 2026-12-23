package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.multiblock.MultiblockTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What advancements can wait for, besides vanilla's triggers. */
public final class ModTriggers {
    public static final DeferredHolder<CriterionTrigger<?>, MultiblockTrigger> MULTIBLOCK =
            ModRegistries.TRIGGER_TYPES.register("multiblock_finished", MultiblockTrigger::new);

    /** Somebody was near when a fusion reactor began to burn. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FUSION = ModRegistries.TRIGGER_TYPES.register("fusion", PlayerTrigger::new);

    private ModTriggers() {}

    static void init() {}
}
