package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.registry.ModAttachments;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

/** Carries electricity, see {@link ElectricNetwork}. Without insulation it hurts to touch while it does. */
public class CableBlock extends PipeShapeBlock {
    public static final ResourceKey<DamageType> SHOCK = ResourceKey.create(Registries.DAMAGE_TYPE, RTTC.id("shock"));

    private final boolean insulated;
    /** What it connects to, apart from cables that connect to the same. */
    final BlockCapability<ElectricPort, @Nullable Direction> ports;

    public CableBlock(boolean insulated, Properties properties) {
        this(insulated, ElectricPort.CAPABILITY, properties);
    }

    public CableBlock(boolean insulated, BlockCapability<ElectricPort, @Nullable Direction> ports, Properties properties) {
        super(insulated ? 3 : 2, ports, properties);
        this.insulated = insulated;
        this.ports = ports;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(p -> new CableBlock(this.insulated, this.ports, p));
    }

    /** Whether power gets through. */
    protected boolean carries(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof CableBlock cable && cable.ports == this.ports;
    }

    /** Also when it only connects differently. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.ELECTRIC_NETWORKS).changed(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server && !(newState.getBlock() instanceof CableBlock)) { // else onPlace does it
            server.getData(ModAttachments.ELECTRIC_NETWORKS).changed(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!this.insulated && level instanceof ServerLevel server && entity instanceof LivingEntity && entity.invulnerableTime == 0
                && entity.getBoundingBox().intersects(state.getShape(EmptyBlockGetter.INSTANCE, pos).bounds().move(pos).inflate(0.05))) {
            ElectricNetwork network = ElectricNetworks.at(server, pos);
            if (network != null && network.isLive()) {
                entity.hurt(level.damageSources().source(SHOCK), network.voltage() == Voltage.LOW ? 1 : 6);
            }
        }
    }

    /** Says how it is doing, like everything on a shaft. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            ElectricNetwork network = ElectricNetworks.at(server, pos);
            if (network != null) {
                player.displayClientMessage(network.describe(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
