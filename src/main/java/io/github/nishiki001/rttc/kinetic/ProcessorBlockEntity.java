package io.github.nishiki001.rttc.kinetic;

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

/** One input, one output and the work between them, for every {@link ProcessorBlock}. A machine only adds its recipes and numbers. */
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
        super(type, pos, state, ticks, sound);
        this.recipes = RecipeManager.createCheck(recipes);
        this.power = power;
        this.minSpeed = minSpeed;
    }

    /** For multiblocks: whether nothing is missing. Asked every tick. */
    protected boolean isWhole() {
        return true;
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
        return getItem(OUTPUT).isEmpty() || hasRoom() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    void serverTick() {
        this.lastTick = this.level.getGameTime();
        if (!getItem(OUTPUT).isEmpty() && --this.ejectIn <= 0) {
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
        ItemStack output = getItem(OUTPUT), rest = this.ejector.eject(level, getBlockState().getValue(ProcessorBlock.FACING), output);
        if (rest.getCount() != output.getCount()) {
            setItem(OUTPUT, rest);
        }
    }
}
