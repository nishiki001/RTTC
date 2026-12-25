package io.github.nishiki001.rttc.content.jammer;

import io.github.nishiki001.rttc.content.moon.AuraBlock;
import io.github.nishiki001.rttc.content.moon.AuraBlockEntity;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

/** Nothing jumps from one place to another around it. With a redstone signal it is off. Unlike other auras it doesn't need a player nearby: an enderman farm runs without one. */
public class TeleportJammerBlockEntity extends AuraBlockEntity {
    public static final int WATTS = 200;
    /** In blocks. */
    static final int REACH = 16;

    public TeleportJammerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEPORT_JAMMER.get(), pos, state, WATTS);
    }

    /** Endermen, shulkers, ender pearls and chorus fruit. Commands and our own machines aren't concerned. */
    public static void onTeleport(EntityTeleportEvent event) {
        if ((event instanceof EntityTeleportEvent.EnderEntity || event instanceof EntityTeleportEvent.EnderPearl || event instanceof EntityTeleportEvent.ChorusFruit)
                && (covers(event.getEntity().level(), event.getPrev()) || covers(event.getEntity().level(), event.getTarget()))) {
            event.setCanceled(true);
        }
    }

    private static boolean covers(Level level, Vec3 place) {
        for (BlockPos jammer : level.getData(ModAttachments.JAMMERS)) {
            if (Vec3.atCenterOf(jammer).closerThan(place, REACH)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void second(ServerLevel level, boolean needed) {
        super.second(level, !level.hasNeighborSignal(this.worldPosition));
        if (!getBlockState().getValue(AuraBlock.LIT)) {
            level.getData(ModAttachments.JAMMERS).remove(this.worldPosition);
        }
    }

    @Override
    protected void work(ServerLevel level) {
        level.getData(ModAttachments.JAMMERS).add(this.worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (!this.level.isClientSide) {
            this.level.getData(ModAttachments.JAMMERS).remove(this.worldPosition);
        }
    }

    @Override
    public Component describe() {
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.moon_field.stopped") : super.describe();
    }

    @Override
    protected String running() {
        return "message.rttc.teleport_jammer.running";
    }
}
