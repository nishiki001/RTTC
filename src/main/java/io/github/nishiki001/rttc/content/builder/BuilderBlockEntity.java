package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.content.electric.AreaMachineBlockEntity;
import io.github.nishiki001.rttc.content.qsd.ExportPortBlockEntity;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Goes through a plan three times: first the whole blocks, then what is attached to them, then what was attached to that. Blocks that it has no items for are left
 * out; when it is through, it waits for one of them and begins again. What stands in the way stays there.
 */
public class BuilderBlockEntity extends AreaMachineBlockEntity {
    private static final int ROUNDS = 3;

    private ItemStack blueprint = ItemStack.EMPTY;
    /** What the last blueprint said, so that the file is only looked up once. */
    @Nullable
    private Plan plan;
    /** How many items the last round would have needed, and how many there were: one slab isn't enough for a double one. */
    private record Lack(int needed, int had) {}

    private final Map<Item, Lack> missing = new LinkedHashMap<>();
    /** Places where something else is. */
    private int taken;

    public BuilderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BUILDER.get(), pos, state);
    }

    ItemStack blueprint() {
        return this.blueprint;
    }

    /** Returns the one that was in it. */
    ItemStack insert(ItemStack stack) {
        ItemStack before = this.blueprint;
        this.blueprint = stack;
        this.plan = null;
        beginAgain();
        return before;
    }

    private void beginAgain() {
        this.missing.clear();
        this.taken = 0;
        restart();
    }

    /** Turned with a wrench, it builds somewhere else. */
    @Override
    public void setBlockState(BlockState state) {
        boolean turned = state.getValue(BuilderBlock.FACING) != getBlockState().getValue(BuilderBlock.FACING);
        super.setBlockState(state);
        if (turned) {
            beginAgain();
        }
    }

    private Direction ahead() {
        return getBlockState().getValue(BuilderBlock.FACING).getOpposite();
    }

    /** Right behind the machine, which is at the middle of its front edge and on the lowest layer. */
    @Nullable
    @Override
    public BoundingBox area() {
        Blueprint size = this.blueprint.get(ModDataComponents.BLUEPRINT);
        if (size == null) {
            return null;
        }
        Direction ahead = ahead(), right = ahead.getClockWise();
        BlockPos left = this.worldPosition.relative(ahead).relative(right, -(size.width() - 1) / 2);
        return BoundingBox.fromCorners(left, left.relative(right, size.width() - 1).relative(ahead, size.depth() - 1).above(size.height() - 1));
    }

    @Override
    protected long steps(BoundingBox area) {
        return (long) ROUNDS * area.getXSpan() * area.getYSpan() * area.getZSpan();
    }

    @Override
    protected Step step(ServerLevel level, BoundingBox area, int number) {
        if (this.plan == null) {
            this.plan = Plan.read(level.getServer(), this.blueprint.get(ModDataComponents.BLUEPRINT));
            if (this.plan == null) {
                return Step.WAIT;
            }
        }
        int round = number / this.plan.size();
        if (round >= ROUNDS) {
            return finish(level);
        }
        int place = number % this.plan.size(), layer = this.plan.width * this.plan.depth;
        BlockState block = this.plan.block(place);
        if (block.isAir()) {
            return Step.NEXT;
        }
        Direction ahead = ahead();
        BlockPos pos = Plan.at(area, ahead, place % this.plan.width, place / layer, place % layer / this.plan.width);
        if (level.isOutsideBuildHeight(pos)) {
            return Step.NEXT;
        }
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return Step.WAIT;
        }
        BlockState there = chunk.getBlockState(pos);
        if (there.is(block.getBlock())) {
            return Step.NEXT;
        }
        if (!there.canBeReplaced()) {
            this.taken += round == ROUNDS - 1 ? 1 : 0;
            return Step.NEXT;
        }
        block = block.rotate(Plan.turn(Direction.NORTH, ahead));
        if (round == 0 && !block.isCollisionShapeFullBlock(level, pos)) {
            return Step.NEXT;
        }
        return build(level, pos, block, round == ROUNDS - 1);
    }

    private Step build(ServerLevel level, BlockPos pos, BlockState block, boolean last) {
        BlockPos second = secondHalf(pos, block);
        if (second == null) {
            block = Block.updateFromNeighbourShapes(block, level, pos); // fences and stairs join
        } else if (level.isOutsideBuildHeight(second) || BlockNetworks.loadedChunk(level, second) == null || !level.getBlockState(second).canBeReplaced()) {
            return Step.NEXT;
        }
        if (block.isAir() || !block.canSurvive(level, pos) || block.getBlock() instanceof FallingBlock && FallingBlock.isFree(level.getBlockState(pos.below()))) {
            return Step.NEXT;
        }
        Item item = block.getBlock().asItem();
        int cost = Plan.cost(block);
        Lack lack = this.missing.get(item);
        int had = lack == null || lack.had >= cost ? take(level, item, cost, true) : lack.had; // often it is still missing
        if (had < cost) {
            this.missing.put(item, new Lack((lack == null ? 0 : lack.needed) + (last ? cost : 0), had));
            return Step.NEXT;
        }
        if (!isFree(level, pos, block) || second != null && !isFree(level, second, block)) {
            return Step.WAIT;
        }
        if (second != null ? !Digging.placePair(level, pos, block, second) : !Digging.place(level, pos, block)) {
            return Step.NEXT; // not allowed here
        }
        if (second == null) {
            block.getBlock().setPlacedBy(level, pos, block, null, new ItemStack(item)); // repeaters look whether they get a signal
        }
        take(level, item, cost, false);
        if (lack != null) {
            this.missing.put(item, new Lack(lack.needed, lack.had - cost));
        }
        return Step.ACTED;
    }

    /** Where the other half of a door, bed or tall flower goes; null for everything else. */
    @Nullable
    private static BlockPos secondHalf(BlockPos pos, BlockState block) {
        return block.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) ? pos.above() : block.getBlock() instanceof BedBlock ? pos.relative(block.getValue(BedBlock.FACING)) : null;
    }

    /** At the end: done, or once more if there is something now that was missing before. */
    private Step finish(ServerLevel level) {
        if (this.missing.isEmpty()) {
            return Step.DONE;
        }
        this.waits = Wait.BLOCKS;
        for (Map.Entry<Item, Lack> lack : this.missing.entrySet()) {
            int had = lack.getValue().had;
            if (take(level, lack.getKey(), had + 1, true) > had) {
                this.missing.clear();
                this.taken = 0;
                this.next = 0;
                return Step.WAIT;
            }
        }
        order(level);
        return Step.WAIT;
    }

    /** Has a quantum storage beside it make the first missing thing that it can, unless it is busy. */
    private void order(ServerLevel level) {
        for (Direction side : Direction.values()) {
            Stock stock = storage(level, side);
            if (stock == null || stock.order() != null) {
                continue;
            }
            Object2IntMap<ItemStack> kinds = stock.orderable();
            for (Map.Entry<Item, Lack> lack : this.missing.entrySet()) {
                ItemStack kind = new ItemStack(lack.getKey());
                int amount = lack.getValue().needed - lack.getValue().had;
                if (amount > 0 && kinds.containsKey(kind) && stock.order(kind, amount) == null) {
                    return;
                }
            }
        }
    }

    /** Behind an export port on that side, if there is one. */
    @Nullable
    private Stock storage(ServerLevel level, Direction side) {
        BlockPos pos = this.worldPosition.relative(side);
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockEntity(pos) instanceof ExportPortBlockEntity port ? port.stock(level) : null;
    }

    /** From the inventories and quantum storages around it, but nothing that has something inside. Returns how many it got. */
    private int take(ServerLevel level, Item item, int count, boolean simulate) {
        int got = 0;
        for (Direction side : Direction.values()) {
            IItemHandler inventory = this.inventories.at(level, side);
            for (int slot = 0; inventory != null && slot < inventory.getSlots() && got < count; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.is(item) && stack.isComponentsPatchEmpty()) {
                    got += inventory.extractItem(slot, count - got, simulate).getCount();
                }
            }
            Stock stock = got < count ? storage(level, side) : null;
            if (stock != null) {
                ItemStack kind = new ItemStack(item);
                got += simulate ? Math.min(count - got, stock.counts().getInt(kind)) : stock.take(kind, count - got).getCount();
            }
        }
        return got;
    }

    @Override
    public Component describe() {
        BoundingBox area = area();
        if (area == null) {
            return Component.translatable("message.rttc.builder.no_blueprint");
        }
        if (this.level instanceof ServerLevel server && Plan.read(server.getServer(), this.blueprint.get(ModDataComponents.BLUEPRINT)) == null) {
            return Component.translatable("message.rttc.builder.lost");
        }
        Component doing = doing(area);
        if (this.waits == Wait.BLOCKS && !this.missing.isEmpty() && !getBlockState().getValue(BuilderBlock.POWERED)) {
            Map.Entry<Item, Lack> first = this.missing.entrySet().iterator().next();
            Component needs = Component.translatable("item.rttc.blueprint.need", first.getValue().needed, first.getKey().getDescription());
            doing = this.missing.size() == 1 ? Component.translatable("message.rttc.builder.needs", needs) : Component.translatable("message.rttc.builder.needs_more", needs, this.missing.size() - 1);
        }
        if (this.taken > 0) {
            doing = Component.translatable("message.rttc.builder.taken", doing, this.taken);
        }
        return Component.translatable("message.rttc.filler.status", getBlockState().getBlock().getName(), area.getXSpan(), area.getZSpan(), doing);
    }

    @Override
    protected void saveArea(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveArea(tag, registries);
        if (!this.blueprint.isEmpty()) {
            tag.put("blueprint", this.blueprint.save(registries));
        }
    }

    /** It begins again at the first block, because it forgets what was missing. What is there already takes no time. */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.blueprint = ItemStack.parseOptional(registries, tag.getCompound("blueprint"));
        this.plan = null;
        this.next = 0;
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.button("gui.rttc.panel.take_blueprint", player -> player.getInventory().placeItemBackInInventory(insert(ItemStack.EMPTY)));
    }
}
