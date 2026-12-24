package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.content.bees.HiveBlock;
import io.github.nishiki001.rttc.content.farming.OddCropBlock;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.farming.RiceEarsBlock;
import io.github.nishiki001.rttc.content.farming.Trees;
import io.github.nishiki001.rttc.content.orchard.FruitLeavesBlock;
import io.github.nishiki001.rttc.content.orchard.TeaBushBlock;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.network.BlockNetworks;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluids;

/** One visit of the Cultivator at one place of its field. It only touches plants, and soil that is free. */
final class FieldWork {
    /** How far below and above the controller plants may stand, so that a field can have a step. */
    private static final int STEP = 1;
    private static final int CROWN = 2, CROWN_HEIGHT = 4; // of our fruit trees
    private static final int MAX_TRUNK = 30;
    /** A tree that grows needs these chunks. */
    private static final int TREE_REACH = 8;
    private static final int PICKED = 1; // the age of a sweet berry bush without berries

    private final ServerLevel level;
    private final CultivatorBlockEntity machine;
    private final Field field;
    private final int quarter;
    private final BlockItem seed;
    private final Plan plan;
    private int growth = -1; // not asked for yet

    FieldWork(ServerLevel level, CultivatorBlockEntity machine, Field field, int quarter, BlockItem seed, Plan plan) {
        this.level = level;
        this.machine = machine;
        this.field = field;
        this.quarter = quarter;
        this.seed = seed;
        this.plan = plan;
    }

    /** Returns whether something of the plan grows there or could, if there are seeds. */
    boolean visit(int place) {
        BlockPos column = this.field.place(this.quarter, place), free = null;
        boolean plants = this.plan.hasTrees() ? this.field.isForTree(place) : this.plan != Plan.STEMS || !this.field.isFreeRow(place);
        for (int y = STEP; y >= -STEP - 1; y--) {
            BlockPos pos = column.above(y);
            BlockState state = state(pos);
            if (state == null) {
                return true; // who knows
            }
            if (state.getBlock() instanceof HiveBlock) {
                if (state.getValue(HiveBlock.BUSY)) {
                    this.machine.seeBees();
                }
                return false;
            }
            if (!state.canBeReplaced()) {
                return tend(pos, state, plants) || plants && free != null && plant(free, state);
            }
            free = y >= -STEP ? pos : null;
        }
        return false;
    }

