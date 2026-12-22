package io.github.nishiki001.rttc.client;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.ResourcePackLoader;

/**
 * Forces vanilla's built-in {@code programmer_art} resource pack on, directly above the mods' resources.
 *
 * <p>Re-registers the pack under its vanilla id with a required, fixed selection config. Sources added through
 * {@link AddPackFindersEvent} run after vanilla's {@code ClientPackSource}, and {@code PackRepository} keeps the
 * last pack per id, so ours replaces the removable vanilla entry. Required means it is always re-selected;
 * fixed means the pack screen won't let anyone move it and {@code Options} never saves it.
 *
 * <p>The config alone does NOT give the right order: {@code Pack.Position.insert} puts a fixed BOTTOM pack below
 * every non-fixed pack, and "vanilla" is BOTTOM but not fixed, so the pack would land under Default and lose.
 * {@code mixin.client.PackRepositoryMixin} calls {@link #placeAboveMods} on every selected-list rebuild.
 * Result, top to bottom: user packs, {@link ClassicTextures} (Classic worlds only), Programmer Art, Mod Resources, Default. It is above the mods because some replace
 * vanilla textures with modern ones (Sodium ships its own leaves).
 */
public final class ForcedProgrammerArt {
    static final String PACK_ID = "programmer_art";
    private static final String VANILLA_ID = "vanilla";
    private static final PackSelectionConfig FORCED = new PackSelectionConfig(true, Pack.Position.BOTTOM, true);

    private ForcedProgrammerArt() {}

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        event.addRepositorySource(new Source(mc));
    }

    /**
     * Returns {@code packs} (index 0 = bottom) with programmer_art moved to directly above the mods' resources. Lists
     * without programmer_art, such as data-pack repositories, are returned unchanged.
     */
    public static List<Pack> placeAboveMods(List<Pack> packs) {
        int art = indexOf(packs, PACK_ID);
        if (art < 0) {
            return packs;
        }
        List<Pack> out = new ArrayList<>(packs);
        Pack pack = out.remove(art);
        int below = indexOf(out, ResourcePackLoader.MOD_RESOURCES_ID);
        if (below < 0) {
            below = indexOf(out, VANILLA_ID);
        } else {
            // the single mods' packs are listed right after the "Mod Resources" entry they belong to
            List<Pack> mods = out.get(below).getChildren();
            while (below + 1 < out.size() && mods.contains(out.get(below + 1))) {
                below++;
            }
        }
        out.add(below + 1, pack);
        int classic = indexOf(out, ClassicTextures.PACK_ID);
        if (classic >= 0) { // directly above Programmer Art
            Pack textures = out.remove(classic);
            out.add(indexOf(out, PACK_ID) + 1, textures);
        }
        return ImmutableList.copyOf(out);
    }

    private static int indexOf(List<Pack> packs, String id) {
        for (int i = 0; i < packs.size(); i++) {
            if (packs.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /** Scans vanilla's bundled {@code resourcepacks/} like ClientPackSource, but only emits programmer_art. */
    private static final class Source extends BuiltInPackSource {
        Source(Minecraft mc) {
            super(PackType.CLIENT_RESOURCES, mc.getVanillaPackResources(),
                    ResourceLocation.withDefaultNamespace("resourcepacks"), mc.directoryValidator());
        }

        @Nullable
        @Override
        protected Pack createVanillaPack(PackResources resources) {
            return null; // vanilla itself stays with ClientPackSource
        }

        @Override
        protected Component getPackTitle(String id) {
            return Component.translatable("resourcePack.programmer_art.name");
        }

        @Nullable
        @Override
        protected Pack createBuiltinPack(String id, Pack.ResourcesSupplier resources, Component title) {
            if (!PACK_ID.equals(id)) {
                return null;
            }
            PackLocationInfo location = new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.of(KnownPack.vanilla(id)));
            return Pack.readMetaAndCreate(location, resources, PackType.CLIENT_RESOURCES, FORCED);
        }
    }
}
