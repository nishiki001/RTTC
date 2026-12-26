package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.content.farming.Trees;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Goes over its field one place after another, a few times a second, so that a large field costs no more than a small one: it only takes longer. */
public class CultivatorBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, EnergyHatchOwner, Described, MenuProvider {
    private int energyHatches;
    public enum State { NO_PLAN, INCOMPLETE, OFF, NO_POWER, FULL, NO_SEEDS, NO_SOIL, NO_WATER, RUNNING;
        boolean works() {
            return ordinal() >= FULL.ordinal();
        }
    }

    /** In J: for helping a place to grow, for planting or harvesting, and for each log and each leaf of a tree. */
    static final int GROW = 100, ACTION = 300;
    private static final int LOG = 500, LEAF = 50;
    /** As much as one visit can take. */
    private static final int NEEDED = 10 * ACTION;
    private static final int SECOND = 20;
    private static final int DROPS = 5; // out of each diffuser, every second
    /** In mB, for helping a place to grow. */
    static final int WATER = 6;
    /** In random ticks. */
    static final int WATERED = 2;
    public static final int CAPACITY = 8 * FluidType.BUCKET_VOLUME;
    /** So many places grow better with one fertilizer. */
    static final int FED = 100;
    /** So many mulch are worth one fertilizer, in the grid as well. */
    public static final int MULCHES = 4;
    private static final int LEAVES = 4; // at once
    private static final int BEES = 6000; // ticks for which they help after they were seen
    static final int DATA_ENERGY = 0, DATA_WATER = 1, DATA_STATE = 2, DATA_FED = 3, DATA_WIDTH = 4, DATA_PROBLEMS = 5, DATA_PICKED = 6, DATA_PLANS = 7, DATA_SIZE = DATA_PLANS + Field.QUARTERS;
    static final int PERCENT = 100;

