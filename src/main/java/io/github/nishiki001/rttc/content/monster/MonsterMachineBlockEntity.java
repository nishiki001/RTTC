package io.github.nishiki001.rttc.content.monster;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Works once a second. Unlike a spawner it doesn't need a player or the dark, only much power. */
public class MonsterMachineBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 4000;
    /** For one monster. */
    public static final int SECONDS = 10;
    /** From one item. */
    public static final int MONSTERS = 4;
    /** No more of a kind so close. */
    public static final int MOST = 8, AROUND = 8;
    private static final int INTERVAL = 20, REACH = 3, TRIES = 12;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    /** Pipes and hoppers only put something in. */
    public final ItemStackHandler bait = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return MonsterBait.of(stack) != null;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** What it is making, how many of them are left from that item, and the seconds spent on the next one. */
    @Nullable
    private EntityType<?> monster;
    private int left, done;

    public MonsterMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MONSTER_MACHINE.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            second(level);
        }
    }

    void second(ServerLevel level) {
        if (problem() != null) {
            return;
        }
        if (this.done < SECONDS) {
            this.energy.use(WATTS);
            this.done++;
            setChanged();
        }
        if (this.done < SECONDS) {
            return;
        }
        if (this.left == 0) {
            ItemStack stack = this.bait.getStackInSlot(0);
            this.monster = MonsterBait.of(stack);
            if (this.monster == null) {
                return; // a data pack has changed its mind
            }
            this.left = MONSTERS;
            this.bait.setStackInSlot(0, stack.copyWithCount(stack.getCount() - 1));
        }
        if (this.monster != null && spawn(level, this.monster)) {
            this.done = 0;
            this.left--;
            setChanged();
        }
    }

    /** Somewhere around it with a floor. False if there is no room, or enough of them. */
    private boolean spawn(ServerLevel level, EntityType<?> type) {
        if (level.getEntities(type, new AABB(this.worldPosition).inflate(AROUND), Entity::isAlive).size() >= MOST) {
            return false;
        }
        RandomSource random = level.random;
        for (int i = 0; i < TRIES; i++) {
            BlockPos pos = this.worldPosition.offset(random.nextInt(2 * REACH + 1) - REACH, random.nextInt(3) - 1, random.nextInt(2 * REACH + 1) - REACH);
            AABB room = type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            if (level.isLoaded(pos) && level.noCollision(room) && !level.noCollision(room.move(0, -1, 0)) && type.spawn(level, pos, MobSpawnType.SPAWNER) != null) {
                level.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 20, 0.3, 0.5, 0.3, 0);
                level.playSound(null, pos, SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 0.6F, 0.7F);
                return true;
            }
        }
        return false;
    }

    ItemStack takeBait() {
        ItemStack stack = this.bait.getStackInSlot(0);
        this.bait.setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    @Nullable
    private String problem() {
        return this.level.getDifficulty() == Difficulty.PEACEFUL ? "peaceful" : this.left == 0 && this.bait.getStackInSlot(0).isEmpty() ? "no_bait"
                : this.level.hasNeighborSignal(this.worldPosition) ? "stopped" : this.done < SECONDS && this.energy.energy() < WATTS ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        EntityType<?> next = this.left > 0 ? this.monster : MonsterBait.of(this.bait.getStackInSlot(0));
        return problem == null && next != null ? Component.translatable("message.rttc.monster_machine." + (this.done < SECONDS ? "running" : "crowded"), next.getDescription())
                : Component.translatable("message.rttc.monster_machine." + (problem == null ? "no_bait" : problem));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("bait", this.bait.serializeNBT(registries));
        if (this.monster != null && this.left > 0) {
            tag.putString("monster", EntityType.getKey(this.monster).toString());
            tag.putInt("left", this.left);
        }
        tag.putInt("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bait.deserializeNBT(registries, tag.getCompound("bait"));
        this.monster = EntityType.byString(tag.getString("monster")).orElse(null);
        this.left = this.monster == null ? 0 : tag.getInt("left");
        this.done = tag.getInt("done");
    }
}
