package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.AirSupply;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Stokable;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Looks now and then for the fire behind the air hatch in front, and blows while it burns. */
public class BellowsBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 100;
    private static final int STROKE = 40; // ticks up and down

    private final AirSupply air = new AirSupply();
    private boolean burning;
    private int needsSpeed; // in rad/s, if the shafts are too slow for the fire, or 0
    private long lastTick;
    private int stroke, lastStroke; // client only

    public BellowsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BELLOWS.get(), pos, state);
    }

    @Override
    public int demand() {
        return this.burning && this.needsSpeed == 0 && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        if (this.air.problem() != null) {
            return this.air.problem();
        }
        if (this.needsSpeed > 0) {
            return Component.translatable("message.rttc.bellows.too_slow", this.needsSpeed);
        }
        return this.burning ? null : Component.translatable("message.rttc.bellows.unlit");
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        Stokable target = this.air.target(level, this.worldPosition, getBlockState().getValue(BellowsBlock.FACING));
        this.burning = target != null && target.isBurning();
        KineticNetwork network = this.burning ? KineticNetworks.at(level, this.worldPosition) : null;
        int speed = network == null ? 0 : network.sourceSpeed();
        this.needsSpeed = speed > 0 && speed < target.airSpeed() ? target.airSpeed() : 0;
        boolean blowing = this.needsSpeed == 0 && network != null && network.isTurning();
        if (blowing) {
            target.blow();
        }
        if (getBlockState().getValue(BellowsBlock.BLOWING) != blowing) {
            level.setBlock(this.worldPosition, getBlockState().setValue(BellowsBlock.BLOWING, blowing), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    void clientTick() {
        this.lastStroke = this.stroke;
        if (getBlockState().getValue(BellowsBlock.BLOWING)) {
            if (++this.stroke == STROKE / 2) {
                BlockPos pos = this.worldPosition;
                this.level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS,
                        0.15F, 0.6F, false);
            } else if (this.stroke >= STROKE) {
                this.stroke = 0;
                this.lastStroke = -1;
            }
        }
    }

    /** How open it is, from 0 to 1, for the renderer. */
    public float open(float partialTick) {
        return 0.5F + 0.5F * Mth.cos(Mth.TWO_PI * Mth.lerp(partialTick, this.lastStroke, this.stroke) / STROKE);
    }
}
