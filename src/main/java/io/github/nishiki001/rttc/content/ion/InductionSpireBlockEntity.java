package io.github.nishiki001.rttc.content.ion;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Charges what players carry, through walls. It keeps some charge in reserve, and only takes power while that isn't full. */
public class InductionSpireBlockEntity extends TerminalMachineBlockEntity {
    /** In blocks, around its middle. */
    public static final int RADIUS = 64;
    public static final int WATTS = 100_000;
    /** In J: what one round takes, and what is left of that. */
    static final int ROUND = 100_000, YIELD = 75_000;
    /** In J. */
    static final int CAPACITY = 20 * YIELD;
    private static final int INTERVAL = 10, SPARKS = 3;

    private int charge;
    /** Whether somebody got something the last time. */
    private boolean gives;

    public InductionSpireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDUCTION_SPIRE.get(), pos, state, InductionSpireBlock.PATTERN, WATTS, 0, 0);
    }

    int charge() {
        return this.charge;
    }

    public boolean gives() {
        return this.gives;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        return this.charge + YIELD <= CAPACITY;
    }

    @Override
    protected double round() {
        return ROUND;
    }

    @Override
    protected void finish(ServerLevel level) {
        this.charge += YIELD;
        contentsChanged();
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % INTERVAL == 0) {
            give(level, level.players());
        }
    }

    /** As much as it could bring in through its walls in that time, for all of them together. */
    void give(ServerLevel level, List<? extends Player> players) {
        int most = isWhole() ? Math.min(this.charge, WATTS / ROUND * YIELD * INTERVAL / 20) : 0, left = most;
        Vec3 middle = Vec3.atCenterOf(this.worldPosition.relative(facing().getOpposite(), InductionSpireBlock.TO_MIDDLE));
        for (Player player : players) {
            if (left == 0) {
                break;
            }
            if (!player.isAlive() || player.isSpectator() || !player.position().closerThan(middle, RADIUS)) {
                continue;
            }
            int given = EnergyItem.chargeAll(player, left);
            if (given > 0) {
                left -= given;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(0.5), player.getZ(), SPARKS, 0.4, 0.5, 0.4, 0);
            }
        }
        if (left < most) {
            this.charge -= most - left;
            contentsChanged();
            setChanged();
        }
        if (this.gives != left < most) {
            this.gives = left < most;
            show();
        }
    }

    @Override
    public Component describe() {
        String key = "message.rttc.induction_spire";
        return this.charge + YIELD > CAPACITY ? Component.translatable(key + ".ready", RADIUS) : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.gauge(Panel.Look.ENERGY, () -> (double) this.charge / CAPACITY, () -> Component.translatable("gui.rttc.induction_spire.charge", this.charge / 1000, CAPACITY / 1000));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charge", this.charge);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.charge = tag.getInt("charge");
        this.gives = tag.getBoolean("gives");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("gives", this.gives);
        return tag;
    }
}
