package io.github.nishiki001.rttc.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.moon.OxygenVentBlock;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.radio.RadioBlock;
import io.github.nishiki001.rttc.content.worldgen.Ruins;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.loot.LootTable;

/** Draws the {@link Ruins} as structure files. In a layer, rows go south and letters east; the lowest layer replaces the ground. The game makes them older when it places them. */
final class RuinProvider implements DataProvider {
    /** Leaves what is there. */
    private static final char NOTHING = '.';

    private final PackOutput.PathProvider paths;

    RuinProvider(PackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "structure");
    }

    @Override
    public String getName() {
        return "Ruins";
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(save(output, "ruins/shed", shed()), save(output, "ruins/train", train()), save(output, "ruins/brickworks", brickworks()),
                save(output, "bunker", bunker()), save(output, "moon_ruins/lander", lander()), save(output, "moon_ruins/outpost", outpost()), save(output, "moon_ruins/monolith", monolith()),
                save(output, "mars_ruins/rover", rover()), save(output, "mars_ruins/habitat", habitat()), save(output, "mars_ruins/greenhouse", greenhouse()),
                save(output, "belt_ruins/freighter", freighter()), save(output, "belt_ruins/station", station()));
    }

    /** Of a miller whose shaft still leads to the stone. */
    private static Drawing shed() {
        return new Drawing().with('_', Blocks.AIR).with('c', Blocks.COBBLESTONE).with('g', Blocks.GRAVEL).with('p', Blocks.OAK_PLANKS).with('l', Blocks.OAK_LOG).with('w', Blocks.COBWEB)
                .with('r', ModBlocks.SHEETS.get(2).block().get()).with('m', ModBlocks.MILLSTONE.get())
                .with('s', ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X))
                .with('C', Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), loot(Ruins.LOOT))
                .layer(".........", ".ccccccc.", ".cppgppc.", ".cpppppc.", ".cgpppgc.", ".cpppppc.", ".cccpccc.", "....g....")
                .layer("_________", "_lcccccl_", "_c_C__wc_", "ssssm__c_", "_c_____c_", "_c__r__c_", "_lc___cl_", "_________")
                .layer("_________", "_lpp_ppl_", "_p_____p_", "_______p_", "_p_______", "_p_____p_", "_lp___pl_", "_________")
                .layer("_________", "_lpppppl_", "_p____wp_", "_p_____p_", "_________", "_p_____p_", "_l_____l_", "_________")
                .layer("_________", "_rrrrrrr_", "_rrr__rr_", "_rr____r_", "_r_______", "_rr___rr_", "_r____rr_", "_________");
    }

    /** It never got to its station: rails that end, a cart beside them with its load and another one empty. */
    private static Drawing train() {
        return new Drawing().with('_', Blocks.AIR).with('g', Blocks.GRAVEL).with('d', Blocks.COARSE_DIRT).with('t', Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z))
                .with('-', Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST)).with('k', Blocks.COAL_BLOCK).with('f', Blocks.SPRUCE_FENCE).with('L', Blocks.LANTERN)
                .with('B', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.LOOT))
                .layer("...............", "...............", "gtgtgtggtgdddt.", "gtgtgtdgtgdddt.", "......ddd......", "...............")
                .layer("_______________", "f_____________f", "----_-________-", "_______________", "_________B_kk__", "_______________")
                .layer("_______________", "f______________", "_______________", "_______________", "___________k___", "_______________")
                .layer("_______________", "L______________", "_______________", "_______________", "_______________", "_______________")
                .entity("minecraft:chest_minecart", 7.5, 1, 4.4, 35).entity("minecraft:minecart", 5.5, 1, 4.3, 110);
    }

    /** Somebody fired adobe here, under a chimney that has lost its top. */
    private static Drawing brickworks() {
        return new Drawing().with('_', Blocks.AIR).with('b', Blocks.BRICKS).with('a', ModBlocks.ADOBE_BRICKS.get()).with('c', Blocks.COBBLESTONE).with('g', Blocks.GRAVEL).with('w', Blocks.COBWEB)
                .with('y', Blocks.CLAY).with('F', Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false)).with('v', Blocks.BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST))
                .with('C', Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), loot(Ruins.LOOT))
                .layer("bbbb......", "bbbbcccccc", "bbbbcgcccc", "bbbbccccgc", "...ccgcccc", "...cccccyy", "......c.yy")
                .layer("bbbb______", "b__bbbbbbb", "bF_______b", "bbbb____Cb", "___b_aa__b", "_____aa_yb", "________y_")
                .layer("bbbb______", "b__bbb__bb", "b__b_____b", "bbbb_____b", "_____a___b", "__________", "__________")
                .layer("bbbb______", "b__bb____b", "b__b_____b", "bbbb______", "__________", "__________", "__________")
                .layer("bbbb______", "b__b______", "bw_b______", "bbbb______", "__________", "__________", "__________")
                .layer("bbbb______", "b__b______", "b__b______", "bbbb______", "__________", "__________", "__________")
                .layer("bbbb______", "b__b______", "b__b______", "bbbv______", "__________", "__________", "__________")
                .layer("bbv_______", "b_________", "b_________", "bbb_______", "__________", "__________", "__________")
                .layer("bv________", "b_________", "__________", "__________", "__________", "__________", "__________");
    }

    /** Six blocks under the grass, at the end of a ladder. Whoever was here had steel, and left in a hurry. */
    private static Drawing bunker() {
        Drawing drawing = new Drawing().with('_', Blocks.AIR).with('B', Blocks.STONE_BRICKS).with('f', Blocks.POLISHED_ANDESITE).with('g', Blocks.GRAVEL).with('w', Blocks.COBWEB)
                .with('H', ModBlocks.HAZARD_BLOCK.get()).with('L', ModBlocks.LAMP.get()).with('M', ModBlocks.MACHINE_CASING.get()).with('x', ModBlocks.CHAIN_LINK_FENCE.get())
                .with('n', bed(BedPart.HEAD)).with('u', bed(BedPart.FOOT)).with('b', Blocks.BOOKSHELF).with('t', Blocks.CRAFTING_TABLE).with('s', Blocks.SMOOTH_STONE)
                .with('a', Blocks.DAMAGED_ANVIL).with('k', Blocks.BLAST_FURNACE).with('r', ModBlocks.RADIO.get().defaultBlockState().setValue(RadioBlock.FACING, Direction.SOUTH))
                .with('l', Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH)).with('T', Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP))
                .with('v', Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR)).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.LOOT))
                .with('C', Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), loot(Ruins.BUNKER_LOOT))
                .layer("BBBBBBBBBBBBBBB", "BfffBfffffBfffB", "BfffBfffffBfffB", "BfffHfffffHfffB", "BfffBfffffBfffB", "BfffBffHffBfffB", "BBBBBfHfHfBBBBB", "BfffBffHffBfffB", "BfffBfffffBfffB", "BfffHfffffHfffB",
                        "BfffBfggffBfffB", "BfffBgggggBfffB", "BBBBBBBBBBBBBBB")
                .layer("BBBBBBBBBBBBBBB", "BnwnB_sss_BMCMB", "Bu_uB_____BM__B", "B_____________B", "B___B_____Bx_xB", "BbbbB__B__B_wRB", "BBBBB__l__BBBBB", "BtaRB_____BMMMB", "B___B_____B___B", "B_____________B",
                        "B__sB__g__B__MB", "Bk_sB_ggg_Bw_MB", "BBBBBBBBBBBBBBB")
                .layer("BBBBBBBBBBBBBBB", "B__wB__r__BM_MB", "B___B_____B___B", "B_____________B", "B___B_____Bx_xB", "Bb_bB__B__Bw__B", "BBBBB__l__BBBBB", "B___B_____BM_MB", "B___B_____B___B", "B_____________B",
                        "B___B_____B___B", "Bw_rB__g__B___B", "BBBBBBBBBBBBBBB")
                .layer("BBBBBBBBBBBBBBB", "B___B_____B___B", "B___B_____B___B", "B___H_____H___B", "B___B_____BxxxB", "Bw__B__B__B___B", "BBBBB__l__BBBBB", "B___B_____Bw__B", "B___B_____B___B", "B___H_____H___B",
                        "B___B_____B___B", "B__wBw____B___B", "BBBBBBBBBBBBBBB")
                .layer("BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB", "BBLBBBBLBBBBLBB", "BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB", "BBBBBBBlBBBBBBB", "BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB", "BBLBBBBLBBBBLBB",
                        "BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBB");
        for (int i = 0; i < 6; i++) {
            drawing.layer(shaft("BBB", "BlB"));
        }
        return drawing.layer(shaft("HBH", "BTB")).layer(shaft("_v_", "___"));
    }

    /** The half of a rocket that stays behind. */
    private static Drawing lander() {
        return new Drawing().with('_', Blocks.AIR).with('d', ModBlocks.MOON_DUST.get()).with('i', Blocks.IRON_BARS).with('M', ModBlocks.MACHINE_CASING.get()).with('q', Blocks.SMOOTH_QUARTZ).with('g', Blocks.LIGHT_BLUE_STAINED_GLASS)
                .with('o', Blocks.ORANGE_TERRACOTTA).with('f', Blocks.OAK_FENCE).with('r', Blocks.RED_WOOL).with('w', Blocks.WHITE_WOOL)
                .with('C', Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), loot(Ruins.MOON_LOOT))
                .layer(".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........")
                .layer("_________", "_d_____d_", "_________", "___MMM___", "___MMM___", "___MMM___", "_________", "_d_____d_", "f________")
                .layer("_________", "_iMMMMMi_", "__ooooo__", "__ooooo__", "__ooooo__", "__ooooo__", "__MMMMM__", "_i_____i_", "f________")
                .layer("_________", "_________", "__qqqqq__", "__q_C_q__", "__q___q__", "__qq_qq__", "_________", "_________", "f________")
                .layer("_________", "_________", "__qgqgq__", "__g___g__", "__q___q__", "__qq_qq__", "_________", "_________", "frw______")
                .layer("_________", "_________", "__qqqqq__", "__qMMMq__", "__qMMMq__", "__qqqqq__", "_________", "_________", "fwr______")
                .layer("_________", "_________", "_________", "___q_q___", "____i____", "_________", "_________", "_________", "_________")
                .layer("_________", "_________", "_________", "_________", "____i____", "_________", "_________", "_________", "_________");
    }

    /** Somebody wanted to stay. Then a stone fell through the roof. */
    private static Drawing outpost() {
        return new Drawing().with('_', Blocks.AIR).with('b', ModBlocks.MOON_BRICKS.get()).with('g', Blocks.GLASS).with('V', ModBlocks.OXYGEN_VENT.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.NORTH)).with('T', ModBlocks.TANKS.get(TankMaterial.GLASS).get()).with('A', ModBlocks.ACCUMULATOR.get()).with('l', ModBlocks.MOON_LAMP.get())
                .with('p', ModBlocks.SOLAR_PANEL.get()).with('v', ModBlocks.INVERTER.get()).with('s', ModBlocks.MOON_STONE.get()).with('t', Blocks.CRAFTING_TABLE).with('k', Blocks.BOOKSHELF).with('n', bed(BedPart.HEAD)).with('u', bed(BedPart.FOOT))
                .with('P', Blocks.POTTED_DEAD_BUSH).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.MOON_LOOT))
                .layer("...........", ".bbbbbbbbb.", ".bbbbbbbbb.", ".bblbbbbbb.", ".bbbbbbsbb.", ".bbbbbbbbb.", ".bbbbbbbbb.", ".....b.....")
                .layer("___________", "_bbbbbbbbb_", "_bn_kkt_Rb_", "_bu_____Pb_", "_b____sssb_", "_b_____s_b_", "_bVA_____b_", "_bTbb_bbbb_")
                .layer("___________", "_bbgggggbb_", "_b_______b_", "_g_______g_", "_g____s__g_", "_g_______b_", "_b________s", "_bbbb_bbbb_")
                .layer("___________", "_bbbbbbbbb_", "_b_______b_", "_b_______b_", "_b_______b_", "_b_______b_", "_b_______b_", "_bbbbbbbbb_")
                .layer("___________", "_bbbbbbbbb_", "_bbbbbbbbb_", "_bbbbb__bb_", "_bbbb____b_", "_bbbbb__bb_", "_bbbbbbbbb_", "_bbbbbbbbb_")
                .layer("___________", "___________", "__ppv______", "__pp_______", "___________", "___________", "___________", "___________");
    }

    /** One by four by nine. It has always been here. */
    private static Drawing monolith() {
        Drawing drawing = new Drawing().with('_', Blocks.AIR).with('d', ModBlocks.MOON_DUST.get()).with('b', Blocks.BLACK_CONCRETE).with('C', Blocks.BARREL.defaultBlockState(), loot(Ruins.MOON_LOOT)).layer("dddddd", "dbCbbd", "dddddd");
        for (int i = 0; i < 9; i++) {
            drawing.layer("______", "_bbbb_", "______");
        }
        return drawing;
    }

    /** Stuck in the dust, and nobody came to push. */
    private static Drawing rover() {
        return new Drawing().with('_', Blocks.AIR).with('d', ModBlocks.MARS_DUST.get()).with('M', ModBlocks.MACHINE_CASING.get()).with('k', Blocks.BLACK_CONCRETE).with('p', ModBlocks.SOLAR_PANEL.get()).with('i', Blocks.IRON_BARS)
                .with('o', Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.WEST)).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST), loot(Ruins.MARS_LOOT))
                .layer(".........", ".........", ".........", ".........", ".........", ".........")
                .layer("_________", "_k__k_dd_", "_MMMMMkdd", "_RMMMMddd", "_k__k_kd_", "______d__")
                .layer("_________", "_________", "_ipppp_d_", "__ppppd__", "_________", "_________")
                .layer("_________", "_________", "_i_______", "_________", "_________", "_________")
                .layer("_________", "_________", "_o_______", "_________", "_________", "_________");
    }

    /** With an oxygen vent, a tank behind it and an accumulator above it. It only wants its holes closed. */
    private static Drawing habitat() {
        return new Drawing().with('_', Blocks.AIR).with('b', ModBlocks.MARS_BRICKS.get()).with('g', Blocks.GLASS).with('l', ModBlocks.MOON_LAMP.get()).with('d', ModBlocks.MARS_DUST.get()).with('c', Blocks.COARSE_DIRT).with('h', Blocks.DEAD_BUSH)
                .with('V', ModBlocks.OXYGEN_VENT.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.SOUTH)).with('T', ModBlocks.TANKS.get(TankMaterial.GLASS).get()).with('A', ModBlocks.ACCUMULATOR.get())
                .with('t', Blocks.CRAFTING_TABLE).with('k', Blocks.BOOKSHELF).with('n', bed(BedPart.HEAD)).with('u', bed(BedPart.FOOT))
                .with('D', door(DoubleBlockHalf.LOWER)).with('E', door(DoubleBlockHalf.UPPER)).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.MARS_LOOT))
                .layer(".....b.....", ".bbbbbbbbb.", ".bbbbbbbbb.", ".bblbbblbb.", ".bbbbbbbbb.", ".bbbbbbbbb.", ".bbbbbbbbb.", ".bbbbbbbbb.", ".....b.....")
                .layer("_____T_____", "_bbbbVbbbb_", "_bn_t___Rb_", "_bu_____kb_", "_b______kb_", "_b_______bd", "_bc____dcdd", "_bbbbDbbbb_", "___________")
                .layer("___________", "_bbbbAbbbb_", "_b_______b_", "_g_______g_", "_g_______g_", "_g_________", "_bh_____h__", "_bbbbEbbbb_", "___________")
                .layer("___________", "_bbbbbbbbb_", "_b_______b_", "_b_______b_", "_b_______b_", "_b_______b_", "_b_______b_", "_bbbbbbbbb_", "___________")
                .layer("___________", "_bbbbbbbbb_", "_bbbbbbbbb_", "_bbgggggbb_", "_bbgg_ggbb_", "_bbgggggbb_", "_bbbbbbbbb_", "_bbbbbbbbb_", "___________");
    }

    /** Somebody tried to grow lemons. */
    private static Drawing greenhouse() {
        return new Drawing().with('_', Blocks.AIR).with('b', ModBlocks.MARS_BRICKS.get()).with('g', Blocks.GLASS).with('c', Blocks.COARSE_DIRT).with('D', Blocks.DIRT).with('h', Blocks.DEAD_BUSH).with('s', ModBlocks.FRUIT_SAPLINGS.get(Fruit.LEMON).get())
                .with('w', Blocks.COMPOSTER).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.MARS_LOOT))
                .layer(".........", ".bbbbbbb.", ".bcccDcb.", ".bcDccDb.", ".bccccDb.", ".bbbbbbb.", "....b....")
                .layer("_________", "_bbbbbbb_", "_b_h___b_", "_bh_s_Rb_", "_b___hwb_", "_bbb_bbb_", "_________")
                .layer("_________", "_g_ggg_g_", "_g_____g_", "_______g_", "_g_______", "_gg__g_g_", "_________")
                .layer("_________", "_gg__ggg_", "_g_______", "_g_______", "_______g_", "_g____gg_", "_________")
                .layer("_________", "_________", "__g__gg__", "_____g___", "__gg_____", "_________", "_________");
    }

    /** It flew too fast through the stones. The lamps still burn. */
    private static Drawing freighter() {
        return new Drawing().with('_', Blocks.AIR).with('T', ModBlocks.TITANIUM_SHELL.get()).with('M', ModBlocks.MACHINE_CASING.get()).with('k', Blocks.GRAY_CONCRETE).with('g', Blocks.LIGHT_BLUE_STAINED_GLASS).with('o', Blocks.ORANGE_CONCRETE)
                .with('l', ModBlocks.MOON_LAMP.get()).with('i', Blocks.IRON_BARS).with('w', Blocks.COBWEB).with('r', Blocks.RAW_IRON_BLOCK).with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.BELT_LOOT))
                .layer("_______________", "_______________", "___TTTTTTTTT___", "___TTTT__TTT___", "___TTT___TTT___", "_______________", "_______________")
                .layer("_______________", "___ToooT__TT___", "kMT______T__T__", "kMT_Rr______gg_", "kMT__r____w_T__", "___TTTT__oTT___", "_______________")
                .layer("ii_____________", "_iTToooT__TTT__", "kMT______T___g_", "kMT___________g", "kMT_w____T___g_", "_iTTToo__oTTT__", "ii_____________")
                .layer("_______________", "___TTTTT_TTT___", "kMT______T__T__", "kMT_________gg_", "kMT______T__T__", "___TT_____TT___", "_______________")
                .layer("_______________", "_______________", "___TTTTTTTTT___", "__iTTlTT_lTT___", "___TT____TTT___", "_______________", "_______________")
                .layer("_______________", "_______________", "_______________", "__i____________", "_______________", "_______________", "_______________");
    }

    /** Somebody lived here for a while, on sunshine. */
    private static Drawing station() {
        return new Drawing().with('_', Blocks.AIR).with('T', ModBlocks.TITANIUM_SHELL.get()).with('g', Blocks.GLASS).with('l', ModBlocks.MOON_LAMP.get()).with('p', ModBlocks.SOLAR_PANEL.get()).with('i', Blocks.IRON_BARS).with('A', ModBlocks.ACCUMULATOR.get())
                .with('V', ModBlocks.OXYGEN_VENT.get().defaultBlockState().setValue(OxygenVentBlock.FACING, Direction.NORTH)).with('O', ModBlocks.TANKS.get(TankMaterial.GLASS).get()).with('t', Blocks.CRAFTING_TABLE).with('k', Blocks.BOOKSHELF).with('n', bed(BedPart.HEAD)).with('u', bed(BedPart.FOOT)).with('P', Blocks.POTTED_DEAD_BUSH)
                .with('R', Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), loot(Ruins.BELT_LOOT))
                .layer("_________________", "_____TTTTTTT_____", "_____TTTlTTT_____", "_____TTTTTTT_____", "_____TTT_TTT_____", "_____TTTTTTT_____", "_________________")
                .layer("_________________", "_____TTTTTTT_____", "_____Tn_tkRT_____", "iiiiiTu____Tiiiii", "_____T_____T_____", "_____TTV_ATT_____", "_______O_________")
                .layer("_________________", "_____TgggggT_____", "ppppiT_____Tipp_p", "pppp_g_____g_pppp", "ppppiT_____Ti_ppp", "_____Tg___gT_____", "_________________")
                .layer("_________________", "_____TTTTTTT_____", "_____TTTTTTT_____", "_____TTlTlTT_____", "_____TTT__TT_____", "_____TTTTTTT_____", "_________________")
                .layer("_________________", "_________________", "_________________", "________i________", "_________________", "_________________", "_________________");
    }

    private static BlockState door(DoubleBlockHalf half) {
        return Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, half);
    }

    /** One layer of the way down: its first and last row, and the one in the middle. */
    private static String[] shaft(String side, String middle) {
        String[] rows = new String[13];
        Arrays.fill(rows, ".".repeat(15));
        rows[5] = "......" + side + "......";
        rows[6] = "......" + middle + "......";
        rows[7] = "......" + side.replace('v', '_') + "......";
        return rows;
    }

    private static BlockState bed(BedPart part) {
        return Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, part);
    }

    private static CompoundTag loot(ResourceKey<LootTable> table) {
        CompoundTag tag = new CompoundTag();
        tag.putString("LootTable", table.location().toString());
        return tag;
    }

    /** Written like {@code DataProvider.saveStable} does it, only not as JSON. */
    private CompletableFuture<?> save(CachedOutput output, String name, Drawing drawing) {
        return CompletableFuture.runAsync(() -> {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            HashingOutputStream hash = new HashingOutputStream(Hashing.sha256(), bytes);
            try {
                NbtIo.writeCompressed(drawing.save(), hash);
                output.writeIfNeeded(this.paths.file(RTTC.id(name), "nbt"), bytes.toByteArray(), hash.hash());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, Util.backgroundExecutor());
    }

    private static final class Drawing {
        private record Entry(BlockState state, CompoundTag data) {}

        private final Map<Character, Entry> entries = new HashMap<>();
        private final List<String[]> layers = new ArrayList<>();
        private final ListTag entities = new ListTag();

        Drawing with(char letter, Block block) {
            return with(letter, block.defaultBlockState());
        }

        Drawing with(char letter, BlockState state) {
            return with(letter, state, null);
        }

        Drawing with(char letter, BlockState state, CompoundTag data) {
            this.entries.put(letter, new Entry(state, data));
            return this;
        }

        Drawing layer(String... rows) {
            this.layers.add(rows);
            return this;
        }

        Drawing entity(String id, double x, double y, double z, float turned) {
            CompoundTag entity = new CompoundTag(), data = id.contains("chest") ? loot(Ruins.LOOT) : new CompoundTag();
            data.putString("id", id);
            data.put("Rotation", floats(turned, 0));
            entity.put("nbt", data);
            entity.put("pos", list(DoubleTag.valueOf(x), DoubleTag.valueOf(y), DoubleTag.valueOf(z)));
            entity.put("blockPos", ints((int) x, (int) y, (int) z));
            this.entities.add(entity);
            return this;
        }

        private static ListTag floats(float... values) {
            ListTag list = new ListTag();
            for (float value : values) {
                list.add(FloatTag.valueOf(value));
            }
            return list;
        }

        private static ListTag ints(int... values) {
            ListTag list = new ListTag();
            for (int value : values) {
                list.add(IntTag.valueOf(value));
            }
            return list;
        }

        private static ListTag list(Tag... tags) {
            ListTag list = new ListTag();
            list.addAll(List.of(tags));
            return list;
        }

        /** As a {@code StructureTemplate} loads it. */
        CompoundTag save() {
            ListTag blocks = new ListTag(), palette = new ListTag();
            List<BlockState> states = new ArrayList<>();
            int width = this.layers.getFirst()[0].length(), length = this.layers.getFirst().length;
            for (int y = 0; y < this.layers.size(); y++) {
                String[] rows = this.layers.get(y);
                check(rows.length == length, "layer " + y + " has " + rows.length + " rows");
                for (int z = 0; z < length; z++) {
                    check(rows[z].length() == width, "layer " + y + ", row " + z + " is " + rows[z].length() + " long");
                    for (int x = 0; x < width; x++) {
                        char letter = rows[z].charAt(x);
                        if (letter == NOTHING) {
                            continue;
                        }
                        Entry entry = this.entries.get(letter);
                        check(entry != null, "what is " + letter + "?");
                        if (!states.contains(entry.state)) {
                            states.add(entry.state);
                            palette.add(NbtUtils.writeBlockState(entry.state));
                        }
                        CompoundTag block = new CompoundTag();
                        block.put("pos", ints(x, y, z));
                        block.putInt("state", states.indexOf(entry.state));
                        if (entry.data != null) {
                            block.put("nbt", entry.data);
                        }
                        blocks.add(block);
                    }
                }
            }
            CompoundTag tag = new CompoundTag();
            tag.put("size", ints(width, this.layers.size(), length));
            tag.put("blocks", blocks);
            tag.put("palette", palette);
            tag.put("entities", this.entities);
            return NbtUtils.addCurrentDataVersion(tag);
        }

        private static void check(boolean fine, String problem) {
            if (!fine) {
                throw new IllegalStateException(problem);
            }
        }
    }
}
