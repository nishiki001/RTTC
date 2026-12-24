package io.github.nishiki001.rttc.content.workbench;

import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;

/** Only thinks when something in its grid changes, and needs no power while something is missing. */
public class WorkbenchBlockEntity extends GathererBlockEntity implements MenuProvider, Linkable {
    public static final int POWER = 200;
    /** Ticks for one craft at 1 rad/s. */
    public static final int WORK = 80;

    /** What the screen says. */
    public enum Status {
        NO_RECIPE, MISSING, BLOCKED, NO_POWER, WORKING
    }

    /** What one craft makes and takes, with each kind only once. Without tools that stay in the grid: those a player puts in. */
    public record Pattern(ItemStack result, List<ItemStack> needs) {}

    static final int DATA_PROGRESS = 0, DATA_STATUS = 1, DATA_SIZE = 2;

    public final PatternGrid grid = new PatternGrid() {
        @Override
        public void setChanged() {
            super.setChanged();
            WorkbenchBlockEntity.this.changed = true;
            WorkbenchBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(WorkbenchBlockEntity.this, player);
        }
    };
    /** What the remembered pattern makes, to look at. */
    final SimpleContainer preview = new SimpleContainer(1);
    private final RecipeManager.CachedCheck<CraftingInput, CraftingRecipe> recipes = RecipeManager.createCheck(RecipeType.CRAFTING);
    private boolean changed = true, ready;
    private int progress;
    private Status status = Status.NO_RECIPE;
    /** Of what it remembers, or null if that makes nothing. */
    @Nullable
    private Pattern pattern;
    /** The crafting port that brings its ingredients. */
    @Nullable
    private GlobalPos target;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == DATA_PROGRESS ? WorkbenchBlockEntity.this.progress : (problem() != null ? Status.BLOCKED : WorkbenchBlockEntity.this.status).ordinal();
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public WorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORKBENCH.get(), pos, state, POWER);
    }

    @Override
    protected boolean isReady() {
        return this.ready;
    }

    @Override
    protected void work(ServerLevel level) {
        if (!this.ready) {
            this.progress = 0;
            this.status = this.preview.isEmpty() ? Status.NO_RECIPE : Status.MISSING;
            return;
        }
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        this.status = speed == 0 ? Status.NO_POWER : Status.WORKING;
        this.progress += speed;
        if (this.progress >= WORK) {
            this.progress = 0;
            craft(level);
        }
    }

    @Override
    protected void look(ServerLevel level) {
        if (!this.changed) {
            return;
        }
        this.changed = false;
        CraftingInput input = CraftingInput.of(PatternGrid.WIDTH, PatternGrid.WIDTH, this.grid.memory.getItems());
        CraftingRecipe recipe = this.recipes.getRecipeFor(input, level).map(RecipeHolder::value).orElse(null);
        this.preview.setItem(0, recipe == null ? ItemStack.EMPTY : recipe.assemble(input, level.registryAccess()));
        this.pattern = this.preview.isEmpty() ? null : new Pattern(this.preview.getItem(0).copy(), needs(input, recipe));
        this.ready = !this.preview.isEmpty() && this.grid.isFilled();
    }

    private static List<ItemStack> needs(CraftingInput input, CraftingRecipe recipe) {
        List<ItemStack> needs = new ArrayList<>(), left = recipe.getRemainingItems(input);
        for (int i = 0; i < input.size(); i++) {
            ItemStack item = input.getItem(i);
            if (item.isEmpty() || left.get(i).is(item.getItem())) {
                continue;
            }
            needs.stream().filter(need -> ItemStack.isSameItemSameComponents(need, item)).findFirst().ifPresentOrElse(need -> need.grow(1), () -> needs.add(item.copyWithCount(1)));
        }
        return needs;
    }

    @Nullable
    public Pattern pattern() {
        return this.pattern;
    }

    @Nullable
    @Override
    public GlobalPos target() {
        return this.target;
    }

    @Override
    public void setTarget(@Nullable GlobalPos target) {
        this.target = target;
        setChanged();
    }

    @Override
    public boolean fits(Linkable other) {
        return !(other instanceof WorkbenchBlockEntity) && other.fits(this);
    }

    private void craft(ServerLevel level) {
        CraftingInput.Positioned placed = CraftingInput.ofPositioned(PatternGrid.WIDTH, PatternGrid.WIDTH, this.grid.getItems());
        CraftingInput input = placed.input();
        RecipeHolder<CraftingRecipe> recipe = this.recipes.getRecipeFor(input, level).orElse(null);
        ItemStack result = recipe == null ? ItemStack.EMPTY : recipe.value().assemble(input, level.registryAccess());
        this.changed = true; // also when a recipe is gone after a reload
        if (result.isEmpty() || !result.isItemEnabled(level.enabledFeatures())) {
            this.ready = false;
            return;
        }
        result.onCraftedBySystem(level);
        List<ItemStack> made = new ArrayList<>(List.of(result));
        List<ItemStack> left = recipe.value().getRemainingItems(input);
        for (int i = 0; i < left.size(); i++) {
            int slot = (placed.top() + i / input.width()) * PatternGrid.WIDTH + placed.left() + i % input.width();
            this.grid.removeItem(slot, 1);
            ItemStack rest = left.get(i);
            if (!rest.isEmpty() && this.grid.getItem(slot).isEmpty() && rest.is(this.grid.memory.getItem(slot).getItem())) {
                this.grid.setItem(slot, rest); // a tool that is used again
            } else {
                made.add(rest);
            }
        }
        put(level, made);
        level.playSound(null, this.worldPosition, SoundEvents.CRAFTER_CRAFT, SoundSource.BLOCKS, 0.5F, 1);
        setChanged();
    }

    @Override
    public void dropContents() {
        super.dropContents();
        Containers.dropContents(this.level, this.worldPosition, this.grid);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        this.changed = true; // the recipes may be others since a reload
        return new WorkbenchMenu(id, inventory, this.grid, this.preview, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.grid.save(tag, registries);
        tag.putInt("progress", this.progress);
        if (this.target != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.target).ifSuccess(pos -> tag.put("target", pos));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.grid.load(tag, registries);
        this.progress = tag.getInt("progress");
        this.target = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("target")).result().orElse(null);
        this.changed = true;
    }
}
