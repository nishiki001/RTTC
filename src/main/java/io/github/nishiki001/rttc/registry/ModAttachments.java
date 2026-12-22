package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.pipe.FluidNetworks;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that hangs on levels, chunks or entities. */
public final class ModAttachments {
    /** Server levels only. Not saved: it is found again from the blocks. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<KineticNetworks>> KINETIC_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("kinetic_networks",
                    () -> AttachmentType.builder(level -> new KineticNetworks((ServerLevel) level)).build());

    /** Server levels only, like the one above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FluidNetworks>> FLUID_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("fluid_networks",
                    () -> AttachmentType.builder(level -> new FluidNetworks((ServerLevel) level)).build());

    /** Server levels only: every loaded windmill, because they take each other's wind. Not saved, they add themselves. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<BlockPos>>> WINDMILLS =
            ModRegistries.ATTACHMENT_TYPES.register("windmills", () -> AttachmentType.<Set<BlockPos>>builder(() -> new HashSet<>()).build());

    private ModAttachments() {}

    static void init() {}
}
