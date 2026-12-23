package io.github.nishiki001.rttc.content.village;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class EngineerTests {
    private EngineerTests() {}

    /** Villagers look for the table, and an engineer has something to offer at each level. */
    @GameTest(template = "empty")
    public static void engineerHasWork(GameTestHelper h) {
        for (var state : ModBlocks.DRAFTING_TABLE.get().getStateDefinition().getPossibleStates()) {
            h.assertTrue(PoiTypes.forState(state).filter(poi -> poi.is(PoiTypeTags.ACQUIRABLE_JOB_SITE) && poi.is(Engineer.TABLE.getKey())).isPresent(), "nobody would find " + state);
        }
        Villager villager = h.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 2, 3));
        villager.setVillagerData(villager.getVillagerData().setProfession(Engineer.PROFESSION.get()).setLevel(1));
        h.assertTrue(villager.getOffers().size() == 2, "offers " + villager.getOffers().size());
        var trades = VillagerTrades.TRADES.get(Engineer.PROFESSION.get());
        for (int level = 1; level <= 5; level++) {
            for (var trade : trades.get(level)) {
                var offer = trade.getOffer(villager, villager.getRandom());
                h.assertTrue(offer != null && !offer.getResult().isEmpty() && !offer.getCostA().isEmpty(), "odd offer at level " + level);
            }
        }
        h.succeed();
    }
}
