package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** For GameTests: 2000 Nm at 4 rad/s for as long as a test takes. */
public final class TestPower {
    private TestPower() {}

    /** An engine with steam, on a shaft that ends at the south side of this place. Takes three blocks. */
    public static void turn(GameTestHelper h, BlockPos machine) {
        h.setBlock(machine.south(), ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        h.setBlock(machine.south(2), ModBlocks.STEAM_ENGINE.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.NORTH));
        h.setBlock(machine.south(3), ModBlocks.BOILER.get());
        var boiler = h.getBlockEntity(machine.south(3));
        var tag = boiler.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", 2000);
        boiler.loadWithComponents(tag, h.getLevel().registryAccess());
    }
}
