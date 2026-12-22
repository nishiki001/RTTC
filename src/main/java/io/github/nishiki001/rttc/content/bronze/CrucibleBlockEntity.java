package io.github.nishiki001.rttc.content.bronze;

import net.minecraft.world.level.block.entity.BlockEntityType;
import io.github.nishiki001.rttc.registry.ModMenus;
import io.github.nishiki001.rttc.hearth.HearthBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Makes an {@link AlloyingRecipe}. The fire slowly gets as hot as its bellows allow, and only two of them make metal melt.
 * When they stop, for example in a lull, it stays hot for a while; when it has cooled down, the work waits.
 */
public class CrucibleBlockEntity extends HearthBlockEntity {
    public static final int METAL_1 = 0, METAL_2 = 1, FUEL = 2, OUTPUT = 3, SLOTS = 4;
    public static final int TICKS_PER_ALLOY = 800; // 40 s
    /** The bellows must be this fast, in rad/s. */
    public static final int BELLOWS_SPEED = 2;
    /** In °C. The thermometer goes up to MAX_HEAT, which takes steam. */
    public static final int COLD = 20, MELTING = 1000, MAX_HEAT = 1400;
    /** How hot it gets without bellows, with one and with two. */
    protected static final int[] HEAT = {600, 800, 1200};
    private static final int HEATING = 2, COOLING = 1; // °C a tick

    private final RecipeManager.CachedCheck<AlloyingRecipe.Input, AlloyingRecipe> recipes = RecipeManager.createCheck(ModRecipes.ALLOYING.get());
    private int heat = COLD;

    public CrucibleBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.CRUCIBLE.get(), pos, state, TICKS_PER_ALLOY, false);
    }

    protected CrucibleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int ticks, boolean steam) {
        super(type, pos, state, 2, ticks, steam);
    }

    protected ItemStack result(AlloyingRecipe recipe) {
        return recipe.result();
    }

    /** How hot this tick of fire can make it, in the end. */
    protected int hottest(int bellows) {
        return HEAT[Math.min(bellows, HEAT.length - 1)];
    }

    private AlloyingRecipe.Input input() {
        return new AlloyingRecipe.Input(getItem(METAL_1), getItem(METAL_2));
    }

    @Override
    protected ItemStack result() {
        AlloyingRecipe.Input input = input();
        if (this.level == null || input.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return this.recipes.getRecipeFor(input, this.level).map(r -> result(r.value())).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void consume() {
        AlloyingRecipe.Input input = input();
        this.recipes.getRecipeFor(input, this.level).ifPresent(r -> r.value().take(input));
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return this.level != null && AlloyingRecipe.accepts(this.level, this, slot, stack);
    }

    @Override
    protected void tickLit(int bellows) {
        int target = hottest(bellows);
        this.heat = this.heat < target ? Math.min(target, this.heat + HEATING) : Math.max(target, this.heat - COOLING);
        burn(this.heat >= MELTING ? 1 : 0);
        showHeat();
    }

    @Override
    protected void tickUnlit() {
        if (this.heat > COLD) {
            this.heat -= COOLING;
            this.level.blockEntityChanged(this.worldPosition);
            showHeat();
        }
    }

    private void showHeat() {
        boolean hot = isLit() && this.heat >= MELTING;
        if (getBlockState().getValue(CrucibleBlock.HOT) != hot) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(CrucibleBlock.HOT, hot), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    @Override
    public int heat() {
        return this.heat;
    }

    @Override
    public int airSpeed() {
        return BELLOWS_SPEED;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrucibleMenu(ModMenus.CRUCIBLE.get(), containerId, inventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("heat", this.heat);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.heat = Math.max(COLD, tag.getInt("heat"));
    }
}
