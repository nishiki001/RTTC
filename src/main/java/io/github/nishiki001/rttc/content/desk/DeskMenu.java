package io.github.nishiki001.rttc.content.desk;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.network.PacketDistributor;

/** What is in a {@link Stock}, and a crafting grid that it fills again. Only looks while somebody has it open. */
public class DeskMenu extends MachineMenu {
    /** The button that empties the grid. */
    public static final int CLEAR = 0;
    public static final int WIDTH = 3, GRID = WIDTH * WIDTH, RESULT = GRID;
    public static final int GRID_X = 9, GRID_Y = 19, STOCK_X = 77, STOCK_Y = 19;
    /** Ticks from one look at the stores to the next. */
    private static final int LOOKS = 10;
    private static final int IN_ONE_MESSAGE = 200;
    /** As in vanilla, blocks further than one can click. */
    private static final double REACH = 4;

    private final ContainerLevelAccess access;
    private final Player player;
    private final CraftingContainer grid = new TransientCraftingContainer(this, WIDTH, WIDTH);
    private final ResultContainer result = new ResultContainer();
    /** While several places of the grid change at once. */
    private boolean busy;
    @Nullable
    private RecipeHolder<CraftingRecipe> recipe;

    // by number: on the server what the client knows, on the client what it was told
    private final List<ItemStack> kinds = new ArrayList<>();
    private final IntList counts = new IntArrayList();
    private final Object2IntMap<ItemStack> ids = new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    private DeskPayloads.Orders orders = new DeskPayloads.Orders(0, Map.of(), Optional.empty(), false);
    /** Why the last order couldn't be taken. */
    @Nullable
    private Component refusal;
    private int untilLook;
    private int updates;

