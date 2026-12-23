package io.github.nishiki001.rttc.compat.jade;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Only loaded by Jade. Nothing else may refer to this package: Jade is optional. It shows what a right-click tells; items, fluids and progress it finds by itself. */
@WailaPlugin
public final class RTTCJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(Status.INSTANCE, Block.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Status.INSTANCE, Block.class);
    }

    private enum Status implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        private static final ResourceLocation ID = RTTC.id("status");
        private static final String KEY = "rttc_status";

        /** Asked by the client, so for other blocks nothing is sent at all. */
        @Override
        public boolean shouldRequestData(BlockAccessor block) {
            return BuiltInRegistries.BLOCK.getKey(block.getBlock()).getNamespace().equals(RTTC.MODID);
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor block) {
            if (block.getLevel() instanceof ServerLevel level && shouldRequestData(block)) {
                Component status = Described.of(level, block.getPosition());
                if (status != null) {
                    data.putString(KEY, Component.Serializer.toJson(status, level.registryAccess()));
                }
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor block, IPluginConfig config) {
            if (block.getServerData().contains(KEY)) {
                Component status = Component.Serializer.fromJson(block.getServerData().getString(KEY), block.getLevel().registryAccess());
                if (status != null) {
                    tooltip.add(status);
                }
            }
        }

        @Override
        public ResourceLocation getUid() {
            return ID;
        }
    }
}
