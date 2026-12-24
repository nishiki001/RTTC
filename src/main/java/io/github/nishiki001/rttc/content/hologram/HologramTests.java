package io.github.nishiki001.rttc.content.hologram;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class HologramTests {
    private HologramTests() {}

    /** Shines as long as it is paid for, and only then a click changes how much it shows. */
    @GameTest(template = "empty")
    public static void hologramNeedsPower(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.HOLOGRAM_TABLE.get());
        HologramTableBlockEntity table = h.getBlockEntity(pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.useBlock(pos, player);
        h.assertBlockProperty(pos, HologramTableBlock.ZOOM, 1);
        table.energy.set(HologramTableBlockEntity.WATTS);
        table.pay();
        h.assertBlockProperty(pos, HologramTableBlock.LIT, true);
        h.assertTrue(table.energy.energy() == 0, "should use its energy");
        h.useBlock(pos, player);
        h.assertBlockProperty(pos, HologramTableBlock.ZOOM, 2);
        h.useBlock(pos, player);
        h.assertBlockProperty(pos, HologramTableBlock.ZOOM, 0);
        table.pay();
        h.assertBlockProperty(pos, HologramTableBlock.LIT, false);
        h.succeed();
    }

    /** Without power it is dark, and a click changes nothing; with power the click switches the lines. */
    @GameTest(template = "empty")
    public static void starsNeedPower(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.STAR_PROJECTOR.get());
        StarProjectorBlockEntity projector = h.getBlockEntity(pos);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.useBlock(pos, player);
        h.assertBlockProperty(pos, StarProjectorBlock.LINES, true);
        projector.energy.set(StarProjectorBlockEntity.WATTS);
        projector.pay();
        h.assertBlockProperty(pos, StarProjectorBlock.LIT, true);
        h.assertTrue(projector.energy.energy() == 0, "should use its energy");
        h.useBlock(pos, player);
        h.assertBlockProperty(pos, StarProjectorBlock.LINES, false);
        projector.pay();
        h.assertBlockProperty(pos, StarProjectorBlock.LIT, false);
        h.succeed();
    }
}
