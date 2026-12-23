package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fills slowly from the cables and gives it away quickly. The cables bring the power, so it doesn't tick. */
public class ChargingPadBlockEntity extends BlockEntity implements Panelled, Described {
    /** In J, and in W: what comes in, and what goes out. */
    public static final int CAPACITY = 200_000, WATTS_IN = 10_000, WATTS_OUT = 20_000;

    private final EnergyStore energy = new EnergyStore(CAPACITY, WATTS_IN / 20.0);
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    public ChargingPadBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHARGING_PAD.get(), pos, state);
    }

    /** What they get in {@link ChargingPadBlock#INTERVAL} ticks. Returns whether there was anything to charge. */
    boolean charge(List<Player> players) {
        int most = (int) Math.min(this.energy.energy(), WATTS_OUT / 20.0 * ChargingPadBlock.INTERVAL), left = most;
        for (Player player : players) {
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
                left -= EnergyItem.charge(inventory.getItem(slot), left);
            }
        }
        if (left == most) {
            return false;
        }
        this.energy.use(most - left);
        setChanged();
        this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.15F, 1 + (float) (1 - this.energy.energy() / CAPACITY) * 0.8F);
        return true;
    }

    @Override
    public Component describe() {
        return EnergyItem.describe((int) this.energy.energy(), CAPACITY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(this.energy);
    }
}
