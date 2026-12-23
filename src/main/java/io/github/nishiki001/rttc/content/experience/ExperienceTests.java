package io.github.nishiki001.rttc.content.experience;

import io.github.nishiki001.rttc.registry.ModFluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ExperienceTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3);

    private ExperienceTests() {}

    private static ExperienceDrainBlockEntity drain(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        return h.getBlockEntity(PLACE);
    }

    /** All the way down from level 33 and up again, over all three of vanilla's formulas, without a point lost or won. */
    @GameTest(template = "empty")
    public static void levelsGoInAndOut(GameTestHelper h) {
        ExperienceDrainBlockEntity drain = drain(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperiencePoints(1758); // level 33 begins at 1758: 4.5 * 33 * 33 - 162.5 * 33 + 2220
        h.assertTrue(player.experienceLevel == 33 && Experience.points(player) == 1758, "level " + player.experienceLevel + ", points " + Experience.points(player));
        player.giveExperiencePoints(20);
        for (int i = 0; i < 40; i++) {
            h.useBlock(PLACE, player);
            h.assertTrue(Experience.points(player) + drain.tank.getFluidAmount() / Experience.POINT == 1778, "lost some at level " + player.experienceLevel);
        }
        h.assertTrue(player.experienceLevel == 0 && Experience.points(player) == 0, "all of it");
        player.setShiftKeyDown(true);
        for (int i = 0; i < 40; i++) {
            h.useBlock(PLACE, player);
            h.assertTrue(Experience.points(player) + drain.tank.getFluidAmount() / Experience.POINT == 1778, "lost some on the way back, at level " + player.experienceLevel);
        }
        h.assertTrue(player.experienceLevel == 33 && drain.tank.isEmpty(), "all of it is back");
        h.succeed();
    }

    /** An orb that falls on it, and a bottle; the second one finds too little. */
    @GameTest(template = "empty")
    public static void orbsFillBottles(GameTestHelper h) {
        ExperienceDrainBlockEntity drain = drain(h);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(3.5, 20, 3.5))); // orbs fly to whoever is near
        Vec3 above = h.absoluteVec(new Vec3(3.5, 3.5, 3.5));
        ExperienceOrb orb = new ExperienceOrb(h.getLevel(), above.x, above.y, above.z, 10);
        orb.setDeltaMovement(Vec3.ZERO);
        h.getLevel().addFreshEntity(orb);
        h.succeedWhen(() -> {
            h.assertTrue(orb.isRemoved() && drain.tank.getFluidAmount() == 10 * Experience.POINT, "should be in");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
            h.useBlock(PLACE, player);
            h.useBlock(PLACE, player);
            h.assertTrue(player.getInventory().countItem(Items.EXPERIENCE_BOTTLE) == 1 && player.getInventory().countItem(Items.GLASS_BOTTLE) == 1 && drain.tank.getFluidAmount() == 2 * Experience.POINT, "one bottle");
        });
    }

    /** Somebody moves house with 40 levels in it. */
    @GameTest(template = "empty")
    public static void drainKeepsItsContents(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        ExperienceDrainBlockEntity drain = h.getBlockEntity(PLACE);
        drain.tank.fill(new FluidStack(ModFluids.EXPERIENCE.source, 5000), IFluidHandler.FluidAction.EXECUTE);
        h.getLevel().destroyBlock(h.absolutePos(PLACE), true);
        var item = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(PLACE)).inflate(2)).getFirst();
        ItemStack stack = item.getItem().copy();
        item.discard();
        h.setBlock(PLACE, ModBlocks.EXPERIENCE_DRAIN.get());
        ExperienceDrainBlockEntity again = h.getBlockEntity(PLACE);
        again.applyComponentsFromItemStack(stack);
        h.assertTrue(again.tank.getFluidAmount() == 5000, "should keep it, has " + again.tank.getFluidAmount());
        h.succeed();
    }
}
