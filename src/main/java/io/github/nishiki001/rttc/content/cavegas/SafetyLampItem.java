package io.github.nishiki001.rttc.content.cavegas;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** In the hand, its flame turns blue near a {@link GasSeamBlock}, and it says how far away that is. The flame is behind a mesh, so it never sets the gas off. */
public class SafetyLampItem extends Item {
    /** In blocks. */
    static final int REACH = 16;
    private static final int INTERVAL = 10;

    public SafetyLampItem(Properties properties) {
        super(properties);
    }

    public static boolean isBlue(ItemStack lamp) {
        return lamp.has(ModDataComponents.GAS_NEAR);
    }

    @Override
    public void inventoryTick(ItemStack lamp, Level level, Entity holder, int slot, boolean selected) {
        if (!(level instanceof ServerLevel server) || !(holder instanceof Player player) || (level.getGameTime() + holder.getId()) % INTERVAL != 0) {
            return;
        }
        boolean held = selected || player.getOffhandItem() == lamp;
        BlockPos floor = player.blockPosition().below();
        Optional<BlockPos> seam = held ? CaveGas.find(server, floor, REACH) : Optional.empty();
        if (seam.isEmpty()) {
            lamp.remove(ModDataComponents.GAS_NEAR);
            return;
        }
        lamp.set(ModDataComponents.GAS_NEAR, Unit.INSTANCE);
        player.displayClientMessage(Component.translatable("message.rttc.safety_lamp.gas", Math.round(Math.sqrt(seam.get().distSqr(floor)))), true);
    }

    /** Doesn't bob when only the flame changes. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }
}
