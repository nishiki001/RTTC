package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Every two seconds it calls two animals that would like to breed. When both are here, they eat. The rest is up to them, as if a player had fed them. */
public class FeedingTroughBlockEntity extends BlockEntity implements Described {
    /** How far animals come from, and how many of a kind may be there before it stops. */
    public static final int RANGE = 8, MOST = 16;
    private static final int INTERVAL = 40, PAIR = 2;
    private static final double NEAR = 2.5, WALK = 1.1;

    /** Feed only goes in, except for whoever breaks it. */
    public final ItemStackHandler feed = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Tags.Items.ANIMAL_FOODS);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };

    public FeedingTroughBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FEEDING_TROUGH.get(), pos, state);
    }

    private void changed() {
        setChanged();
        boolean filled = !this.feed.getStackInSlot(0).isEmpty();
        if (this.level != null && !this.level.isClientSide && getBlockState().getValue(FeedingTroughBlock.FILLED) != filled) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(FeedingTroughBlock.FILLED, filled), Block.UPDATE_CLIENTS);
        }
    }

    void serverTick(ServerLevel level) {
        ItemStack stack = this.feed.getStackInSlot(0);
        if (stack.getCount() < PAIR || Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) != 0) {
            return;
        }
        for (List<Animal> herd : herds(level, stack)) {
            List<Animal> pair = herd.size() < MOST ? pair(herd) : List.of();
            if (pair.isEmpty()) {
                continue;
            }
            if (pair.stream().allMatch(this::isHere)) {
                pair.forEach(animal -> animal.setInLove(null));
                this.feed.setStackInSlot(0, stack.copyWithCount(stack.getCount() - PAIR));
                level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.6F, 0.8F);
                return;
            }
            Vec3 here = Vec3.atBottomCenterOf(this.worldPosition);
            pair.stream().filter(animal -> !isHere(animal)).forEach(animal -> animal.getNavigation().moveTo(here.x, here.y, here.z, WALK));
        }
    }

    /** All animals around that eat this, by kind. Wild cats, wolves and horses don't breed. */
    private List<List<Animal>> herds(ServerLevel level, ItemStack stack) {
        Map<EntityType<?>, List<Animal>> herds = new HashMap<>();
        for (Animal animal : level.getEntitiesOfClass(Animal.class, new AABB(this.worldPosition).inflate(RANGE, 2, RANGE), a -> a.isAlive() && a.isFood(stack))) {
            if (!(animal instanceof TamableAnimal pet && !pet.isTame()) && !(animal instanceof AbstractHorse horse && !horse.isTamed())) {
                herds.computeIfAbsent(animal.getType(), type -> new ArrayList<>()).add(animal);
            }
        }
        return List.copyOf(herds.values());
    }

    /** The two closest ones that are ready, or none. */
    private List<Animal> pair(List<Animal> herd) {
        List<Animal> pair = herd.stream().filter(animal -> animal.getAge() == 0 && animal.canFallInLove()).sorted(Comparator.comparingDouble(this::far)).limit(PAIR).toList();
        return pair.size() < PAIR ? List.of() : pair;
    }

    private double far(Animal animal) {
        return animal.distanceToSqr(Vec3.atBottomCenterOf(this.worldPosition));
    }

    private boolean isHere(Animal animal) {
        return far(animal) <= NEAR * NEAR;
    }

    @Override
    public Component describe() {
        ItemStack stack = this.feed.getStackInSlot(0);
        if (stack.isEmpty()) {
            return Component.translatable("message.rttc.feeding_trough.empty");
        }
        boolean crowded = this.level instanceof ServerLevel server && herds(server, stack).stream().anyMatch(herd -> herd.size() >= MOST);
        return Component.translatable("message.rttc.feeding_trough." + (crowded ? "crowded" : "filled"), stack.getCount(), stack.getHoverName(), MOST);
    }

    void dropContents() {
        Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.feed.getStackInSlot(0));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("feed", this.feed.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.feed.deserializeNBT(registries, tag.getCompound("feed"));
    }
}
