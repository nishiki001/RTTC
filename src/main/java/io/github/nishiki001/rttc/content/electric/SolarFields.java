package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** All fields of solar panels in a level. */
public final class SolarFields extends BlockNetworks<SolarField> {
    /** Only through the attachment. */
    public SolarFields(ServerLevel level) {
        super(level);
    }

    /** The field of the panel at this place, or null if there is none. */
    @Nullable
    public static SolarField at(ServerLevel level, BlockPos pos) {
        return level.getData(ModAttachments.SOLAR_FIELDS).find(pos);
    }

    @Override
    protected SolarField create() {
        return new SolarField(this, this.level);
    }

    @Override
    protected boolean isPart(BlockState state) {
        return state.getBlock() instanceof SolarPanelBlock;
    }
}
