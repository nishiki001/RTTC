package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Tells how much of each ore there is in the 3x3 chunks around, and at which height, but not where: that is for the quarry to find out. */
public class OreScannerItem extends ChargedItem {
    public static final int CAPACITY = 100_000, JOULES = 10_000;
    private static final int COOLDOWN = 40, REACH = 1;
    private static final String ORES = "ores/"; // the tags c:ores/iron and so on
    private static final ResourceLocation OIL = ResourceLocation.fromNamespaceAndPath("c", "ores/oil"); // not a real tag, only our key

    public OreScannerItem(Properties properties) {
        super(CAPACITY, properties);
    }

    /** Most of it lies in the 16 blocks from {@code height} up. */
    public record Find(Component name, int count, int height) {}

    /** Adds up one kind of ore, whatever stone it is in. */
    private static final class Tally {
        private Block block;
        private final Int2IntMap heights = new Int2IntOpenHashMap();
        private int count;

        private Tally(Block block) {
            this.block = block;
        }

        private void add(Block block, int count, int height) {
            if (path(block).length() < path(this.block).length()) {
                this.block = block; // "Iron Ore" rather than "Deepslate Iron Ore"
            }
            this.count += count;
            this.heights.merge(height, count, Integer::sum);
        }

        /** With the most of it, in all chunks together. */
        private int height() {
            return this.heights.int2IntEntrySet().stream().max(Comparator.comparingInt(Int2IntMap.Entry::getIntValue)).orElseThrow().getIntKey();
        }

        private static String path(Block block) {
            return BuiltInRegistries.BLOCK.getKey(block).getPath();
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.hasInfiniteMaterials() && EnergyItem.energy(stack) < JOULES) {
            player.displayClientMessage(Component.translatable("item.rttc.mining_laser.empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            if (!player.hasInfiniteMaterials()) {
                EnergyItem.drain(stack, JOULES);
            }
            List<Find> finds = scan(server, player.chunkPosition());
            player.sendSystemMessage(Component.translatable(finds.isEmpty() ? "item.rttc.ore_scanner.nothing" : "item.rttc.ore_scanner.title").withStyle(ChatFormatting.GOLD));
            for (Find find : finds) {
                player.sendSystemMessage(Component.translatable("item.rttc.ore_scanner.find", find.count, find.name, find.height, find.height + SectionPos.SECTION_MAX_INDEX));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.6F, finds.isEmpty() ? 0.6F : 1.6F);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** The commonest first. Sections count their blocks by palette, so this looks at no single block; chunks that aren't loaded are left out. */
    public static List<Find> scan(ServerLevel level, ChunkPos middle) {
        Map<ResourceLocation, Tally> ores = new HashMap<>();
        ChunkPos.rangeClosed(middle, REACH).forEach(pos -> {
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos.getWorldPosition());
            for (int i = 0; chunk != null && i < chunk.getSectionsCount(); i++) {
                LevelChunkSection section = chunk.getSection(i);
                int height = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                if (!section.hasOnlyAir() && section.maybeHas(state -> kind(state) != null)) {
                    section.getStates().count((state, count) -> {
                        ResourceLocation kind = count == 0 ? null : kind(state);
                        if (kind != null) {
                            ores.computeIfAbsent(kind, k -> new Tally(state.getBlock())).add(state.getBlock(), count, height);
                        }
                    });
                }
            }
        });
        List<Find> finds = new ArrayList<>();
        ores.values().stream().sorted(Comparator.comparingInt((Tally t) -> t.count).reversed()).forEach(t -> finds.add(new Find(t.block.getName(), t.count, t.height())));
        return finds;
    }

    /** The tag of its ore, or null if it is none. */
    @Nullable
    private static ResourceLocation kind(BlockState state) {
        if (state.is(ModFluids.OIL.block.get())) {
            return state.getFluidState().isSource() ? OIL : null;
        }
        return state.getTags().map(tag -> tag.location()).filter(id -> id.getNamespace().equals("c") && id.getPath().startsWith(ORES)).findFirst().orElse(null);
    }
}
