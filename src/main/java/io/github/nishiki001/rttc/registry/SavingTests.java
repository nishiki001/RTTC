package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.electric.EnergyStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

/** Every block and entity of ours, also ones added later: what is in it is still there after a reload, comes out when it is broken, and it loads no chunks. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SavingTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final int COUNT = 3;
    /** Only pictures of what it should send or fetch, and the second of light that a lamp begins with anew. */
    private static final Set<String> NOT_REALLY_THERE = Set.of("choosing_pipe.wanted", "supplier_pipe.wanted", "crafting_pipe.needs", "crafting_pipe.makes", "loading_station.wanted", "robot_arm.wanted", "brewing_vat.wanted", "trading_post.wanted", "watcher.wanted", "electric_lamp.energy");

    private SavingTests() {}

    /** Puts something into each inventory, tank and energy store that it has, and returns what is in them, by name. */
    public static Map<String, String> contents(Object holder, boolean fill) throws IllegalAccessException {
        Map<String, String> found = new TreeMap<>();
        if (holder instanceof Container container && container.getContainerSize() > 0) {
            if (fill) {
                container.setItem(0, new ItemStack(Items.STICK, COUNT));
            }
            found.put("container", container.getItem(0).toString());
        }
        for (Class<?> type = holder.getClass(); type.getName().startsWith("io.github.nishiki001"); type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                switch (field.get(holder)) {
                    case ItemStackHandler items when items.getSlots() > 0 -> {
                        if (fill) {
                            items.setStackInSlot(0, new ItemStack(Items.STICK, COUNT));
                        }
                        found.put(field.getName(), items.getStackInSlot(0).toString());
                    }
                    case FluidTank tank when tank.getCapacity() > 0 -> {
                        if (fill) {
                            tank.setFluid(new FluidStack(Fluids.WATER, Math.min(tank.getCapacity(), FluidType.BUCKET_VOLUME)));
                        }
                        found.put(field.getName(), tank.getFluid().toString());
                    }
                    case EnergyStore energy -> {
                        if (fill) {
                            energy.set(energy.capacity() / 2);
                        }
                        found.put(field.getName(), Double.toString(energy.energy()));
                    }
                    case null, default -> {}
                }
            }
        }
        if (holder instanceof BlockEntity machine) {
            String name = BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock()).getPath();
            found.keySet().removeIf(field -> NOT_REALLY_THERE.contains(name + "." + field));
        }
        return found;
    }

    private static int sticks(Map<String, String> contents) {
        return contents.values().stream().filter(text -> text.endsWith("stick")).mapToInt(text -> Integer.parseInt(text.split(" ")[0])).sum();
    }

    private static List<Block> machines() {
        return ModRegistries.BLOCKS.getEntries().stream().<Block>map(block -> block.get()).filter(block -> block instanceof EntityBlock).toList();
    }

    @GameTest(template = "empty", batch = "saving")
    public static void everyBlockKeepsWhatIsInIt(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        for (Block block : machines()) {
            h.setBlock(AT, block);
            BlockState state = h.getBlockState(AT);
            BlockEntity machine = h.getLevel().getBlockEntity(h.absolutePos(AT));
            if (machine != null) {
                try {
                    Map<String, String> before = contents(machine, true);
                    CompoundTag saved = machine.saveWithFullMetadata(h.getLevel().registryAccess());
                    BlockEntity loaded = BlockEntity.loadStatic(machine.getBlockPos(), state, saved, h.getLevel().registryAccess());
                    Map<String, String> after = contents(loaded, false);
                    if (!before.equals(after)) {
                        wrong.add(block + ": " + before + " became " + after);
                    }
                    loaded.loadWithComponents(new CompoundTag(), h.getLevel().registryAccess());
                    loaded.loadWithComponents(machine.getUpdateTag(h.getLevel().registryAccess()), h.getLevel().registryAccess());
                } catch (Exception problem) {
                    wrong.add(block + ": " + problem);
                }
            }
            h.setBlock(AT, Blocks.AIR);
            sweep(h);
        }
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.succeed();
    }

    private static List<ItemEntity> sweep(GameTestHelper h) {
        List<ItemEntity> items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(3));
        items.forEach(Entity::discard);
        return items;
    }

    @GameTest(template = "empty", batch = "saving_drops")
    public static void everyBlockDropsWhatIsInIt(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        for (Block block : machines()) {
            h.setBlock(AT, block);
            BlockEntity machine = h.getLevel().getBlockEntity(h.absolutePos(AT));
            if (machine == null) {
                continue;
            }
            try {
                int inside = sticks(contents(machine, true));
                h.getLevel().destroyBlock(h.absolutePos(AT), true);
                int dropped = sweep(h).stream().map(ItemEntity::getItem).filter(stack -> stack.is(Items.STICK)).mapToInt(ItemStack::getCount).sum();
                if (dropped != inside) {
                    wrong.add(block + ": " + dropped + " of " + inside);
                }
            } catch (Exception problem) {
                wrong.add(block + ": " + problem);
            }
            h.setBlock(AT, Blocks.AIR);
        }
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.succeed();
    }

    @GameTest(template = "empty", batch = "saving_entities")
    public static void everyEntityKeepsWhatIsInIt(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        ModRegistries.ENTITY_TYPES.getEntries().forEach(entry -> {
            EntityType<?> type = entry.get();
            Entity entity = type.create(h.getLevel()), loaded = type.create(h.getLevel());
            if (entity == null) {
                return;
            }
            try {
                entity.setPos(h.absoluteVec(AT.getCenter()));
                Map<String, String> before = contents(entity, true);
                CompoundTag saved = entity.saveWithoutId(new CompoundTag());
                loaded.load(saved);
                Map<String, String> after = contents(loaded, false);
                if (!before.equals(after)) {
                    wrong.add(BuiltInRegistries.ENTITY_TYPE.getKey(type) + ": " + before + " became " + after);
                }
                loaded.load(new CompoundTag());
            } catch (Exception problem) {
                wrong.add(BuiltInRegistries.ENTITY_TYPE.getKey(type) + ": " + problem);
            }
        });
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.succeed();
    }

    /** Hit until it breaks: the load falls out, or stays in the item that one gets for it. */
    @GameTest(template = "empty", batch = "saving_vehicles")
    public static void everyVehicleGivesItsLoadBack(GameTestHelper h) {
        List<String> wrong = new ArrayList<>();
        ModRegistries.ENTITY_TYPES.getEntries().forEach(entry -> {
            Entity entity = entry.get().create(h.getLevel());
            if (entity == null) {
                return;
            }
            entity.setPos(h.absoluteVec(AT.getCenter()));
            try {
                int inside = sticks(contents(entity, true));
                if (inside == 0) {
                    return;
                }
                h.getLevel().addFreshEntity(entity);
                Player player = h.makeMockPlayer(GameType.SURVIVAL);
                player.setPos(entity.position());
                for (int i = 0; i < 40 && !entity.isRemoved(); i++) {
                    entity.invulnerableTime = 0;
                    entity.hurt(h.getLevel().damageSources().playerAttack(player), 10);
                }
                entity.discard(); // once more changes nothing
                int dropped = sweep(h).stream().map(ItemEntity::getItem).mapToInt(stack -> stack.is(Items.STICK) ? stack.getCount()
                        : stack.save(h.getLevel().registryAccess()).toString().contains("minecraft:stick") ? COUNT : 0).sum();
                if (!entity.isRemoved() || dropped != inside) {
                    wrong.add(entry.getId() + ": " + dropped + " of " + inside + (entity.isRemoved() ? "" : ", and it doesn't break"));
                }
            } catch (Exception problem) {
                wrong.add(entry.getId() + ": " + problem);
            }
            entity.discard();
        });
        h.assertTrue(wrong.isEmpty(), String.join("\n", wrong));
        h.succeed();
    }

    /** All of them, charged and filled, at the edge of a lonely piece of land. World Anchors are there to hold more. */
    @GameTest(template = "empty", batch = "saving_loads", timeoutTicks = 6000)
    public static void noBlockLoadsChunks(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ChunkPos home = new ChunkPos((h.absolutePos(AT).getX() >> 4) + 200, h.absolutePos(AT).getZ() >> 4);
        level.setChunkForced(home.x, home.z, true);
        List<Block> machines = machines().stream().filter(block -> block != ModBlocks.WORLD_ANCHOR.get()).toList();
        List<BlockPos> places = new ArrayList<>();
        Set<ChunkPos> loaded = new HashSet<>();
        Consumer<ChunkEvent.Load> watch = event -> {
            if (event.getLevel() == level && event.getChunk().getPos().getChessboardDistance(home) < 64) { // the portal of another test may still load something
                loaded.add(event.getChunk().getPos());
            }
        };
        h.startSequence().thenWaitUntil(() -> h.assertTrue(ChunkPos.rangeClosed(home, 2).allMatch(chunk -> level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null), "should be there")).thenIdle(20).thenExecute(() -> {
            // the chunk beside the forced one still ticks, and the one behind that is the last
            BlockPos corner = new ChunkPos(home.x + 1, home.z).getBlockAt(0, 0, 0);
            for (int i = 0; i < machines.size(); i++) {
                BlockPos pos = corner.offset(15 - i % 4 * 4, 3 * (i / 20), 4 * (i / 4 % 5) - (i / 4 % 5 == 4 ? 1 : 0));
                places.add(pos);
                level.setBlockAndUpdate(pos, machines.get(i).defaultBlockState());
                if (level.getBlockEntity(pos) instanceof BlockEntity machine) {
                    try {
                        contents(machine, true);
                    } catch (IllegalAccessException problem) {
                        throw new IllegalStateException(problem);
                    }
                }
            }
            NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, watch);
        }).thenIdle(600).thenExecute(() -> {
            NeoForge.EVENT_BUS.unregister(watch);
            places.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS));
            level.setChunkForced(home.x, home.z, false);
            h.assertTrue(loaded.isEmpty(), "home is " + home + ", but loaded " + loaded);
        }).thenSucceed();
    }
}
