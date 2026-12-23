package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PartyTests {
    private static final String EMPTY = "empty";

    private PartyTests() {}

    private static GarlandHookBlockEntity hook(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.GARLAND_HOOK.get().defaultBlockState().setValue(GarlandHookBlock.FACING, Direction.UP));
        return h.getBlockEntity(pos);
    }

    /** Lights and flags on the same hook, which shines only for lights; what falls down has kept its colour. */
    @GameTest(template = EMPTY)
    public static void garlandsHangBetweenHooks(GameTestHelper h) {
        BlockPos left = new BlockPos(1, 3, 1), right = new BlockPos(6, 3, 1), far = new BlockPos(1, 3, 6);
        GarlandHookBlockEntity a = hook(h, left), b = hook(h, right), c = hook(h, far);
        ItemStack flags = new ItemStack(ModItems.BUNTING.get(), 2), lights = new ItemStack(ModItems.STRING_LIGHTS.get(), 2);
        lights.set(DataComponents.BASE_COLOR, DyeColor.RED);
        h.assertTrue(RopeItem.tie(h.getLevel(), flags, a, false).equals("first") && RopeItem.tie(h.getLevel(), flags, b, false).equals("tied") && flags.getCount() == 1, "flags should hang");
        h.assertFalse(h.getBlockState(left).getValue(GarlandHookBlock.LIT), "flags don't shine");
        h.assertTrue(RopeItem.tie(h.getLevel(), lights, a, false).equals("first") && RopeItem.tie(h.getLevel(), lights, c, false).equals("tied"), "lights should hang on the same hook");
        h.assertTrue(h.getBlockState(left).getValue(GarlandHookBlock.LIT) && h.getBlockState(far).getValue(GarlandHookBlock.LIT) && !h.getBlockState(right).getValue(GarlandHookBlock.LIT), "both ends of the lights shine");
        h.assertTrue(RopeItem.tie(h.getLevel(), new ItemStack(ModItems.STRING_LIGHTS.get()), c, false).equals("first"), "begins a new one");

        GarlandHookBlockEntity loaded = new GarlandHookBlockEntity(a.getBlockPos(), a.getBlockState());
        loaded.loadWithComponents(a.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.ropes().size() == 2 && loaded.leadsTo(c.getBlockPos()) && loaded.ropes().getLast().item().get(DataComponents.BASE_COLOR) == DyeColor.RED, "both are saved, with their colour");

        h.setBlock(far.below(), Blocks.AIR);
        h.assertBlockNotPresent(ModBlocks.GARLAND_HOOK.get(), far);
        h.assertTrue(a.ropes().size() == 1 && !h.getBlockState(left).getValue(GarlandHookBlock.LIT), "the hook that is left is dark again");
        h.assertTrue(h.getEntities(EntityType.ITEM, far, 3).stream().map(ItemEntity::getItem).anyMatch(stack -> stack.is(ModItems.STRING_LIGHTS) && stack.get(DataComponents.BASE_COLOR) == DyeColor.RED), "red lights come back");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void garlandsRunWithRedstone(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3);
        hook(h, at);
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(at, GarlandHookBlock.POWERED, true);
        h.setBlock(at.below(), Blocks.STONE);
        h.assertBlockProperty(at, GarlandHookBlock.POWERED, false);
        h.succeed();
    }
}
