package io.github.nishiki001.rttc.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.nishiki001.rttc.content.copper.PlainCopper;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;

/** Writes a neoforge:false override for every vanilla recipe that makes a hidden copper block (see {@link PlainCopper}). */
public class ModDisabledRecipeProvider implements DataProvider {
    private final PackOutput output;

    public ModDisabledRecipeProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        JsonObject never = new JsonObject();
        never.addProperty("type", "neoforge:false");
        JsonArray conditions = new JsonArray();
        conditions.add(never);
        JsonObject disabled = new JsonObject();
        disabled.add("neoforge:conditions", conditions);

        List<CompletableFuture<?>> files = new ArrayList<>();
        ServerPacksSource.createVanillaPackSource().listResources(PackType.SERVER_DATA, ResourceLocation.DEFAULT_NAMESPACE, "recipe", (id, file) -> {
            try (var reader = new InputStreamReader(file.get(), StandardCharsets.UTF_8)) {
                if (makesHiddenCopper(JsonParser.parseReader(reader).getAsJsonObject().get("result"))) {
                    files.add(DataProvider.saveStable(cache, disabled,
                            this.output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(id.getNamespace()).resolve(id.getPath())));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private static boolean makesHiddenCopper(JsonElement result) {
        return result != null && result.isJsonObject() && result.getAsJsonObject().has("id") && PlainCopper.HIDDEN.get()
                .contains(BuiltInRegistries.ITEM.get(ResourceLocation.parse(result.getAsJsonObject().get("id").getAsString())));
    }

    @Override
    public String getName() {
        return "RTTC disabled recipes";
    }
}
