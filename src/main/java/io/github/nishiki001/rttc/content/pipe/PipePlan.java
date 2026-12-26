package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity.Pattern;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** Works out how to get so many of something: out of what nobody waits for, and the rest made. Nothing happens before {@link #start}. */
final class PipePlan {
    /** Things made of things; a longer chain is most likely a mistake. */
    private static final int DEEPEST = 32, STEPS = 2000;
    /** The most that one can order at once. */
    static final int MOST = 10_000;

    private record Want(ConsumerPipeBlockEntity pipe, ItemStack kind, int amount) {}

    private record Task(CraftingPipeBlockEntity pipe, int crafts) {}

    private final Object2IntMap<ItemStack> free, missing = ItemCounts.create();
    private final Map<CraftingPipeBlockEntity, Pattern> crafters = new LinkedHashMap<>();
    private final List<Want> wants = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();
    private int steps;

    PipePlan(ServerLevel level, PipeNetwork network, ConsumerPipeBlockEntity station, ItemStack kind, int amount) {
        this.free = network.stock(station);
        network.reserved().object2IntEntrySet().forEach(entry -> ItemCounts.add(this.free, entry.getKey(), -entry.getIntValue()));
        for (CraftingPipeBlockEntity pipe : network.stations(CraftingPipeBlockEntity.class)) {
            Pattern pattern = pipe != station && network.leads(pipe.getBlockPos(), station.getBlockPos()) ? pipe.pattern(level) : null;
            if (pattern != null) {
                this.crafters.put(pipe, pattern);
            }
        }
        get(kind, amount, new HashSet<>());
    }

    private void get(ItemStack kind, int amount, Set<CraftingPipeBlockEntity> above) {
        int there = Math.clamp(this.free.getInt(kind), 0, amount), wanted = amount - there;
        ItemCounts.add(this.free, kind, -there);
        if (wanted == 0) {
            return;
        }
        if (++this.steps < STEPS && above.size() < DEEPEST) {
            for (Map.Entry<CraftingPipeBlockEntity, Pattern> entry : this.crafters.entrySet()) {
                CraftingPipeBlockEntity pipe = entry.getKey();
                ItemStack result = entry.getValue().result();
                int crafts = Math.ceilDiv(wanted, result.getCount());
                if (!ItemStack.isSameItemSameComponents(result, kind) || crafts > MOST || !above.add(pipe)) {
                    continue;
                }
                for (ItemStack need : entry.getValue().needs()) {
                    this.wants.add(new Want(pipe, need.copyWithCount(1), need.getCount() * crafts));
                    get(need, need.getCount() * crafts, above);
                }
                above.remove(pipe);
                this.tasks.add(new Task(pipe, crafts));
                ItemCounts.add(this.free, result, crafts * result.getCount() - wanted);
                return;
            }
        }
        ItemCounts.add(this.missing, kind, wanted);
    }

    boolean works() {
        return this.missing.isEmpty();
    }

    /** The first few things that it lacks. */
    Component missing() {
        return Component.translatable("message.rttc.request_pipe.missing",
                this.missing.object2IntEntrySet().stream().limit(3).map(e -> e.getIntValue() + " " + e.getKey().getHoverName().getString()).collect(Collectors.joining(", ")));
    }

    /** The machines get their orders. Whoever asked still has to say that it waits for it. */
    void start(long order) {
        this.wants.forEach(want -> want.pipe.await(order, want.kind, want.amount));
        this.tasks.forEach(task -> task.pipe.make(order, task.crafts));
    }
}
