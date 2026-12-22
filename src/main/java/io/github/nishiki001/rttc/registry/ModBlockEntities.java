package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block entity types. */
public final class ModBlockEntities {
    @SuppressWarnings("DataFlowIssue") // the data-fixer type may be null for mod block entities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BloomeryBlockEntity>> BLOOMERY =
            ModRegistries.BLOCK_ENTITY_TYPES.register("bloomery",
                    () -> BlockEntityType.Builder.of(BloomeryBlockEntity::new, ModBlocks.BLOOMERY.get()).build(null));

    /** Lets pipes and other mods' machines reach our inventories, the way NeoForge does it for vanilla's. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLOOMERY.get(), SidedInvWrapper::new);
    }

    private ModBlockEntities() {}

    static void init() {}
}