    public final CultivatorInventory items = new CultivatorInventory(this::setChanged);
    public final IItemHandler outside = new CultivatorInventory.Outside(this.items);
    public final SavedTank water = new SavedTank(this, CAPACITY, f -> f.is(FluidTags.WATER));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water);
    private final int[] next = new int[Field.QUARTERS]; // places
    private int turn; // the quarter that was last
    /** By quarter: harvest that had no room. That quarter isn't harvested until it is gone, the others go on. */
    private final List<List<ItemStack>> waiting = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    private final boolean[] lacksSeeds = new boolean[Field.QUARTERS];
    /** By quarter: how many places in a row were no good for what is planned there. */
    private final int[] barren = new int[Field.QUARTERS];
    /** By quarter: what is left of the tree it fells there, from the trunk up, then the leaves. Taken from the end. */
    private final List<LongArrayList> trees = List.of(new LongArrayList(), new LongArrayList(), new LongArrayList(), new LongArrayList());
    private int fed;
    private boolean dry, sprayed;
    private long beesSeen = Long.MIN_VALUE / 2;
    private State state = State.NO_PLAN;
    @Nullable
    private Tower tower; // null while it isn't complete
    private int size; // of the last complete one
    private boolean looked, off;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_ENERGY -> (int) (PERCENT * energy.energy() / energy.capacity());
                case DATA_WATER -> PERCENT * water.getFluidAmount() / CAPACITY;
                case DATA_STATE -> state.ordinal();
                case DATA_FED -> Math.min(PERCENT, PERCENT * fed / fertilizerLasts());
                case DATA_WIDTH -> Field.width(Math.max(1, size));
                case DATA_PROBLEMS -> problems();
                case DATA_PICKED -> picked();
                default -> BuiltInRegistries.ITEM.getId(items.plan(index - DATA_PLANS));
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public CultivatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CULTIVATOR.get(), pos, state, new EnergyStore(20_000, 20_000));
    }

    /** Two bits for every quarter: no seeds, no room. */
    private int problems() {
        int problems = 0;
        for (int i = 0; i < Field.QUARTERS; i++) {
            problems |= (this.lacksSeeds[i] && this.items.plan(i) != Items.AIR && this.items.getStackInSlot(i).isEmpty() ? 1 : 0) << 2 * i | (this.waiting.get(i).isEmpty() ? 0 : 2) << 2 * i;
        }
        return problems;
    }

    /** One bit for every quarter whose trees are picked. */
    private int picked() {
        int picked = 0;
        for (int i = 0; i < Field.QUARTERS; i++) {
            picked |= this.items.kind(i) == Plan.ORCHARD ? 1 << i : 0;
        }
        return picked;
    }

    @Override
    public void serverTick() {
        long time = this.level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
        boolean look = time % SECOND == 0 || !this.looked; // at once after loading
        int speed = this.tower == null ? 1 : this.tower.speed();
        int visits = (int) ((time + 1) * speed / Tower.INTERVAL - time * speed / Tower.INTERVAL);
        if (!look && visits == 0) {
            return;
        }
        this.state = step((ServerLevel) this.level, look, visits);
        if (getBlockState().getValue(CultivatorBlock.LIT) != this.state.works()) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(CultivatorBlock.LIT, this.state.works()));
        }
    }

    private boolean hasPlan() {
        for (int i = 0; i < Field.QUARTERS; i++) {
            if (this.items.plan(i) != Items.AIR) {
                return true;
            }
        }
        return false;
    }

    private State step(ServerLevel level, boolean look, int visits) {
        for (int i = 0; look && i < Field.QUARTERS; i++) {
            hasRoom(i); // or tries again
        }
        if (look) {
            look(level);
        }
        if (!hasPlan()) {
            return State.NO_PLAN;
        }
        if (this.tower == null) {
            return State.INCOMPLETE;
        }
        findEnergyHatches(level);
        if (this.off) {
            return State.OFF;
        }
        if (this.energy.energy() < NEEDED) {
            return State.NO_POWER;
        }
        for (int i = 0; visits > 0 && i < Field.QUARTERS; i++) {
            if (isFelling(i) && hasRoom(i)) {
                cutTree(level, i);
                break;
            }
        }
        for (int i = 0; i < visits && this.energy.energy() >= NEEDED; i++) {
            visitNext(level);
        }
        int problems = problems();
        return (problems & 0b10101010) != 0 ? State.FULL : (problems & 0b01010101) != 0 ? State.NO_SEEDS : hasNoSoil() ? State.NO_SOIL : this.dry ? State.NO_WATER : State.RUNNING;
    }

    /** After a whole round without a place for its plants, a quarter is not worth much. */
    private boolean hasNoSoil() {
        for (int i = 0; i < Field.QUARTERS; i++) {
            if (this.items.plan(i) != Items.AIR && this.barren[i] > Field.width(this.size) * Field.width(this.size) / Field.QUARTERS) {
                return true;
            }
        }
        return false;
    }

    /** Once a second. */
    void look(ServerLevel level) {
        Direction facing = getBlockState().getValue(CultivatorBlock.FACING);
        this.looked = true;
        int size = CultivatorBlock.sizeAt(level, this.worldPosition, facing, this.size);
        this.tower = size == 0 ? null : Tower.read(level, this.worldPosition, facing, size);
        this.off = level.hasNeighborSignal(this.worldPosition);
        if (this.tower == null) {
            return;
        }
        this.size = size;
        for (BlockPos pos : this.tower.hatches()) {
            if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        }
        findEnergyHatches(level);
        if (this.sprayed) {
            this.sprayed = false;
            spray(level, facing);
        }
    }

    private void findEnergyHatches(ServerLevel level) {
        this.energyHatches = 0;
        for (BlockPos pos : this.tower.hatches()) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity hatch) {
                hatch.connect(this);
                this.energyHatches++;
            }
        }
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    /** Drops out of the grates all around. */
    private void spray(ServerLevel level, Direction facing) {
        int width = Field.towerWidth(this.size);
        double wall = width / 2.0 + 0.1;
        Vec3 middle = Vec3.atCenterOf(Field.of(this.worldPosition, facing, this.size).middle()).add(0, CultivatorBlock.DIFFUSERS, 0);
        if (width % 2 == 0) { // the middle is at its corner
            middle = middle.subtract(Vec3.atLowerCornerOf(facing.getOpposite().getNormal().offset(facing.getOpposite().getClockWise().getNormal())).scale(0.5));
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            level.sendParticles(ParticleTypes.FALLING_WATER, middle.x + side.getStepX() * wall, middle.y, middle.z + side.getStepZ() * wall, DROPS * width,
                    side.getStepX() == 0 ? width / 4.0 : 0, 0.15, side.getStepZ() == 0 ? width / 4.0 : 0, 0);
        }
    }

    private void visitNext(ServerLevel level) {
        Field field = Field.of(this.worldPosition, getBlockState().getValue(CultivatorBlock.FACING), this.size);
        for (int i = 0; i < Field.QUARTERS; i++) {
            this.turn = (this.turn + 1) % Field.QUARTERS;
            if (this.items.plan(this.turn) != Items.AIR) {
                do {
                    this.next[this.turn] = (this.next[this.turn] + 1) % field.places();
                } while (field.isInTower(this.next[this.turn]));
                visit(level, field, this.turn, this.next[this.turn]);
                return;
            }
        }
    }

    /** The next visit is there. */
    void startAt(int quarter, int place) {
        this.next[quarter] = place - 1;
        this.turn = quarter - 1;
    }

    void visit(ServerLevel level, Field field, int quarter, int place) {
        Plan plan = this.items.kind(quarter);
        if (plan != null && this.items.plan(quarter) instanceof BlockItem seed) {
            this.barren[quarter] = new FieldWork(level, this, field, quarter, seed, plan).visit(place) ? 0 : this.barren[quarter] + 1;
        }
    }

    // for the work in the field

    void seeBees() {
        this.beesSeen = this.level.getGameTime();
    }

    /** For a crown, of which more can be ripe than a visit has power for. */
    boolean canPick(int quarter) {
        return this.energy.energy() >= ACTION && hasRoom(quarter);
    }

    boolean hasSeeds(int quarter) {
        return !(this.lacksSeeds[quarter] = this.items.getStackInSlot(quarter).isEmpty());
    }

    void useSeed(int quarter) {
        this.items.extractItem(quarter, 1, false);
    }

    /** Whether all of the harvest so far found its place. */
    boolean hasRoom(int quarter) {
        List<ItemStack> left = this.waiting.get(quarter);
        if (!left.isEmpty()) {
            List<ItemStack> again = List.copyOf(left);
            left.clear();
            store(quarter, again);
        }
        return left.isEmpty();
    }

    void store(int quarter, List<ItemStack> harvest) {
        for (ItemStack stack : harvest) {
            ItemStack rest = stack.isEmpty() ? stack : this.items.store(quarter, stack);
            if (!rest.isEmpty()) {
                this.waiting.get(quarter).add(rest);
            }
        }
        setChanged();
    }

    private int fertilizerLasts() {
        return this.tower != null && this.tower.aciditySensor() ? 2 * FED : FED;
    }

    /** Gives a place water and fertilizer. Returns how many random ticks that is worth. */
    int feed() {
        int amount = this.tower.hygrometer() ? WATER / 2 : WATER;
        this.dry = this.water.getFluidAmount() < amount;
        if (this.dry) {
            return 0;
        }
        this.water.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        this.energy.use(GROW);
        this.sprayed = true;
        int growth = WATERED;
        if (this.level.getGameTime() - this.beesSeen < BEES) {
            growth++;
        }
        if (this.fed == 0) {
            ItemStack eaten = this.items.extractItem(CultivatorInventory.FERTILIZER, 1, false);
            this.fed = eaten.isEmpty() ? 0 : eaten.is(ModItems.MULCH) ? fertilizerLasts() / MULCHES : fertilizerLasts();
        }
        if (this.fed > 0) {
            this.fed--;
            growth += 2;
        }
        return growth;
    }

    boolean isFelling(int quarter) {
        return !this.trees.get(quarter).isEmpty();
    }

    void fell(int quarter, LongArrayList tree) {
        this.trees.get(quarter).clear();
        this.trees.get(quarter).addAll(tree);
        setChanged();
    }

    /** A log or a few leaves. */
    private void cutTree(ServerLevel level, int quarter) {
        LongArrayList tree = this.trees.get(quarter);
        for (int i = 0; i < LEAVES && !tree.isEmpty(); i++) {
            BlockPos pos = BlockPos.of(tree.removeLong(tree.size() - 1));
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            boolean log = state != null && state.is(BlockTags.LOGS);
            if (log || state != null && Trees.isGrown(state)) { // somebody else may have been here
                List<ItemStack> drops = Digging.take(level, pos, state, ItemStack.EMPTY);
                if (drops != null) {
                    this.energy.use(log ? LOG : LEAF);
                    store(quarter, drops);
                }
            }
            if (log) {
                break;
            }
        }
        setChanged();
    }

    void dropContents() {
        for (int i = 0; i < this.items.getSlots(); i++) {
            Block.popResource(this.level, this.worldPosition, this.items.getStackInSlot(i));
        }
        this.waiting.forEach(left -> left.forEach(stack -> Block.popResource(this.level, this.worldPosition, stack)));
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.cultivator." + this.state.name().toLowerCase(Locale.ROOT));
    }

    State state() {
        return this.state;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return this.tower != null && this.tower.hatches().contains(hatch) ? this.inlet : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return this.tower != null && this.tower.hatches().contains(hatch) ? this.outside : null;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        look((ServerLevel) this.level);
        return new CultivatorMenu(id, inventory, this.items, this.data, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.putIntArray("next", this.next);
        tag.putInt("fed", this.fed);
        for (int i = 0; i < Field.QUARTERS; i++) {
            tag.putLongArray("tree" + i, this.trees.get(i).toLongArray());
        }
        ListTag all = new ListTag();
        for (List<ItemStack> left : this.waiting) {
            ListTag list = new ListTag();
            left.forEach(stack -> list.add(stack.save(registries)));
            all.add(list);
        }
        tag.put("waiting", all);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        this.water.readFromNBT(registries, tag.getCompound("water"));
        int[] places = tag.getIntArray("next");
        System.arraycopy(places, 0, this.next, 0, Math.min(places.length, this.next.length));
        this.fed = tag.getInt("fed");
        ListTag all = tag.getList("waiting", Tag.TAG_LIST);
        for (int i = 0; i < Field.QUARTERS; i++) {
            this.trees.get(i).clear();
            this.trees.get(i).addAll(LongArrayList.wrap(tag.getLongArray("tree" + i)));
            List<ItemStack> left = this.waiting.get(i);
            left.clear();
            all.getList(i).forEach(t -> ItemStack.parse(registries, t).ifPresent(left::add));
        }
    }
}
