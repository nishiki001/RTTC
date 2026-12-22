package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that hangs on levels, chunks or entities. */
public final class ModAttachments {
    /** Server levels only. Not saved: it is found again from the blocks. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<KineticNetworks>> KINETIC_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("kinetic_networks",
                    () -> AttachmentType.builder(level -> new KineticNetworks((ServerLevel) level)).build());

    private ModAttachments() {}

    static void init() {}
}