    public DeskMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public DeskMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.STORE_DESK.get(), containerId);
        this.access = access;
        this.player = inventory.player;
        for (int i = 0; i < GRID; i++) {
            addSlot(new Slot(this.grid, i, GRID_X + i % WIDTH * 18, GRID_Y + i / WIDTH * 18));
        }
        addSlot(new RefilledSlot());
        addPlayerSlots(inventory, 0, STOCK_X, 122);
    }

    /** Crafts, and then puts into the grid again what was used up. */
    private final class RefilledSlot extends ResultSlot {
        RefilledSlot() {
            super(DeskMenu.this.player, DeskMenu.this.grid, DeskMenu.this.result, 0, GRID_X + 18, 85);
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            List<ItemStack> before = DeskMenu.this.grid.getItems().stream().map(ItemStack::copy).toList();
            change(() -> {
                super.onTake(player, stack);
                withStores(stores -> refill(stores, before));
            });
        }
    }

    private void refill(Stock stores, List<ItemStack> before) {
        for (int i = 0; i < GRID; i++) {
            ItemStack now = this.grid.getItem(i), was = before.get(i);
            if (!was.isEmpty() && !now.isEmpty() && !now.is(was.getItem())) { // an empty bucket
                now = stores.put(now);
                this.grid.setItem(i, now);
            }
            if (!was.isEmpty() && now.isEmpty()) {
                this.grid.setItem(i, stores.take(was, 1));
            }
        }
    }

    /** Looks for the recipe only once. */
    private void change(Runnable change) {
        this.busy = true;
        try {
            change.run();
        } finally {
            this.busy = false;
        }
        slotsChanged(this.grid);
    }

    /** On the server, and only if somebody may use them. What is done to them is shown at once. */
    private void withStores(Consumer<Stock> use) {
        this.access.execute((level, pos) -> {
            if (level instanceof ServerLevel server && level.getBlockState(pos).getBlock() instanceof Stock.Keeper keeper) {
                use.accept(keeper.stock(server, pos));
                this.untilLook = 0;
            }
        });
    }

    /** As in vanilla's crafting table. */
    @Override
    public void slotsChanged(Container container) {
        if (this.busy) {
            return;
        }
        this.access.execute((level, pos) -> {
            if (!(level instanceof ServerLevel server) || !(this.player instanceof ServerPlayer user)) {
                return;
            }
            CraftingInput input = this.grid.asCraftInput();
            this.recipe = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level, this.recipe).orElse(null);
            ItemStack made = this.recipe != null && this.result.setRecipeUsed(level, user, this.recipe) ? this.recipe.value().assemble(input, level.registryAccess()) : ItemStack.EMPTY;
            this.result.setItem(0, made.isItemEnabled(level.enabledFeatures()) ? made : ItemStack.EMPTY);
        });
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (--this.untilLook < 0) {
            this.access.execute((level, pos) -> {
                if (level instanceof ServerLevel server && level.getBlockState(pos).getBlock() instanceof Stock.Keeper keeper && this.player instanceof ServerPlayer user) {
                    show(keeper.stock(server, pos), user);
                }
            });
            this.untilLook = LOOKS;
        }
    }

    private void show(Stock stores, ServerPlayer user) {
        List<DeskPayloads.Entry> changed = new ArrayList<>();
        for (Object2IntMap.Entry<ItemStack> entry : stores.counts().object2IntEntrySet()) {
            changeTo(id(entry.getKey()), entry.getIntValue(), changed);
        }
        for (int id = 0; id < this.kinds.size(); id++) {
            if (this.counts.getInt(id) > 0 && !stores.counts().containsKey(this.kinds.get(id))) {
                changeTo(id, 0, changed);
            }
        }
        boolean orders = lookAtOrders(stores, changed);
        if (!user.isFakePlayer() && user.connection.hasChannel(DeskPayloads.Stock.TYPE)) {
            for (int i = 0; i < changed.size(); i += IN_ONE_MESSAGE) {
                PacketDistributor.sendToPlayer(user, new DeskPayloads.Stock(this.containerId, List.copyOf(changed.subList(i, Math.min(changed.size(), i + IN_ONE_MESSAGE)))));
            }
            if (orders) {
                PacketDistributor.sendToPlayer(user, this.orders);
            }
        }
    }

    private int id(ItemStack kind) {
        if (!this.ids.containsKey(kind)) {
            this.ids.put(kind, this.kinds.size());
            this.kinds.add(kind);
            this.counts.add(0);
        }
        return this.ids.getInt(kind);
    }

    /** Which kinds can be ordered, and how the order is doing. Returns whether that is something else than before. */
    private boolean lookAtOrders(Stock stores, List<DeskPayloads.Entry> changed) {
        Map<Integer, Integer> orderable = new HashMap<>();
        stores.orderable().forEach((kind, kept) -> {
            if (!this.ids.containsKey(kind)) {
                changed.add(new DeskPayloads.Entry(id(kind), kind, 0)); // the client doesn't know it yet
            }
            orderable.put(id(kind), kept);
        });
        Component running = stores.order();
        DeskPayloads.Orders before = this.orders;
        this.orders = new DeskPayloads.Orders(this.containerId, orderable, Optional.ofNullable(running != null ? running : this.refusal), running != null);
        return !this.orders.equals(before);
    }

    private void changeTo(int id, int count, List<DeskPayloads.Entry> changed) {
        if (this.counts.getInt(id) != count) {
            this.counts.set(id, count);
            changed.add(new DeskPayloads.Entry(id, this.kinds.get(id), count));
        }
    }

    /** On the client. New kinds come in the order of their numbers. */
    void update(List<DeskPayloads.Entry> changed) {
        for (DeskPayloads.Entry entry : changed) {
            if (entry.id() == this.kinds.size()) {
                this.kinds.add(entry.kind());
                this.counts.add(entry.count());
            } else if (entry.id() >= 0 && entry.id() < this.kinds.size()) {
                this.counts.set(entry.id(), entry.count());
            }
        }
        this.updates++;
    }

    void update(DeskPayloads.Orders orders) {
        this.orders = orders;
        this.updates++;
    }

    public boolean isOrderable(int id) {
        return this.orders.orderable().containsKey(id);
    }

    /** How many of that kind it keeps by itself, or 0. */
    public int kept(int id) {
        return this.orders.orderable().getOrDefault(id, 0);
    }

    /** About the order that is running or was refused; null if there is nothing to say. */
    @Nullable
    public Component orderText() {
        return this.orders.text().orElse(null);
    }

    public boolean isOrderRunning() {
        return this.orders.running();
    }

    /** On the server. Making 0 cancels what is running, whatever the kind. */
    void order(int id, int amount, boolean keep) {
        if (this.player.isSpectator() || !stillValid(this.player) || amount < 0 || (amount > 0 || keep) && (id < 0 || id >= this.kinds.size())) {
            return;
        }
        withStores(stores -> {
            this.refusal = null;
            if (keep) {
                stores.keep(this.kinds.get(id), amount);
            } else if (amount == 0) {
                stores.cancelOrder();
            } else {
                this.refusal = stores.order(this.kinds.get(id), amount);
            }
        });
    }

    /** Goes up whenever the stock changes, for the screen. */
    public int updates() {
        return this.updates;
    }

    /** How many numbers there are. Some may have a count of 0. */
    public int kinds() {
        return this.kinds.size();
    }

    public ItemStack kind(int id) {
        return this.kinds.get(id);
    }

    public int count(int id) {
        return this.counts.getInt(id);
    }

    /** A click of the player on the stock. */
    void click(int id, DeskPayloads.Action action) {
        if (this.player.isSpectator() || !stillValid(this.player)) {
            return;
        }
        ItemStack carried = getCarried();
        boolean puts = action == DeskPayloads.Action.PUT_ALL || action == DeskPayloads.Action.PUT_ONE;
        if (puts == carried.isEmpty() || !puts && (id < 0 || id >= this.kinds.size())) {
            return;
        }
        withStores(stores -> {
            switch (action) {
                case PUT_ALL -> setCarried(stores.put(carried));
                case PUT_ONE -> {
                    if (stores.put(carried.copyWithCount(1)).isEmpty()) {
                        carried.shrink(1);
                    }
                }
                case TAKE_STACK -> setCarried(stores.take(this.kinds.get(id), Integer.MAX_VALUE));
                case TAKE_HALF -> {
                    ItemStack kind = this.kinds.get(id);
                    setCarried(stores.take(kind, (Math.min(kind.getMaxStackSize(), stores.counts().getInt(kind)) + 1) / 2));
                }
                case TAKE_HOME -> {
                    ItemStack taken = stores.take(this.kinds.get(id), Integer.MAX_VALUE);
                    moveItemStackTo(taken, RESULT + 1, this.slots.size(), true);
                    giveBack(stores, taken);
                }
            }
        });
    }

    /** To the stores, or else to the player. Nothing gets lost. */
    private void giveBack(Stock stores, ItemStack stack) {
        ItemStack left = stores.put(stack);
        if (!left.isEmpty()) {
            this.player.getInventory().placeItemBackInInventory(left);
        }
    }

    private void emptyGrid(Stock stores) {
        for (int i = 0; i < GRID; i++) {
            giveBack(stores, this.grid.removeItemNoUpdate(i));
        }
    }

    /** Out of the stores, or else out of the player's inventory. What is missing stays free. */
    void fill(ResourceLocation id) {
        if (this.player.isSpectator() || !stillValid(this.player) || !(this.player.level().getRecipeManager().byKey(id).map(RecipeHolder::value).orElse(null) instanceof CraftingRecipe wanted)
                || !wanted.canCraftInDimensions(WIDTH, WIDTH)) {
            return;
        }
        change(() -> withStores(stores -> {
            emptyGrid(stores);
            List<Ingredient> ingredients = wanted.getIngredients();
            int width = wanted instanceof ShapedRecipe shaped ? shaped.getWidth() : WIDTH;
            for (int i = 0; i < Math.min(GRID, ingredients.size()); i++) {
                Ingredient ingredient = ingredients.get(i);
                if (!ingredient.isEmpty()) {
                    this.grid.setItem(i / width * WIDTH + i % width, one(stores, ingredient));
                }
            }
        }));
    }

    private ItemStack one(Stock stores, Ingredient ingredient) {
        ItemStack kind = stores.most(ingredient);
        ItemStack taken = kind.isEmpty() ? ItemStack.EMPTY : stores.take(kind, 1);
        if (taken.isEmpty()) {
            for (ItemStack stack : this.player.getInventory().items) {
                if (ingredient.test(stack)) {
                    return stack.split(1);
                }
            }
        }
        return taken;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != CLEAR) {
            return false;
        }
        change(() -> withStores(this::emptyGrid));
        return true;
    }

    /** What the player has goes into the stores; the client only learns of it. The result is made until there is a stack of it. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (index == RESULT) {
            ItemStack kind = slot.getItem().copy();
            for (int made = kind.getCount(); slot.hasItem() && ItemStack.isSameItemSameComponents(slot.getItem(), kind) && made <= kind.getMaxStackSize(); made += kind.getCount()) {
                if (!craft(player, slot)) {
                    break;
                }
            }
        } else if (slot.hasItem()) {
            withStores(stores -> {
                ItemStack left = stores.put(slot.getItem());
                if (index < GRID) {
                    moveItemStackTo(left, RESULT + 1, this.slots.size(), true);
                }
                slot.setByPlayer(left);
            });
        }
        return ItemStack.EMPTY;
    }

    /** Once, into the player's inventory, as vanilla does it. */
    private boolean craft(Player player, Slot slot) {
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (!moveItemStackTo(stack, RESULT + 1, this.slots.size(), true)) {
            return false;
        }
        slot.onQuickCraft(stack, before);
        slot.onTake(player, stack);
        if (!stack.isEmpty()) {
            player.drop(stack, false);
        }
        return true;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.busy = true; // nobody needs the result any more
        withStores(stores -> {
            for (int i = 0; i < GRID; i++) {
                this.grid.setItem(i, stores.put(this.grid.getItem(i)));
            }
        });
        this.access.execute((level, pos) -> clearContainer(player, this.grid));
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate((level, pos) -> level.getBlockState(pos).getBlock() instanceof Stock.Keeper && player.canInteractWithBlock(pos, REACH), true);
    }
}
