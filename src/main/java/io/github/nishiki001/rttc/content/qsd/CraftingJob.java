package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;

/**
 * One order: how often each {@link CraftingPortBlockEntity port} has its workbench craft, worked out once at the start. Nothing is set aside: a step whose ingredients
 * aren't there, or not yet, waits. What comes in and is of the kind that a step waits for counts for it, wherever it is from.
 */
final class CraftingJob {
    /** Steps within steps; a longer chain is most likely a mistake. */
    private static final int DEEPEST = 32;

    static final class Step {
        final BlockPos port;
        final ItemStack result;
        int crafts, sent, received;

        private Step(BlockPos port, ItemStack result) {
            this.port = port;
            this.result = result;
        }

        boolean isDone() {
            return this.received >= this.crafts * this.result.getCount();
        }

        /** Crafts that are under way. */
        int open() {
            return Math.max(0, this.sent - this.received / this.result.getCount());
        }
    }

    final ItemStack kind;
    final int amount;
    /** Nobody asked for it: it gives way to whoever does. */
    final boolean automatic;
    final List<Step> steps = new ArrayList<>();

    private CraftingJob(ItemStack kind, int amount, boolean automatic) {
        this.kind = kind;
        this.amount = amount;
        this.automatic = automatic;
    }

    /** Null if something is missing, which is then in that map. */
    @Nullable
    static CraftingJob plan(ItemStack kind, int amount, boolean automatic, Object2IntMap<ItemStack> stock, Map<BlockPos, WorkbenchBlockEntity.Pattern> ports, Object2IntMap<ItemStack> missing) {
        CraftingJob job = new CraftingJob(kind.copyWithCount(1), amount, automatic);
        Object2IntMap<ItemStack> left = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
        left.putAll(stock);
        left.removeInt(kind); // what is wanted is wanted new
        job.make(kind, amount, left, ports, new HashSet<>(), missing);
        return missing.isEmpty() ? job : null;
    }

    private void make(ItemStack kind, int amount, Object2IntMap<ItemStack> left, Map<BlockPos, WorkbenchBlockEntity.Pattern> ports, Set<BlockPos> above, Object2IntMap<ItemStack> missing) {
        int there = Math.min(amount, left.getInt(kind)), wanted = amount - there;
        if (there > 0) {
            left.mergeInt(kind, -there, Integer::sum);
        }
        if (wanted == 0) {
            return;
        }
        for (Map.Entry<BlockPos, WorkbenchBlockEntity.Pattern> entry : ports.entrySet()) {
            ItemStack result = entry.getValue().result();
            BlockPos port = entry.getKey();
            if (!ItemStack.isSameItemSameComponents(result, kind) || above.size() >= DEEPEST || !above.add(port)) {
                continue;
            }
            int crafts = Math.ceilDiv(wanted, result.getCount());
            entry.getValue().needs().forEach(need -> make(need, need.getCount() * crafts, left, ports, above, missing));
            above.remove(port);
            left.mergeInt(result.copyWithCount(1), crafts * result.getCount() - wanted, Integer::sum);
            Step step = this.steps.stream().filter(s -> s.port.equals(port)).findFirst().orElse(null);
            if (step == null) {
                step = new Step(port, result.copy());
                this.steps.add(step);
            }
            step.crafts += crafts;
            return;
        }
        missing.mergeInt(kind.copyWithCount(1), wanted, Integer::sum);
    }

    /** Something has come in. */
    void receive(ItemStack kind, int count) {
        for (Step step : this.steps) {
            if (step.sent > 0 && !step.isDone() && ItemStack.isSameItemSameComponents(step.result, kind)) {
                step.received += count;
                return;
            }
        }
    }

    boolean isDone() {
        return this.steps.stream().allMatch(Step::isDone);
    }

    /** Of what was ordered. */
    int made() {
        return this.steps.stream().filter(s -> ItemStack.isSameItemSameComponents(s.result, this.kind)).mapToInt(s -> Math.min(this.amount, s.received)).findFirst().orElse(0);
    }

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("kind", this.kind.save(registries));
        tag.putInt("amount", this.amount);
        tag.putBoolean("automatic", this.automatic);
        ListTag list = new ListTag();
        for (Step step : this.steps) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("port", step.port.asLong());
            entry.put("result", step.result.save(registries));
            entry.putIntArray("counts", new int[] {step.crafts, step.sent, step.received});
            list.add(entry);
        }
        tag.put("steps", list);
        return tag;
    }

    /** Null if one of its items doesn't exist any more. */
    @Nullable
    static CraftingJob load(CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack kind = ItemStack.parseOptional(registries, tag.getCompound("kind"));
        CraftingJob job = new CraftingJob(kind, tag.getInt("amount"), tag.getBoolean("automatic"));
        for (Tag t : tag.getList("steps", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            Step step = new Step(BlockPos.of(entry.getLong("port")), ItemStack.parseOptional(registries, entry.getCompound("result")));
            int[] counts = entry.getIntArray("counts");
            if (step.result.isEmpty() || counts.length != 3) {
                return null;
            }
            step.crafts = counts[0];
            step.sent = counts[1];
            step.received = counts[2];
            job.steps.add(step);
        }
        return kind.isEmpty() ? null : job;
    }
}
