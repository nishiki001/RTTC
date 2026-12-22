package io.github.nishiki001.rttc.content.leather;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Water, tanning agent, hides and leather. Sealed, it needs power and works for {@link #TICKS}; when the shafts stop for longer than a moment,
 * it starts over, but nothing in it is lost. Only the sealed vat ticks.
 */
public class AgitatedVatBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 200;
    public static final int TICKS = 12000; // 10 min at 1 rad/s
    public static final int BUCKETS = 4;
    /** What one bucket of water with one tanning agent is good for. */
    public static final int HIDES_PER_BUCKET = 4;
    public static final int AGENT = 0, HIDES = 1, RESULT = 2, SLOTS = 3;
    /** Ticks without power that are forgiven, for example when a shaft is changed or the world has just loaded. */
    static final int GRACE = 60;
    private static final float DEGREES_PER_TICK = 14;

    private final RecipeManager.CachedCheck<SingleRecipeInput, TanningRecipe> recipes = RecipeManager.createCheck(ModRecipes.TANNING.get());
    private int progress, stopped;
    private long lastTick;
    private float angle, lastAngle; // client only

    /** For buckets, pumps and pipes; closed while sealed. */
    public final FluidTank tank = new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER)) {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isSealed() ? 0 : super.fill(resource, action);
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return isSealed() ? FluidStack.EMPTY : super.drain(amount, action);
        }

        @Override
        protected void onContentsChanged() {
            changed();
        }
    };

    /** For hoppers and pipes: agent and hides go in, only the result comes out, and nothing while sealed. */
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !isSealed() && switch (slot) {
                case AGENT -> stack.is(ModTags.TANNING_AGENTS);
                case HIDES -> recipe(stack).isPresent();
                default -> false;
            };
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == AGENT ? BUCKETS : BUCKETS * HIDES_PER_BUCKET;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == RESULT && !isSealed() ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };

    public AgitatedVatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AGITATED_VAT.get(), pos, state);
    }

    private void changed() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private Optional<TanningRecipe> recipe(ItemStack stack) {
        return stack.isEmpty() || this.level == null ? Optional.empty()
                : this.recipes.getRecipeFor(new SingleRecipeInput(stack), this.level).map(r -> r.value());
    }

    public boolean isSealed() {
        return getBlockState().getValue(AgitatedVatBlock.SEALED);
    }

    /** Whole buckets. */
    private int water() {
        return this.tank.getFluidAmount() / FluidType.BUCKET_VOLUME;
    }

    /** How many hides the water and tanning agent are enough for, of those that are in it. */
    private int batch() {
        return Math.min(this.items.getStackInSlot(HIDES).getCount(), HIDES_PER_BUCKET * Math.min(water(), this.items.getStackInSlot(AGENT).getCount()));
    }

    boolean canSeal() {
        return !hasResult() && batch() > 0;
    }

    void setSealed(boolean sealed) {
        this.progress = 0;
        this.stopped = 0;
        this.lastTick = 0;
        this.level.setBlock(this.worldPosition, getBlockState().setValue(AgitatedVatBlock.SEALED, sealed), Block.UPDATE_ALL);
        this.level.playSound(null, this.worldPosition, sealed ? SoundEvents.BARREL_CLOSE : SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.7F, 0.8F);
        setChanged();
    }

    boolean hasResult() {
        return !this.items.getStackInSlot(RESULT).isEmpty();
    }

    ItemStack takeResult() {
        return this.items.extractItem(RESULT, this.items.getSlotLimit(RESULT), false);
    }

    /** Puts in what fits and returns the rest. The handler may keep the stack it is given, so it gets a copy. */
    ItemStack insert(ItemStack stack, boolean simulate) {
        return this.items.insertItem(HIDES, this.items.insertItem(AGENT, stack.copy(), simulate), simulate);
    }

    void dropContents(Level level, BlockPos pos) {
        for (int slot = 0; slot < SLOTS; slot++) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.items.getStackInSlot(slot));
        }
    }

    @Override
    public int demand() {
        return isSealed() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return isSealed() ? null : Component.translatable(canSeal() ? "message.rttc.agitated_vat.ready" : "message.rttc.agitated_vat.open",
                water(), BUCKETS, this.items.getStackInSlot(AGENT).getCount(), this.items.getStackInSlot(HIDES).getCount());
    }

    @Nullable
    @Override
    public Component details() {
        if (!isSealed() || !(this.level instanceof ServerLevel server)) {
            return null;
        }
        KineticNetwork network = KineticNetworks.at(server, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        return speed == 0 ? null : Component.translatable("message.rttc.agitated_vat.working", 100 * this.progress / TICKS,
                Mth.positiveCeilDiv(TICKS - this.progress, speed * 20 * 60));
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        if (speed == 0) {
            if (this.progress > 0 && (network == null || network.isComplete()) && ++this.stopped > GRACE) {
                this.progress = 0;
                level.playSound(null, this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 0.6F);
                setChanged();
            }
            return;
        }
        this.stopped = 0;
        this.progress += speed;
        level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        if (this.progress >= TICKS) {
            finish();
        }
    }

    /** Uses only as much water and tanning agent as it took, and takes the lid off. */
    private void finish() {
        int hides = batch();
        ItemStack made = recipe(this.items.getStackInSlot(HIDES)).map(r -> r.getResultItem(this.level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
        setSealed(false);
        if (made.isEmpty() || hides == 0) { // the recipe is gone since a reload
            return;
        }
        int buckets = Mth.positiveCeilDiv(hides, HIDES_PER_BUCKET);
        made.setCount(Math.min(made.getMaxStackSize(), made.getCount() * hides));
        this.tank.setFluid(this.tank.getFluid().copyWithAmount(this.tank.getFluidAmount() - buckets * FluidType.BUCKET_VOLUME));
        this.items.setStackInSlot(AGENT, less(AGENT, buckets));
        this.items.setStackInSlot(HIDES, less(HIDES, hides));
        this.items.setStackInSlot(RESULT, made);
    }

    private ItemStack less(int slot, int used) {
        ItemStack stack = this.items.getStackInSlot(slot);
        return stack.copyWithCount(stack.getCount() - used);
    }

    void clientTick() {
        this.lastAngle = this.angle;
        if (getBlockState().getValue(KineticPart.TURNING)) {
            this.angle += DEGREES_PER_TICK;
            if (this.angle >= 360) {
                this.angle -= 360;
                this.lastAngle -= 360;
            }
        }
    }

    /** Of the propeller, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return Mth.lerp(partialTick, this.lastAngle, this.angle);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        this.tank.writeToNBT(registries, tag);
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        this.tank.readFromNBT(registries, tag);
        this.progress = tag.getInt("progress");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
