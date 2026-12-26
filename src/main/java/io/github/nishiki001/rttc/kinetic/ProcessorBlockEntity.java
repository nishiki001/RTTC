package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** One input, one output or more, and the work between them, for every {@link ProcessorBlock}. A machine only adds its recipes and numbers. */
public abstract class ProcessorBlockEntity<R extends ProcessingRecipe> extends RecipeMachineBlockEntity implements KineticMachine {
    private final int power, minSpeed;
    private final RecipeManager.CachedCheck<SingleRecipeInput, R> recipes;
    private int ejectIn;
    private long lastTick;
    private boolean tooSlow, whole;
    private final Ejector ejector = new Ejector(this);

    /** For machines that work at any speed. */
    protected ProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, SoundEvent sound) {
        this(type, pos, state, recipes, power, ticks, 1, sound);
    }

    /** power in Nm; ticks for one result at 1 rad/s; minSpeed in rad/s, below which it does nothing. */
    protected ProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, int minSpeed,
            SoundEvent sound) {
        this(type, pos, state, recipes, power, ticks, minSpeed, 1, sound);
    }

    /** outputs is how many different things a recipe can give. */
    protected ProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, int minSpeed, int outputs,
            SoundEvent sound) {
        super(type, pos, state, ticks, outputs, sound);
        this.recipes = RecipeManager.createCheck(recipes);
        this.power = power;
        this.minSpeed = minSpeed;
    }

    /** For multiblocks: whether nothing is missing. Asked every tick. */
    protected boolean isWhole() {
        return true;
    }

    /** Whether it throws out what it made at its front. Only the crudest ones do; from the others a pipe or a hopper takes it. */
    protected boolean throwsOut() {
        return false;
    }

    /** Called every tick in which it gets on with an item. */
    protected void working(ServerLevel level) {}

    /** Always, because it always turns; unless it can't work at all. */
    @Override
    public int demand() {
        return !this.tooSlow && this.whole && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.power : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component problem() {
        if (this.tooSlow) {
            return Component.translatable("message.rttc.kinetic.too_slow", this.minSpeed);
        }
        return hasRoom() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    void serverTick() {
        this.lastTick = this.level.getGameTime();
        if (throwsOut() && hasOutput() && --this.ejectIn <= 0) {
            this.ejectIn = Ejector.INTERVAL;
            eject((ServerLevel) this.level);
        }
        this.whole = isWhole();
        if (this.minSpeed > 1) {
            KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
            int speed = network == null ? 0 : network.sourceSpeed();
            this.tooSlow = speed > 0 && speed < this.minSpeed;
        }
        if (this.tooSlow || !this.whole || !canWork()) {
            return;
        }
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        if (speed > 0) {
            working((ServerLevel) this.level);
            advance(speed);
        }
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return find(this.recipes, stack);
    }

    private void eject(ServerLevel level) {
        for (int slot = OUTPUT; slot < getContainerSize(); slot++) {
            ItemStack output = getItem(slot);
            if (!output.isEmpty()) {
                ItemStack rest = this.ejector.eject(level, getBlockState().getValue(ProcessorBlock.FACING), output);
                if (rest.getCount() != output.getCount()) {
                    setItem(slot, rest);
                }
            }
        }
    }

    private boolean hasOutput() {
        for (int slot = OUTPUT; slot < getContainerSize(); slot++) {
            if (!getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** For those that are {@link io.github.nishiki001.rttc.machine.Panelled}; the crudest ones have no screen. */
    public void panel(Panel panel) {
        panel.shaft(this).machine(this, this::progress);
    }
}
