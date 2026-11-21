package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.WorkStumpBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block entity types. */
public final class ModBlockEntities {
    @SuppressWarnings("DataFlowIssue") // the data-fixer type may be null for mod block entities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkStumpBlockEntity>> WORK_STUMP =
            ModRegistries.BLOCK_ENTITY_TYPES.register("work_stump",
                    () -> BlockEntityType.Builder.of(WorkStumpBlockEntity::new, ModBlocks.WORK_STUMP.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BloomeryBlockEntity>> BLOOMERY =
            ModRegistries.BLOCK_ENTITY_TYPES.register("bloomery",
                    () -> BlockEntityType.Builder.of(BloomeryBlockEntity::new, ModBlocks.BLOOMERY.get()).build(null));

    private ModBlockEntities() {}

    static void init() {}
}
