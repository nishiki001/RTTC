package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * The built-in pack {@code resourcepacks/classic}: old-style textures for things Programmer Art doesn't cover, on only in
 * Classic worlds. Switching reloads the game's resources, so the last state is remembered and used at the next start:
 * only going from a Classic world to another kind, or back, costs a reload.
 */
final class ClassicTextures {
    static final String PACK_ID = "rttc/classic";
    private static final Path LAST = FMLPaths.CONFIGDIR.get().resolve("rttc-classic-textures.txt");

    private static boolean on = readLast();

    private ClassicTextures() {}

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path root = ModList.get().getModFileById(RTTC.MODID).getFile().findResource("resourcepacks/classic");
        Pack pack = Pack.readMetaAndCreate(
                new PackLocationInfo(PACK_ID, Component.literal("RTTC Classic"), PackSource.BUILT_IN, Optional.empty()),
                BuiltInPackSource.fromName(location -> new PathPackResources(location, root)), PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.BOTTOM, true)); // ForcedProgrammerArt puts it in the right place
        event.addRepositorySource(packs -> {
            if (on && pack != null) {
                packs.accept(pack);
            }
        });
    }

    /** Main thread. Completes when the right textures are loaded. */
    static CompletableFuture<Void> setOn(boolean classic) {
        if (on == classic) {
            return CompletableFuture.completedFuture(null);
        }
        on = classic;
        try {
            Files.writeString(LAST, Boolean.toString(classic));
        } catch (IOException e) {
            RTTC.LOGGER.warn("Cannot remember the Classic textures setting", e);
        }
        return Minecraft.getInstance().reloadResourcePacks();
    }

    private static boolean readLast() {
        try {
            return !Files.exists(LAST) || Boolean.parseBoolean(Files.readString(LAST).strip());
        } catch (IOException e) {
            return true;
        }
    }
}
