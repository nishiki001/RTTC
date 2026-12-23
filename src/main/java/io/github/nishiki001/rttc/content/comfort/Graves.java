package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/** What a player drops when they die goes into a grave instead, so nothing burns, falls into the void or is gone after five minutes. */
public final class Graves {
    private static GameRules.Key<GameRules.BooleanValue> rule;
    private static final int SIDEWAYS = 4, UPWARDS = 6;
    /** Where nothing is below, as between the islands of the End. */
    private static final int OVER_NOTHING = 64;

    private Graves() {}

    /** The rule must be known before there is a world. */
    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> rule = GameRules.register("rttcGraves", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)));
    }

    static GameRules.Key<GameRules.BooleanValue> rule() {
        return rule;
    }

    /** Last of all, so that other mods can keep or take what they want. */
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isFakePlayer() || !player.serverLevel().getGameRules().getBoolean(rule)) {
            return;
        }
        List<ItemStack> items = event.getDrops().stream().map(ItemEntity::getItem).filter(stack -> !stack.isEmpty()).toList();
        ServerLevel level = player.serverLevel();
        BlockPos pos = items.isEmpty() ? null : place(level, player.blockPosition());
        if (pos == null || !level.setBlockAndUpdate(pos, ModBlocks.GRAVE.get().defaultBlockState().setValue(GraveBlock.FACING, player.getDirection().getOpposite()))
                || !(level.getBlockEntity(pos) instanceof GraveBlockEntity grave)) {
            return; // they drop, as always
        }
        grave.fill(player, items);
        event.getDrops().clear();
        player.sendSystemMessage(Component.translatable("message.rttc.grave", pos.getX(), pos.getY(), pos.getZ()));
    }

    /** The nearest place with room, and if there is none, on top of everything; null if it is built up to the sky. */
    @Nullable
    static BlockPos place(ServerLevel level, BlockPos died) {
        if (died.getY() < level.getMinBuildHeight()) {
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, died.getX(), died.getZ());
            died = died.atY(top > level.getMinBuildHeight() ? top : Mth.clamp(OVER_NOTHING, level.getMinBuildHeight(), level.getMaxBuildHeight() - 1));
        }
        died = died.atY(Math.min(died.getY(), level.getMaxBuildHeight() - 1));
        for (BlockPos pos : BlockPos.withinManhattan(died, SIDEWAYS, UPWARDS, SIDEWAYS)) {
            if (hasRoom(level, pos)) {
                return pos.immutable();
            }
        }
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, died);
        return hasRoom(level, top) ? top : null;
    }

    private static boolean hasRoom(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.hasChunkAt(pos) && level.getBlockState(pos).canBeReplaced() && level.getWorldBorder().isWithinBounds(pos);
    }
}