    /** Null where nothing is loaded. */
    @Nullable
    private BlockState state(BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(this.level, pos);
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    /** Whether that is a plant. */
    private boolean tend(BlockPos pos, BlockState state, boolean plants) {
        if (this.plan.hasTrees()) {
            if (plants && state.is(BlockTags.LOGS)) {
                BlockPos trunk = pos; // we come from above
                for (int i = 0; i <= 2 * STEP && state(trunk.below()).is(BlockTags.LOGS); i++) {
                    trunk = trunk.below();
                }
                if (this.plan == Plan.FOREST) {
                    fell(trunk);
                } else {
                    tendCrown(trunk);
                }
                return true;
            }
            if (plants && state.getBlock() instanceof SaplingBlock) {
                if (this.level.hasChunksAt(pos.offset(-TREE_REACH, 0, -TREE_REACH), pos.offset(TREE_REACH, 0, TREE_REACH))) {
                    grow(pos);
                }
                if (isWide()) {
                    plantWide(pos);
                }
                return true;
            }
            return false;
        }
        switch (state.getBlock()) {
            case RiceBlock rice -> {
                BlockPos ears = pos.above();
                BlockState above = state(ears);
                if (!(above.getBlock() instanceof RiceEarsBlock crop)) {
                    grow(pos);
                } else if (!crop.isMaxAge(above)) {
                    grow(ears);
                } else {
                    take(ears, above);
                }
            }
            case RiceEarsBlock ears -> {
                BlockState below = state(pos.below());
                return tend(pos.below(), below, plants);
            }
            case CropBlock crop when crop.isMaxAge(state) -> cut(pos, state);
            case NetherWartBlock wart when state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE -> cut(pos, state);
            case CropBlock crop -> grow(pos);
            case NetherWartBlock wart -> grow(pos);
            case StemBlock stem -> grow(pos);
            case AttachedStemBlock stem -> {}
            case TeaBushBlock tea when state.getValue(TeaBushBlock.AGE) < TeaBushBlock.MAX_AGE -> grow(pos);
            case TeaBushBlock tea -> {
                if (mayPick(pos, state)) {
                    picked(tea.pick(state, this.level, pos));
                }
            }
            case SweetBerryBushBlock bush when state.getValue(SweetBerryBushBlock.AGE) < SweetBerryBushBlock.MAX_AGE -> grow(pos);
            case SweetBerryBushBlock bush -> {
                if (mayPick(pos, state)) {
                    this.level.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, PICKED), Block.UPDATE_CLIENTS);
                    picked(List.of(new ItemStack(Items.SWEET_BERRIES, 2 + this.level.random.nextInt(2))));
                }
            }
            default -> {
                if (state.is(Blocks.SUGAR_CANE)) {
                    tendCane(pos);
                } else if (this.plan == Plan.STEMS && hangsOnStem(pos)) {
                    take(pos, state);
                } else {
                    return false;
                }
            }
        }
        return true;
    }

    /** A melon or pumpkin that somebody has put there for decoration doesn't. */
    private boolean hangsOnStem(BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState stem = state(pos.relative(side));
            if (stem != null && stem.getBlock() instanceof AttachedStemBlock && stem.getValue(AttachedStemBlock.FACING) == side.getOpposite()) {
                return true;
            }
        }
        return false;
    }

    /** The lowest one stays. We come from above, so this may be the second one. */
    private void tendCane(BlockPos pos) {
        BlockPos root = pos;
        for (int i = 0; i < 3 && state(root.below()).is(Blocks.SUGAR_CANE); i++) {
            root = root.below();
        }
        BlockPos top = root;
        while (state(top.above()).is(Blocks.SUGAR_CANE)) {
            top = top.above();
        }
        if (top.equals(root)) {
            grow(root);
        }
        for (; !top.equals(root); top = top.below()) {
            take(top, state(top));
        }
    }

    /** Whether it could. */
    private boolean take(BlockPos pos, BlockState state) {
        List<ItemStack> drops = this.machine.hasRoom(this.quarter) ? Digging.take(this.level, pos, state, ItemStack.EMPTY) : null;
        if (drops == null) {
            return false;
        }
        picked(drops);
        return true;
    }

    private boolean mayPick(BlockPos pos, BlockState state) {
        return this.machine.canPick(this.quarter) && Digging.isAllowed(this.level, pos, state);
    }

    private void picked(List<ItemStack> harvest) {
        this.machine.energy.use(CultivatorBlockEntity.ACTION);
        this.machine.store(this.quarter, harvest);
    }

    private void cut(BlockPos pos, BlockState state) {
        if (take(pos, state)) {
            plant(pos, state(pos.below()));
        }
    }

    /** Returns whether the ground is right. */
    private boolean plant(BlockPos pos, BlockState soil) {
        BlockState planted = this.seed.getBlock().defaultBlockState();
        boolean needsField = this.plan == Plan.STEMS || planted.getBlock() instanceof RiceBlock
                || (planted.getBlock() instanceof OddCropBlock odd ? odd.needsField() : planted.getBlock() instanceof CropBlock);
        boolean tillable = soil.is(Blocks.DIRT) || soil.is(Blocks.GRASS_BLOCK);
        if (!(planted.getBlock() instanceof RiceBlock ? state(pos).getFluidState().isSourceOfType(Fluids.WATER) && state(pos.above()).isAir() : state(pos).getFluidState().isEmpty())
                || !(needsField && tillable) && !planted.canSurvive(this.level, pos)) {
            return false;
        }
        if (!this.machine.hasSeeds(this.quarter)) {
            return true;
        }
        if (needsField && tillable) {
            if (!Digging.place(this.level, pos.below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE))) {
                return true;
            }
            this.machine.energy.use(CultivatorBlockEntity.ACTION);
        }
        if (isWide()) {
            plantWide(pos);
        } else {
            put(pos, planted);
        }
        return true;
    }

    private void put(BlockPos pos, BlockState planted) {
        if (this.machine.hasSeeds(this.quarter) && planted.canSurvive(this.level, pos) && Digging.place(this.level, pos, planted)) {
            this.machine.useSeed(this.quarter);
            this.machine.energy.use(CultivatorBlockEntity.ACTION);
            this.level.playSound(null, pos, planted.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.5F, 1);
        }
    }

    /** Only four of them grow. */
    private boolean isWide() {
        return this.seed.getBlock() == Blocks.DARK_OAK_SAPLING;
    }

    private void plantWide(BlockPos first) {
        int x = this.field.contains(first.east()) ? 1 : -1, z = this.field.contains(first.south()) ? 1 : -1;
        for (BlockPos pos : BlockPos.betweenClosed(first, first.offset(x, 0, z))) {
            BlockState state = state(pos);
            if (state != null && state.canBeReplaced() && state.getFluidState().isEmpty()) {
                put(pos.immutable(), this.seed.getBlock().defaultBlockState());
            }
        }
    }

    /** What was fertilizer and water becomes random ticks. Nothing for a plant that waits for the night. */
    private void grow(BlockPos pos) {
        if (state(pos).getBlock() instanceof OddCropBlock odd && !odd.canGrow(this.level, pos)) {
            return;
        }
        if (this.growth < 0) {
            this.growth = this.machine.feed();
            if (this.growth > 0) {
                this.level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
            }
        }
        BlockPos soil = pos.below();
        BlockState ground = state(soil);
        if (this.growth > 0 && ground != null && ground.getBlock() instanceof FarmBlock && ground.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
            this.level.setBlock(soil, ground.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
        }
        for (int i = 0; i < this.growth; i++) {
            BlockState state = state(pos);
            if (state.isRandomlyTicking()) {
                state.randomTick(this.level, pos, this.level.random);
            }
        }
    }

    private void tendCrown(BlockPos trunk) {
        for (BlockPos pos : BlockPos.betweenClosed(trunk.offset(-CROWN, 1, -CROWN), trunk.offset(CROWN, CROWN_HEIGHT, CROWN))) {
            BlockState state = state(pos);
            if (state != null && state.getBlock() instanceof FruitLeavesBlock leaves) {
                if (FruitLeavesBlock.isGrowing(state, pos)) {
                    grow(pos.immutable());
                } else if (state.getValue(FruitLeavesBlock.STAGE) == FruitLeavesBlock.RIPE && mayPick(pos.immutable(), state)) {
                    picked(leaves.pick(state, this.level, pos.immutable()));
                }
            }
        }
    }

    private void fell(BlockPos trunk) {
        if (!this.machine.isFelling(this.quarter)) {
            LongArrayList tree = Trees.find(this.level, trunk);
            addTrunks(tree);
            this.machine.fell(this.quarter, tree);
        }
    }

    /** If branches of two trees touch, both are felled. The lower trunk of the other one belongs to it, or it would stay as a post. */
    private void addTrunks(LongArrayList tree) {
        LongSet parts = new LongOpenHashSet(tree);
        for (int quarter = 0; quarter < Field.QUARTERS && !tree.isEmpty(); quarter++) {
            if (this.machine.items.kind(quarter) != Plan.FOREST) {
                continue;
            }
            for (int place = 0; place < this.field.places(); place++) {
                if (!this.field.isForTree(place)) {
                    continue;
                }
                BlockPos column = this.field.place(quarter, place), lowest = null;
                for (int y = -STEP; y <= MAX_TRUNK && lowest == null; y++) {
                    lowest = parts.contains(column.above(y).asLong()) ? column.above(y) : null;
                }
                if (lowest == null) {
                    continue;
                }
                for (BlockPos pos = lowest.below(); state(pos) != null && state(pos).is(BlockTags.LOGS); pos = pos.below()) {
                    tree.add(0, pos.asLong());
                }
            }
        }
    }
}
