package io.github.nishiki001.rttc.registry;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Things that are easy to forget when adding an item or block, and that nothing else complains about. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ContentTests {
    private ContentTests() {}

    @GameTest(template = "empty")
    public static void everyItemHasModelNameAndTab(GameTestHelper h) throws IOException {
        JsonObject names;
        try (InputStream in = asset("lang/en_us.json")) {
            names = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(h.getLevel().enabledFeatures(), false, h.getLevel().registryAccess());
        List<Item> shown = new ArrayList<>();
        BuiltInRegistries.CREATIVE_MODE_TAB.entrySet().stream().filter(e -> e.getKey().location().getNamespace().equals(RTTC.MODID)).forEach(e -> {
            e.getValue().buildContents(parameters);
            e.getValue().getDisplayItems().forEach(stack -> shown.add(stack.getItem()));
        });
        List<String> problems = new ArrayList<>();
        for (var entry : ModRegistries.ITEMS.getEntries()) {
            String id = entry.getId().getPath();
            try (InputStream model = asset("models/item/" + id + ".json")) {
                if (model == null) {
                    problems.add(id + " has no model");
                }
            }
            if (!names.has(entry.get().getDescriptionId())) {
                problems.add(id + " has no name");
            }
            if (!shown.contains(entry.get())) {
                problems.add(id + " is not in the creative tab");
            }
        }
        h.assertTrue(problems.isEmpty(), String.join(", ", problems));
        h.succeed();
    }

    private static InputStream asset(String path) {
        return RTTC.class.getResourceAsStream("/assets/" + RTTC.MODID + "/" + path);
    }
}
