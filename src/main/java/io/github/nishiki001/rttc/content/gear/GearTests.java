package io.github.nishiki001.rttc.content.gear;

import com.mojang.authlib.GameProfile;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.content.steam.CalliopeBlock;
import io.github.nishiki001.rttc.content.steam.WhistleBlock;
import io.github.nishiki001.rttc.content.steam.WhistleBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.machine.ItemTank;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/** Backpack, diving helmet, rock drill and steam whistle. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class GearTests {
    private static final String EMPTY = "empty";
    private static final int HOTBAR = 9 * (BackpackItem.ROWS + 3); // the first of its slots in the menu

    private GearTests() {}

    private static BackpackMenu open(Player player, ItemStack backpack) {
        return new BackpackMenu(1, player.getInventory(), backpack, InteractionHand.MAIN_HAND);
    }

    @GameTest(template = EMPTY)
    public static void backpackKeepsItsThings(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack backpack = new ItemStack(ModItems.BACKPACK.get());
        player.getInventory().setItem(0, backpack);
        player.getInventory().setItem(1, new ItemStack(Items.DIAMOND, 5));
        player.getInventory().setItem(2, new ItemStack(ModItems.BACKPACK.get()));
        BackpackMenu menu = open(player, backpack);
        menu.clicked(HOTBAR + 1, 0, ClickType.QUICK_MOVE, player);
        menu.clicked(HOTBAR + 2, 0, ClickType.QUICK_MOVE, player);
        h.assertTrue(player.getInventory().getItem(1).isEmpty() && !player.getInventory().getItem(2).isEmpty(), "diamonds go in, another backpack doesn't");
        h.assertTrue(open(player, backpack).getSlot(0).getItem().getCount() == 5, "should still be there when opened again");
        h.assertTrue(open(player, backpack.copy()).getSlot(0).getItem().is(Items.DIAMOND), "and be part of the item");
        h.succeed();
    }

    /** Or it could be put into itself, or be thrown away and still be emptied. */
    @GameTest(template = EMPTY)
    public static void openBackpackStaysInHand(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack backpack = new ItemStack(ModItems.BACKPACK.get());
        player.getInventory().setItem(0, backpack);
        BackpackMenu menu = open(player, backpack);
        menu.clicked(HOTBAR, 0, ClickType.PICKUP, player);
        menu.clicked(HOTBAR, 0, ClickType.QUICK_MOVE, player);
        menu.clicked(HOTBAR, 1, ClickType.THROW, player);
        menu.clicked(0, 0, ClickType.SWAP, player);
        menu.clicked(HOTBAR + 5, 0, ClickType.SWAP, player);
        h.assertTrue(player.getInventory().getItem(0) == backpack && menu.getCarried().isEmpty() && menu.stillValid(player), "should not move");
        player.getInventory().setItem(0, ItemStack.EMPTY);
        h.assertFalse(menu.stillValid(player), "should close when it is gone");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void divingHelmetGivesAir(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack helmet = new ItemStack(ModItems.DIVING_HELMET.get());
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.tickCount = 20;
        h.assertTrue(breathes(player, false) && DivingHelmetItem.air(helmet) == DivingHelmetItem.AIR - 1, "should breathe from the helmet");
        helmet.set(ModDataComponents.AIR.get(), 0);
        h.assertFalse(breathes(player, false), "should be out of air");
        h.assertTrue(breathes(player, true) && DivingHelmetItem.air(helmet) > 0, "should fill up above water");
        h.succeed();
    }

    private static boolean breathes(Player player, boolean above) {
        LivingBreatheEvent event = new LivingBreatheEvent(player, above, 1, 4);
        DivingHelmetItem.onBreathe(event);
        return event.canBreathe();
    }

    private static BoilerBlockEntity boiler(GameTestHelper h, BlockPos pos, int steam) {
        h.setBlock(pos, ModBlocks.BOILER.get());
        BoilerBlockEntity boiler = h.getBlockEntity(pos);
        var tag = boiler.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("steam", steam);
        boiler.loadWithComponents(tag, h.getLevel().registryAccess());
        return boiler;
    }

    @GameTest(template = EMPTY)
    public static void rockDrillRunsOnSteam(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack drill = new ItemStack(ModItems.ROCK_DRILL.get());
        var stone = Blocks.STONE.defaultBlockState();
        h.assertFalse(drill.isCorrectToolForDrops(stone), "should do nothing without steam");
        RockDrillItem.fill(drill, boiler(h, new BlockPos(2, 2, 2), BoilerBlockEntity.FULL), player);
        h.assertTrue(RockDrillItem.steam(drill) == RockDrillItem.CAPACITY, "a full boiler has enough for it");
        h.assertTrue(drill.isCorrectToolForDrops(stone) && drill.getDestroySpeed(stone) > 8 && drill.getDestroySpeed(Blocks.DIRT.defaultBlockState()) > 8, "should be fast");
        h.assertFalse(drill.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), "is no diamond pickaxe");
        drill.getItem().mineBlock(drill, h.getLevel(), stone, h.absolutePos(BlockPos.ZERO), player);
        h.assertTrue(RockDrillItem.steam(drill) == RockDrillItem.CAPACITY - RockDrillItem.PER_BLOCK, "a block costs steam");
        ItemTank tank = RockDrillItem.tank(drill);
        h.assertTrue(tank.drain(100, IFluidHandler.FluidAction.EXECUTE).isEmpty() && tank.fill(new FluidStack(Fluids.WATER, 5), IFluidHandler.FluidAction.EXECUTE) == 0,
                "nothing comes out, and no water goes in");
        h.succeed();
    }

    /** A boiler fills it; redstone blows it once, and each blow costs steam. */
    @GameTest(template = EMPTY)
    public static void whistleBlowsOnRedstone(GameTestHelper h) {
        BlockPos boiler = new BlockPos(2, 2, 2), whistle = boiler.above();
        boiler(h, boiler, BoilerBlockEntity.FULL);
        h.setBlock(whistle, ModBlocks.WHISTLE.get());
        WhistleBlockEntity steam = h.getBlockEntity(whistle);
        h.runAfterDelay(25, () -> {
            h.assertTrue(steam.inlet.getFluidInTank(0).getAmount() == WhistleBlockEntity.CAPACITY, "the boiler should fill it");
            h.setBlock(boiler, Blocks.STONE);
            h.setBlock(whistle.east(), Blocks.REDSTONE_BLOCK);
            h.assertBlockProperty(whistle, WhistleBlock.POWERED, true);
            h.runAfterDelay(5, () -> {
                h.assertTrue(steam.inlet.getFluidInTank(0).getAmount() == WhistleBlockEntity.CAPACITY - WhistleBlockEntity.BLOW, "should blow just once");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY)
    public static void electricDrillNeedsCharge(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack drill = new ItemStack(ModItems.ELECTRIC_DRILL.get());
        var obsidian = Blocks.OBSIDIAN.defaultBlockState();
        h.assertFalse(drill.isCorrectToolForDrops(obsidian), "should do nothing while empty");
        EnergyItem.full(drill);
        h.assertTrue(drill.isCorrectToolForDrops(obsidian), "is as good as diamond");
        drill.getItem().mineBlock(drill, h.getLevel(), obsidian, h.absolutePos(BlockPos.ZERO), player);
        h.assertTrue(EnergyItem.energy(drill) == ToolTier.STEEL.capacity - ElectricToolItem.PER_BLOCK, "a block costs energy");
        h.succeed();
    }

    /** A wall of stone with other things in it, seen from the south. */
    private static ServerPlayer wall(GameTestHelper h, ItemStack drill) {
        BlockPos.betweenClosed(new BlockPos(2, 2, 2), new BlockPos(4, 4, 3)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(new BlockPos(2, 2, 3), Blocks.OBSIDIAN);
        h.setBlock(new BlockPos(4, 2, 3), Blocks.FURNACE);
        h.setBlock(new BlockPos(2, 4, 3), Blocks.OAK_PLANKS);
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "miner"));
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(3.5, 2, 6)));
        player.setYRot(180);
        player.setXRot(0);
        player.setItemInHand(InteractionHand.MAIN_HAND, drill);
        player.setShiftKeyDown(true);
        drill.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        return player;
    }

    /** Nine at once, but nothing much harder, nothing with something inside and no wood, and all of it is paid for. */
    @GameTest(template = EMPTY)
    public static void drillDigsThreeByThree(GameTestHelper h) {
        ItemStack drill = new ItemStack(ModItems.TITANIUM_DRILL.get());
        EnergyItem.full(drill);
        ServerPlayer player = wall(h, drill);
        h.assertTrue(drill.getDestroySpeed(Blocks.STONE.defaultBlockState()) == ToolTier.TITANIUM.speed / 2, "should be slower");
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 3, 3)));
        h.assertBlockPresent(Blocks.OBSIDIAN, new BlockPos(2, 2, 3));
        h.assertBlockPresent(Blocks.FURNACE, new BlockPos(4, 2, 3));
        h.assertBlockPresent(Blocks.OAK_PLANKS, new BlockPos(2, 4, 3));
        for (BlockPos gone : new BlockPos[] {new BlockPos(3, 2, 3), new BlockPos(2, 3, 3), new BlockPos(3, 3, 3), new BlockPos(4, 3, 3), new BlockPos(3, 4, 3), new BlockPos(4, 4, 3)}) {
            h.assertBlockPresent(Blocks.AIR, gone);
        }
        BlockPos.betweenClosed(new BlockPos(2, 2, 2), new BlockPos(4, 4, 2)).forEach(pos -> h.assertBlockPresent(Blocks.STONE, pos));
        h.assertTrue(EnergyItem.energy(drill) == ToolTier.TITANIUM.capacity - 6 * ElectricToolItem.PER_BLOCK, "each of the six costs energy");
        h.succeed();
    }

    /** Steel digs only one block. Niobium digs up to 5 x 5, but not the floor that the player stands on. */
    @GameTest(template = EMPTY)
    public static void betterDrillsDigMore(GameTestHelper h) {
        for (DeferredItem<?> plain : List.of(ModItems.ELECTRIC_DRILL, ModItems.ROCK_DRILL)) {
            ItemStack drill = new ItemStack(plain.get());
            wall(h, drill);
            h.assertFalse(drill.has(ModDataComponents.MODE.get()), plain.getId() + " has no other size");
        }
        ItemStack drill = new ItemStack(ModItems.NIOBIUM_DRILL.get());
        EnergyItem.full(drill);
        ServerPlayer player = wall(h, drill);
        h.assertTrue(drill.get(ModDataComponents.MODE.get()) == 1, "first 3 x 3");
        player.setShiftKeyDown(true);
        drill.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(drill.get(ModDataComponents.MODE.get()) == 2, "then 5 x 5");
        BlockPos.betweenClosed(new BlockPos(1, 1, 3), new BlockPos(5, 6, 3)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        player.setShiftKeyDown(false);
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 3, 3)));
        BlockPos.betweenClosed(new BlockPos(1, 2, 3), new BlockPos(5, 6, 3)).forEach(pos -> h.assertBlockPresent(Blocks.AIR, pos));
        BlockPos.betweenClosed(new BlockPos(1, 1, 3), new BlockPos(5, 1, 3)).forEach(pos -> h.assertBlockPresent(Blocks.STONE, pos));
        h.assertTrue(EnergyItem.energy(drill) == ToolTier.NIOBIUM.capacity - 25 * ElectricToolItem.PER_BLOCK, "each of the 25 costs energy");
        player.setShiftKeyDown(true);
        drill.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertFalse(drill.has(ModDataComponents.MODE.get()), "and back to one");
        h.succeed();
    }

    /** When it runs empty it stops, and sneaking digs just one. */
    @GameTest(template = EMPTY)
    public static void drillStopsWhenEmptyOrSneaking(GameTestHelper h) {
        ItemStack drill = new ItemStack(ModItems.TITANIUM_DRILL.get());
        EnergyItem.charge(drill, 4 * ElectricToolItem.PER_BLOCK);
        ServerPlayer player = wall(h, drill);
        player.setShiftKeyDown(true);
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 3, 3)));
        h.assertTrue(EnergyItem.energy(drill) == 3 * ElectricToolItem.PER_BLOCK, "just one while sneaking");
        player.setShiftKeyDown(false);
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 3, 2)));
        h.assertTrue(EnergyItem.energy(drill) == 0, "uses it up");
        int left = 0;
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(2, 2, 2), new BlockPos(4, 4, 2))) {
            left += h.getBlockState(pos).is(Blocks.STONE) ? 1 : 0;
        }
        h.assertTrue(left == 6, "steam for three, but " + left + " of 9 are left");
        h.succeed();
    }

    /** What the battery loses is what the others get, and another battery gets nothing. */
    @GameTest(template = EMPTY)
    public static void batteryChargesTools(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack battery = EnergyItem.full(new ItemStack(ModItems.BATTERY.get())), other = new ItemStack(ModItems.BATTERY.get());
        ItemStack drill = new ItemStack(ModItems.ELECTRIC_DRILL.get()), jetpack = new ItemStack(ModItems.JETPACK.get());
        player.getInventory().setItem(0, battery);
        player.getInventory().setItem(1, drill);
        player.getInventory().setItem(2, other);
        player.getInventory().setItem(3, new ItemStack(Items.DIAMOND));
        EnergyItem.charge(jetpack, 180_000);
        player.setItemSlot(EquipmentSlot.CHEST, jetpack);
        player.getInventory().selected = 0;
        battery.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(EnergyItem.room(jetpack) == 0 && EnergyItem.room(drill) == 0, "should charge both");
        h.assertTrue(EnergyItem.energy(battery) == 30_000 && EnergyItem.energy(other) == 0, "should have 30 kJ left, has " + EnergyItem.energy(battery));
        h.succeed();
    }

    /** Looks along +z from x = 3.5, with the eyes in the middle of y = 2. */
    private static ServerPlayer shooter(GameTestHelper h, MiningLaserItem.Mode mode) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "shooter"));
        Vec3 at = h.absoluteVec(new Vec3(3.5, 2.5 - player.getEyeHeight(), 0.5));
        player.moveTo(at.x, at.y, at.z, 0, 0);
        ItemStack laser = EnergyItem.full(ModItems.MINING_LASER.toStack());
        laser.set(ModDataComponents.MODE, mode.ordinal());
        player.setItemInHand(InteractionHand.MAIN_HAND, laser);
        return player;
    }

    private static void shoot(ServerPlayer player) {
        player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    /** Goes on until its strength is used up, and never through what has something inside. */
    @GameTest(template = EMPTY)
    public static void laserStopsAtChests(GameTestHelper h) {
        h.setBlock(new BlockPos(3, 2, 2), Blocks.IRON_ORE);
        h.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
        h.setBlock(new BlockPos(3, 2, 4), Blocks.CHEST);
        h.setBlock(new BlockPos(3, 2, 5), Blocks.STONE);
        ServerPlayer player = shooter(h, MiningLaserItem.Mode.SMELTING);
        shoot(player);
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 2));
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 3));
        h.assertBlockPresent(Blocks.CHEST, new BlockPos(3, 2, 4));
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, 5));
        h.assertItemEntityPresent(Items.IRON_INGOT, new BlockPos(3, 2, 2), 2);
        h.assertItemEntityPresent(Items.STONE, new BlockPos(3, 2, 3), 2);
        h.assertTrue(EnergyItem.energy(player.getMainHandItem()) == MiningLaserItem.CAPACITY - MiningLaserItem.Mode.SMELTING.joules, "a shot costs energy");
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void laserModes(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 2, 6, 6, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(new BlockPos(3, 2, 2), Blocks.OBSIDIAN);
        shoot(shooter(h, MiningLaserItem.Mode.MINING));
        h.assertBlockPresent(Blocks.OBSIDIAN, new BlockPos(3, 2, 2));
        shoot(shooter(h, MiningLaserItem.Mode.PRECISE));
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 2));
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, 3));
        shoot(shooter(h, MiningLaserItem.Mode.TUNNEL));
        BlockPos.betweenClosed(2, 1, 3, 4, 3, 6).forEach(pos -> h.assertBlockPresent(Blocks.AIR, pos));
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, 7));
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 4, 4));
        h.killAllEntities();
        ServerPlayer player = shooter(h, MiningLaserItem.Mode.TUNNEL);
        player.setShiftKeyDown(true);
        shoot(player);
        h.assertTrue(MiningLaserItem.mode(player.getMainHandItem()) == MiningLaserItem.Mode.MINING && EnergyItem.room(player.getMainHandItem()) == 0, "sneaking only changes the mode");
        player.setShiftKeyDown(false);
        player.getMainHandItem().remove(ModDataComponents.ENERGY);
        shoot(player);
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, 7));
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void laserHurts(GameTestHelper h) {
        var golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(3, 1, 4));
        h.setBlock(new BlockPos(3, 2, 6), Blocks.STONE);
        shoot(shooter(h, MiningLaserItem.Mode.MINING));
        h.assertTrue(golem.getHealth() == golem.getMaxHealth() - 10, "should hurt, has " + golem.getHealth());
        h.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, 6));
        h.succeed();
    }

    private static void tree(GameTestHelper h) {
        h.setBlock(new BlockPos(3, 1, 3), Blocks.DIRT);
        for (int y = 2; y < 6; y++) {
            h.setBlock(new BlockPos(3, y, 3), Blocks.OAK_LOG);
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(new BlockPos(3, 5, 3).relative(side), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1));
        }
    }

    private static ServerPlayer lumberjack(GameTestHelper h, ItemLike kind, int joules) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "lumberjack"));
        ItemStack saw = new ItemStack(kind);
        EnergyItem.charge(saw, joules);
        player.setItemInHand(InteractionHand.MAIN_HAND, saw);
        return player;
    }

    /** Every hit costs energy, and without any it is like a hand. */
    @GameTest(template = EMPTY)
    public static void electricSwordNeedsEnergy(GameTestHelper h) {
        ItemStack sword = new ItemStack(ModItems.ELECTRIC_SWORD.get());
        EnergyItem.charge(sword, ElectricToolItem.PER_BLOCK);
        h.assertTrue(damage(sword) == ElectricWeaponItem.SWORD_DAMAGE - 1 && sword.canPerformAction(ItemAbilities.SWORD_SWEEP), "charged, it adds " + damage(sword));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        sword.getItem().hurtEnemy(sword, h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 2, 2)), player);
        h.assertTrue(EnergyItem.energy(sword) == 0 && damage(sword) == 0 && !sword.canPerformAction(ItemAbilities.SWORD_SWEEP), "empty after one hit");
        h.succeed();
    }

    private static double damage(ItemStack stack) {
        return stack.getAttributeModifiers().modifiers().stream().filter(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE))
                .mapToDouble(entry -> entry.modifier().amount()).sum();
    }

    @GameTest(template = EMPTY)
    public static void chainsawFellsTheTree(GameTestHelper h) {
        tree(h);
        ServerPlayer player = lumberjack(h, ModItems.TITANIUM_CHAINSAW, 1000);
        player.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 2, 3)));
        for (int y = 2; y < 6; y++) {
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, y, 3));
        }
        h.assertItemEntityCountIs(Items.OAK_LOG, new BlockPos(3, 3, 3), 5, 4);
        h.assertTrue(EnergyItem.energy(player.getMainHandItem()) == 600, "every log costs energy");
        h.succeed();
    }

    /** One of steel cuts log by log, one of niobium takes the leaves as well. */
    @GameTest(template = EMPTY)
    public static void chainsawsOfSteelAndNiobium(GameTestHelper h) {
        tree(h);
        lumberjack(h, ModItems.CHAINSAW, 1000).gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 2, 3)));
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 3));
        h.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 3, 3));
        h.assertBlockPresent(Blocks.OAK_LEAVES, new BlockPos(4, 5, 3));
        lumberjack(h, ModItems.NIOBIUM_CHAINSAW, 10_000).gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 3, 3)));
        for (BlockPos pos : new BlockPos[] {new BlockPos(3, 3, 3), new BlockPos(3, 5, 3), new BlockPos(4, 5, 3), new BlockPos(3, 5, 2)}) {
            h.assertBlockPresent(Blocks.AIR, pos);
        }
        h.succeed();
    }

    /** Not more than it has energy for, and only one while sneaking. */
    @GameTest(template = EMPTY)
    public static void chainsawStopsWhenEmptyOrSneaking(GameTestHelper h) {
        tree(h);
        lumberjack(h, ModItems.TITANIUM_CHAINSAW, 200).gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 2, 3)));
        h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 3, 3));
        h.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 4, 3));
        ServerPlayer sneaking = lumberjack(h, ModItems.TITANIUM_CHAINSAW, 1000);
        sneaking.setShiftKeyDown(true);
        sneaking.gameMode.destroyBlock(h.absolutePos(new BlockPos(3, 4, 3)));
        h.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 5, 3));
        h.succeed();
    }

    /** Only a charged one flies, only being in the air costs energy, and an empty one lets its wearer down gently. */
    @GameTest(template = EMPTY)
    public static void zeroGFliesWhileCharged(GameTestHelper h) {
        ItemStack chest = ModItems.ZERO_G_CHESTPLATE.toStack();
        h.assertTrue(attribute(chest, NeoForgeMod.CREATIVE_FLIGHT) == 0, "an empty one doesn't fly");
        EnergyItem.charge(chest, 2 * ZeroGItem.FLYING - 1);
        h.assertTrue(attribute(chest, NeoForgeMod.CREATIVE_FLIGHT) == 1 && attribute(chest, Attributes.ARMOR) == 8, "a charged one flies and protects like the Nova Chestplate");
        h.assertTrue(PoweredSuit.fillOxygen(chest, 9999) == PoweredSuit.Tier.NOVA.oxygen && chest.getCapability(Capabilities.FluidHandler.ITEM) != null, "it has the same oxygen tank");

        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "floating"));
        player.setGameMode(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        player.tickCount = 20;
        ZeroGItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(chest) == 2 * ZeroGItem.FLYING - 1, "standing costs nothing");
        player.getAbilities().flying = true;
        player.tickCount = 21;
        ZeroGItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(chest) == 2 * ZeroGItem.FLYING - 1, "once a second");
        player.tickCount = 40;
        ZeroGItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(chest) == ZeroGItem.FLYING - 1 && !player.hasEffect(MobEffects.SLOW_FALLING), "a second in the air costs 2 kJ");
        player.tickCount = 60;
        ZeroGItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(chest) == 0 && player.hasEffect(MobEffects.SLOW_FALLING) && attribute(chest, NeoForgeMod.CREATIVE_FLIGHT) == 0, "the rest is used up and it sinks slowly");
        player.getAbilities().flying = false;
        player.removeAllEffects();
        h.succeed();
    }

    /** The server's part: it takes the energy and forgives the fall, but only with something in it. */
    @GameTest(template = EMPTY)
    public static void jetpackUsesEnergy(GameTestHelper h) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "pilot"));
        ItemStack jetpack = new ItemStack(ModItems.JETPACK.get());
        EnergyItem.charge(jetpack, JetpackItem.PER_TICK);
        player.setItemSlot(EquipmentSlot.CHEST, jetpack);
        player.fallDistance = 10;
        JetpackItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(jetpack) == JetpackItem.PER_TICK && player.fallDistance == 10, "it is off");
        player.setData(ModAttachments.JETS_ON, true);
        JetpackItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(EnergyItem.energy(jetpack) == 0 && player.fallDistance == 0, "should cost energy and stop the fall");
        player.fallDistance = 10;
        JetpackItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.fallDistance == 10, "an empty one can't");
        h.assertFalse(JetpackItem.fly(player, true, 0, 0), "nor lift anybody");
        h.succeed();
    }

    /** In a batch of its own, so that no other test adds or takes ores. */
    @GameTest(template = EMPTY, batch = "ore_scanner")
    public static void oreScannerCounts(GameTestHelper h) {
        ChunkPos chunk = new ChunkPos(h.absolutePos(BlockPos.ZERO));
        BlockPos at = h.absolutePos(new BlockPos(1, 1, 1));
        h.setBlock(1, 1, 1, Blocks.IRON_ORE);
        h.setBlock(2, 1, 1, Blocks.DEEPSLATE_IRON_ORE);
        h.setBlock(3, 1, 1, Blocks.DEEPSLATE_IRON_ORE);
        h.setBlock(4, 1, 1, ModFluids.OIL.block.get());
        List<OreScannerItem.Find> finds = OreScannerItem.scan(h.getLevel(), chunk);
        h.assertTrue(finds.size() == 2 && finds.getFirst().count() == 3 && finds.getFirst().name().equals(Blocks.IRON_ORE.getName()) && finds.get(1).count() == 1, "found " + finds);
        h.assertTrue(finds.getFirst().height() <= at.getY() && at.getY() <= finds.getFirst().height() + 15, "height " + finds.getFirst().height());
        List<BlockPos> high = List.of(chunk.getBlockAt(-3, at.getY() + 50, 8), chunk.getBlockAt(-4, at.getY() + 50, 8), chunk.getBlockAt(18, at.getY() + 50, 8), chunk.getBlockAt(19, at.getY() + 50, 8));
        high.forEach(pos -> h.getLevel().setBlockAndUpdate(pos, Blocks.IRON_ORE.defaultBlockState()));
        int height = OreScannerItem.scan(h.getLevel(), chunk).getFirst().height();
        high.forEach(pos -> h.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        h.assertTrue(height == SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(at.getY() + 50)), "2 and 2 in two chunks are more than 3 in one: " + height);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack scanner = ModItems.ORE_SCANNER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, scanner);
        player.moveTo(Vec3.atCenterOf(at));
        h.assertFalse(scanner.use(h.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "needs energy");
        EnergyItem.charge(scanner, OreScannerItem.JOULES);
        h.assertTrue(scanner.use(h.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction() && EnergyItem.energy(scanner) == 0, "a scan uses it up");
        h.setBlock(4, 1, 1, Blocks.AIR);
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void magnetPullsWhatFits(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(1.5, 2, 1.5)));
        ItemStack magnet = new ItemStack(ModItems.MAGNET.get());
        ItemEntity apple = h.spawnItem(Items.APPLE, 5.5F, 2, 1.5F);
        apple.setDeltaMovement(Vec3.ZERO);
        apple.setNoPickUpDelay();
        MagnetItem.pull(magnet, h.getLevel(), player);
        h.assertTrue(apple.getDeltaMovement().x == 0, "empty, so nothing moves");
        EnergyItem.charge(magnet, 1000);
        apple.setPickUpDelay(10);
        MagnetItem.pull(magnet, h.getLevel(), player);
        h.assertTrue(apple.getDeltaMovement().x == 0 && EnergyItem.energy(magnet) == 1000, "not what was just thrown");
        apple.setNoPickUpDelay();
        MagnetItem.pull(magnet, h.getLevel(), player);
        h.assertTrue(apple.getDeltaMovement().x < -0.3 && EnergyItem.energy(magnet) < 1000, "should fly to the player, for some power");
        apple.setDeltaMovement(Vec3.ZERO);
        player.getInventory().items.replaceAll(stack -> new ItemStack(Items.STONE, 64));
        MagnetItem.pull(magnet, h.getLevel(), player);
        h.assertTrue(apple.getDeltaMovement().x == 0, "no room for it");
        h.succeed();
    }

    /** Also after an ender chest that has gone since. */
    @GameTest(template = EMPTY)
    public static void enderPouchNeedsNoChest(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = new BlockPos(1, 2, 1);
        h.setBlock(pos, Blocks.ENDER_CHEST);
        player.getEnderChestInventory().setActiveChest(h.getBlockEntity(pos));
        h.setBlock(pos, Blocks.AIR);
        h.assertFalse(player.getEnderChestInventory().stillValid(player), "the chest is gone");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ENDER_POUCH.get()));
        ModItems.ENDER_POUCH.get().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getEnderChestInventory().stillValid(player), "the pouch doesn't care");
        h.succeed();
    }

    /** What they do only while they are charged, and what it costs. */
    @GameTest(template = EMPTY)
    public static void electricClothesNeedEnergy(GameTestHelper h) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "runner"));
        ItemStack goggles = new ItemStack(ModItems.GOGGLES.get()), leggings = new ItemStack(ModItems.ELECTRIC_LEGGINGS.get()), boots = new ItemStack(ModItems.SPRING_BOOTS.get());
        for (ItemStack stack : List.of(leggings, boots)) {
            int before = stack.getAttributeModifiers().modifiers().size();
            EnergyItem.charge(stack, 1000);
            h.assertTrue(stack.getAttributeModifiers().modifiers().size() > before, "should do more when charged: " + stack);
        }
        player.setItemSlot(EquipmentSlot.HEAD, goggles);
        player.setItemSlot(EquipmentSlot.LEGS, leggings);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        player.tickCount = 20;
        player.setSprinting(true);
        player.setOnGround(true);
        ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertFalse(player.hasEffect(MobEffects.NIGHT_VISION), "empty goggles");
        h.assertTrue(EnergyItem.energy(leggings) == 1000 - ElectricGear.RUNNING, "running costs");
        EnergyItem.charge(goggles, ElectricGear.SEEING);
        ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION) && EnergyItem.energy(goggles) == 0, "should see for its last energy");
        ElectricGear.onChange(new LivingEquipmentChangeEvent(player, EquipmentSlot.HEAD, goggles, ItemStack.EMPTY));
        h.assertFalse(player.hasEffect(MobEffects.NIGHT_VISION), "took them off");
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 3600));
        ElectricGear.onChange(new LivingEquipmentChangeEvent(player, EquipmentSlot.HEAD, goggles, ItemStack.EMPTY));
        h.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "a potion stays");

        LivingFallEvent slime = new LivingFallEvent(player, 23, 0);
        ElectricGear.onFall(slime);
        h.assertTrue(!slime.isCanceled() && EnergyItem.energy(boots) == 1000, "slime catches it already");
        EnergyItem.charge(boots, 20 * ElectricGear.FALL - EnergyItem.energy(boots)); // for one fall
        LivingFallEvent step = new LivingFallEvent(player, 2, 1), fall = new LivingFallEvent(player, 23, 1), again = new LivingFallEvent(player, 23, 1);
        ElectricGear.onFall(step);
        h.assertTrue(!step.isCanceled() && EnergyItem.energy(boots) == 20 * ElectricGear.FALL, "nothing to catch");
        ElectricGear.onFall(fall);
        ElectricGear.onFall(again);
        h.assertTrue(fall.isCanceled() && !again.isCanceled() && EnergyItem.energy(boots) == 0, "should catch one fall with its last energy");
        h.succeed();
    }

    /** Each signal is a note, and notes cost less than a whistle. */
    @GameTest(template = EMPTY)
    public static void calliopePlaysNotes(GameTestHelper h) {
        BlockPos pipe = new BlockPos(2, 2, 2);
        h.setBlock(pipe, ModBlocks.CALLIOPE.get());
        WhistleBlockEntity steam = h.getBlockEntity(pipe);
        steam.inlet.fill(new FluidStack(ModFluids.STEAM.get(), 30), IFluidHandler.FluidAction.EXECUTE);
        h.setBlock(pipe.east(), Blocks.REDSTONE_BLOCK);
        int left = steam.inlet.getFluidInTank(0).getAmount();
        h.assertTrue(left > 0 && left < 30, "one note, has " + left);
        h.setBlock(pipe.east(), Blocks.AIR);
        h.setBlock(pipe.east(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(steam.inlet.getFluidInTank(0).getAmount() == left, "not enough for another one");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        h.useBlock(pipe, player);
        h.assertBlockProperty(pipe, CalliopeBlock.NOTE, 1);
        h.succeed();
    }

    /** A melody as the manual builds it: redstone cable at each pipe, and a repeater between one and the next. */
    @GameTest(template = EMPTY)
    public static void calliopePlaysMelody(GameTestHelper h) {
        BlockPos start = new BlockPos(1, 2, 1);
        for (int i = 0; i < 2; i++) {
            BlockPos cable = start.east(2 * i);
            h.setBlock(cable.below(), Blocks.STONE);
            h.setBlock(cable.south(), ModBlocks.CALLIOPE.get());
            h.<WhistleBlockEntity>getBlockEntity(cable.south()).inlet.fill(new FluidStack(ModFluids.STEAM.get(), 100), IFluidHandler.FluidAction.EXECUTE);
            h.setBlock(cable, ModBlocks.REDSTONE_CABLES.get(DyeColor.RED).get());
        }
        h.setBlock(start.east().below(), Blocks.STONE);
        h.setBlock(start.east(), Blocks.REPEATER.defaultBlockState().setValue(RepeaterBlock.FACING, Direction.WEST).setValue(RepeaterBlock.DELAY, 4));
        WhistleBlockEntity first = h.getBlockEntity(start.south()), second = h.getBlockEntity(start.east(2).south());
        h.setBlock(start.west(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(4, () -> h.assertTrue(first.inlet.getFluidInTank(0).getAmount() < 100 && second.inlet.getFluidInTank(0).getAmount() == 100, "only the first note so far"));
        h.succeedWhen(() -> h.assertTrue(second.inlet.getFluidInTank(0).getAmount() < 100, "the second note should follow"));
    }

    /** Every block a wrench turns stays what it is, keeps its block entity and comes round again. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void wrenchTurnsEverything(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), pos = h.absolutePos(at);
        int blocks = 0;
        for (var holder : BuiltInRegistries.BLOCK.getTagOrEmpty(ModTags.WRENCH_TURNS)) {
            h.setBlock(at.below(), Blocks.STONE);
            h.setBlock(at, holder.value());
            BlockState first = h.getBlockState(at);
            if (!first.is(holder.value()) || holder.value() instanceof WrenchItem.Turnable) {
                continue; // it needs something next to it, or something to turn to
            }
            BlockEntity before = h.getLevel().getBlockEntity(pos);
            int turns = 0;
            do {
                BlockState state = h.getBlockState(at);
                h.assertTrue(WrenchItem.turn(h.getLevel(), pos, state) && h.getBlockState(at) != state, state + " should turn");
                h.assertTrue(h.getLevel().getBlockEntity(pos) == before, state + " should keep what is inside");
            } while (++turns < 6 && h.getBlockState(at) != first);
            h.assertTrue(h.getBlockState(at) == first, first + " should come round, is " + h.getBlockState(at));
            h.setBlock(at, Blocks.AIR);
            blocks++;
        }
        h.assertTrue(blocks > 40, "only " + blocks);
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void wrenchKnowsItsBlocks(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wrench = ModItems.WRENCH.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at)), Direction.UP, h.absolutePos(at), false);
        h.setBlock(at, Blocks.CHEST);
        h.assertTrue(wrench.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)) == InteractionResult.PASS, "leaves chests alone");
        h.setBlock(at, Blocks.DISPENSER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH));
        wrench.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertTrue(h.getBlockState(at).getValue(BlockStateProperties.FACING) != Direction.NORTH, "turns a dispenser");
        h.assertTrue(wrench.isCorrectToolForDrops(ModBlocks.MISSION_CONTROL.get().defaultBlockState()) && !wrench.isCorrectToolForDrops(Blocks.IRON_ORE.defaultBlockState())
                && !ModBlocks.LANDED_ROCKET.get().defaultBlockState().is(ModTags.WRENCH_TAKES_DOWN), "takes machines down, no ore and no capsule");
        h.succeed();
    }

    /** It turns a fall into gliding within a moment, forwards and never upwards. */
    @GameTest(template = "empty")
    public static void hangGliderCarries(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.OFF_HAND, ModItems.HANG_GLIDER.toStack());
        player.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(3, 5, 3))));
        player.setOnGround(false);
        player.yo = player.getY() - 1;
        h.assertFalse(HangGliderItem.glides(player), "not on the way up");
        player.yo = player.getY() + 1;
        h.assertTrue(HangGliderItem.glides(player), "should glide");
        player.setYRot(0);
        player.setDeltaMovement(0, -3, 0);
        for (int i = 0; i < 40; i++) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(0.91, 0.98, 0.91).add(0, -player.getGravity(), 0)); // the air, and what pulls down
            HangGliderItem.steer(player);
        }
        Vec3 motion = player.getDeltaMovement();
        h.assertTrue(motion.z > 0.35 && motion.z < 0.55 && Math.abs(motion.x) < 0.01 && Math.abs(motion.y + HangGliderItem.SINK) < 1e-6, "should go forwards and slowly down, not " + motion);
        player.fallDistance = 30;
        HangGliderItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.fallDistance == 30, "still falls too fast");
        player.yo = player.getY() + 0.1;
        HangGliderItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.fallDistance == 0, "should be safe");
        player.setOnGround(true);
        h.assertFalse(HangGliderItem.glides(player), "not on the ground");
        player.setOnGround(false);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        h.assertFalse(HangGliderItem.glides(player), "not without it");
        h.succeed();
    }

    /** Over a campfire, twice as high with hay under it. Not over one that is out, nor through a roof. */
    @GameTest(template = "empty", skyAccess = true)
    public static void hotAirLiftsAGlider(GameTestHelper h) {
        BlockPos fire = new BlockPos(3, 2, 3);
        h.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        Vec3 near = Vec3.atBottomCenterOf(h.absolutePos(fire.offset(1, 16, 2))), high = near.add(0, 16, 0);
        h.assertFalse(RisingAir.carries(h.getLevel(), near), "the fire is out");
        h.setBlock(fire, Blocks.CAMPFIRE);
        h.assertTrue(RisingAir.carries(h.getLevel(), near) && !RisingAir.carries(h.getLevel(), near.add(0, 1, 0)), "16 blocks high");
        h.assertFalse(RisingAir.carries(h.getLevel(), near.add(RisingAir.WIDE, 0, 0)), "too far to the side");
        h.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
        h.assertTrue(RisingAir.carries(h.getLevel(), high) && !RisingAir.carries(h.getLevel(), high.add(0, 1, 0)), "32 with hay");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(near);
        player.setOnGround(false);
        player.yo = player.getY() + 0.1;
        player.tickCount = RisingAir.INTERVAL;
        HangGliderItem.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertFalse(player.hasEffect(MobEffects.LEVITATION), "without a glider it carries nobody");
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.HANG_GLIDER.toStack());
        HangGliderItem.onPlayerTick(new PlayerTickEvent.Post(player));
        player.yo = player.getY() - 0.3;
        h.assertTrue(player.hasEffect(MobEffects.LEVITATION) && HangGliderItem.glides(player), "goes up, and still glides");
        BlockPos.betweenClosed(fire.offset(-1, 2, -1), fire.offset(1, 2, 1)).forEach(pos -> h.setBlock(pos, Blocks.GLASS));
        h.assertFalse(RisingAir.carries(h.getLevel(), near), "not through a roof");
        h.succeed();
    }

    /** Only from the main hand: the block's drops depend on the tool there. */
    @GameTest(template = "empty")
    public static void wrenchTakesDown(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "wrench"));
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(Vec3.atBottomCenterOf(h.absolutePos(at.south(2))));
        player.setShiftKeyDown(true);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at)), Direction.UP, h.absolutePos(at), false);
        h.setBlock(at, Blocks.DISPENSER);
        ItemStack wrench = ModItems.WRENCH.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, wrench);
        h.assertTrue(wrench.onItemUseFirst(new UseOnContext(player, InteractionHand.OFF_HAND, hit)) == InteractionResult.PASS, "not from the other hand");
        h.assertBlockPresent(Blocks.DISPENSER, at);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        wrench.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        h.assertBlockPresent(Blocks.AIR, at);
        h.assertItemEntityPresent(Items.DISPENSER, at, 2);
        h.killAllEntities();
        h.succeed();
    }

    /** A repeater that is turned away from its signal goes off, and so does the lamp behind the block it powered. */
    @GameTest(template = "empty")
    public static void turnedRepeaterGoesOff(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at.below(), Blocks.STONE);
        h.setBlock(at.north(), Blocks.REDSTONE_BLOCK);
        h.setBlock(at.south(), Blocks.STONE);
        h.setBlock(at.south(2), Blocks.REDSTONE_LAMP);
        h.setBlock(at, Blocks.REPEATER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        h.getLevel().neighborChanged(h.absolutePos(at), Blocks.STONE, h.absolutePos(at));
        h.runAfterDelay(6, () -> {
            h.assertBlockProperty(at.south(2), BlockStateProperties.LIT, true);
            WrenchItem.turn(h.getLevel(), h.absolutePos(at), h.getBlockState(at));
            h.runAfterDelay(10, () -> {
                h.assertBlockProperty(at, BlockStateProperties.POWERED, false);
                h.assertBlockProperty(at.south(2), BlockStateProperties.LIT, false);
                h.succeed();
            });
        });
    }

    /** Vanilla's menu would close at once, because there is no crafting table. */
    @GameTest(template = "empty")
    public static void pocketWorkbenchStaysOpen(GameTestHelper h) {
        AbstractContainerMenu[] opened = new AbstractContainerMenu[1];
        Player mock = new Player(h.getLevel(), BlockPos.ZERO, 0, new GameProfile(UUID.randomUUID(), "crafter")) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }

            @Override
            public OptionalInt openMenu(@Nullable MenuProvider provider) {
                opened[0] = provider.createMenu(1, getInventory(), this);
                return OptionalInt.of(1);
            }
        };
        ItemStack workbench = ModItems.POCKET_WORKBENCH.toStack();
        mock.setItemInHand(InteractionHand.MAIN_HAND, workbench);
        workbench.use(h.getLevel(), mock, InteractionHand.MAIN_HAND);
        h.assertTrue(opened[0] instanceof CraftingMenu && opened[0].stillValid(mock), "should be open and stay so");
        mock.getInventory().clearContent();
        h.assertFalse(opened[0].stillValid(mock), "not without it");
        h.succeed();
    }

    private static double attribute(ItemStack stack, Holder<Attribute> attribute) {
        double sum = 0;
        for (var entry : stack.getAttributeModifiers().modifiers()) {
            if (entry.attribute().equals(attribute)) {
                sum += entry.modifier().amount();
            }
        }
        return sum;
    }

    private static float suitHit(ServerPlayer player, DamageSource source, float original, float postArmor) {
        LivingDamageEvent.Pre event = new LivingDamageEvent.Pre(player, new DamageContainer(source, original));
        event.setNewDamage(postArmor);
        NeoForge.EVENT_BUS.post(event);
        return event.getNewDamage();
    }

    /** Charged pieces protect like diamond, empty ones only like leather, and their modifiers stack across slots. */
    @GameTest(template = EMPTY)
    public static void voltSuitAttributesFollowCharge(GameTestHelper h) {
        int[] emptyArmor = {1, 3, 2, 1}, chargedArmor = {3, 8, 6, 3};
        Set<ResourceLocation> ids = new HashSet<>();
        for (int i = 0; i < ModItems.VOLT_SUIT.size(); i++) {
            ItemStack piece = ModItems.VOLT_SUIT.get(i).toStack();
            h.assertFalse(piece.isDamageableItem() || piece.isEnchantable(), "no durability or enchanting: " + piece);
            h.assertTrue(attribute(piece, Attributes.ARMOR) == emptyArmor[i] && attribute(piece, Attributes.ARMOR_TOUGHNESS) == 0,
                    "empty piece should match leather: " + piece);
            EnergyItem.full(piece);
            h.assertTrue(attribute(piece, Attributes.ARMOR) == chargedArmor[i] && attribute(piece, Attributes.ARMOR_TOUGHNESS) == 2,
                    "charged piece should match diamond: " + piece);
            for (var entry : piece.getAttributeModifiers().modifiers()) {
                if (entry.attribute().equals(Attributes.ARMOR)) {
                    h.assertTrue(ids.add(entry.modifier().id()), "modifier ids must not collide across slots: " + entry.modifier().id());
                }
            }
        }
        h.succeed();
    }

    /** Takes 20% off armour-mitigated hits for the formula's energy, shared by piece; heavy hits cost disproportionately more. */
    @GameTest(template = EMPTY)
    public static void voltSuitAbsorbsHitsAndDrains(GameTestHelper h) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "volt"));
        player.setGameMode(GameType.SURVIVAL);
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        ItemStack[] suit = new ItemStack[4];
        int cap = PoweredSuit.Tier.VOLT.capacity;
        for (int i = 0; i < 4; i++) {
            suit[i] = EnergyItem.full(ModItems.VOLT_SUIT.get(i).toStack());
            player.setItemSlot(slots[i], suit[i]);
        }
        DamageSource hit = h.getLevel().damageSources().cactus(), bypass = h.getLevel().damageSources().magic();
        h.assertTrue(!hit.is(DamageTypeTags.BYPASSES_ARMOR) && bypass.is(DamageTypeTags.BYPASSES_ARMOR), "unexpected damage tags");

        // 10 incoming before armour (reduced to 4 after armour): whole suit costs 1000 * 10 * 1.5 = 15000 J
        float chargedDamage = suitHit(player, hit, 10, 4);
        int[] shares = {2250, 6000, 4500, 2250};
        for (int i = 0; i < 4; i++) {
            h.assertTrue(EnergyItem.energy(suit[i]) == cap - shares[i], "slot " + slots[i] + " drained " + (cap - EnergyItem.energy(suit[i])));
        }
        h.assertTrue(Math.abs(chargedDamage - 3.2F) < 1e-4F, "should take 20% off post-armour damage, got " + chargedDamage);

        // 20 incoming: 1000 * 20 * 2 = 40000 J > 2 * 15000 J
        for (ItemStack piece : suit) {
            EnergyItem.full(piece);
        }
        suitHit(player, hit, 20, 8);
        int heavyCost = 0;
        for (ItemStack piece : suit) {
            heavyCost += cap - EnergyItem.energy(piece);
        }
        h.assertTrue(heavyCost == 40_000 && heavyCost > 2 * 15_000, "heavy hit should cost more than twice half-size: " + heavyCost);

        // 20 just after a hit of 10: only the other 10 count
        for (ItemStack piece : suit) {
            EnergyItem.full(piece);
        }
        DamageContainer second = new DamageContainer(hit, 20);
        second.setReduction(DamageContainer.Reduction.INVULNERABILITY, 10);
        NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(player, second));
        h.assertTrue(EnergyItem.energy(suit[1]) == cap - shares[1], "should pay only for what is new, took " + (cap - EnergyItem.energy(suit[1])));

        // Never drains below 0
        ItemStack lowHelmet = ModItems.VOLT_HELMET.toStack();
        EnergyItem.charge(lowHelmet, 100);
        player.setItemSlot(EquipmentSlot.HEAD, lowHelmet);
        suitHit(player, hit, 10, 4);
        h.assertTrue(EnergyItem.energy(lowHelmet) == 0, "should clamp at 0");

        // Empty suit costs nothing and leaves damage higher than charged
        for (int i = 0; i < 4; i++) {
            suit[i] = ModItems.VOLT_SUIT.get(i).toStack();
            player.setItemSlot(slots[i], suit[i]);
        }
        float emptyDamage = suitHit(player, hit, 10, 4);
        h.assertTrue(emptyDamage == 4.0F && chargedDamage < emptyDamage, "empty suit should not reduce damage");
        for (ItemStack piece : suit) {
            h.assertTrue(EnergyItem.energy(piece) == 0, "empty suit costs nothing");
        }

        // Armour-bypassing damage costs nothing and is unchanged
        for (ItemStack piece : suit) {
            EnergyItem.full(piece);
        }
        float bypassDamage = suitHit(player, bypass, 10, 10);
        h.assertTrue(bypassDamage == 10.0F, "bypass damage should not be reduced");
        for (ItemStack piece : suit) {
            h.assertTrue(EnergyItem.energy(piece) == cap, "bypass damage costs nothing");
        }

        // Creative players pay nothing
        player.setGameMode(GameType.CREATIVE);
        suitHit(player, hit, 10, 4);
        for (ItemStack piece : suit) {
            h.assertTrue(EnergyItem.energy(piece) == cap, "creative pays nothing");
        }

        // Batteries charge the suit
        player.setGameMode(GameType.SURVIVAL);
        for (EquipmentSlot slot : slots) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }
        ItemStack emptyChest = ModItems.VOLT_CHESTPLATE.toStack();
        player.setItemSlot(EquipmentSlot.CHEST, emptyChest);
        ItemStack battery = EnergyItem.full(ModItems.BATTERY.toStack());
        player.getInventory().setItem(0, battery);
        player.getInventory().selected = 0;
        battery.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(EnergyItem.energy(emptyChest) == BatteryItem.CAPACITY && EnergyItem.energy(battery) == 0,
                "battery should charge volt suit, got " + EnergyItem.energy(emptyChest));
        h.succeed();
    }

    /** Charged Eclipse pieces match netherite (plus 40% reduction); empty pieces match leather; Volt keeps 0 knockback resistance. */
    @GameTest(template = EMPTY)
    public static void eclipseSuitAttributesAndReduction(GameTestHelper h) {
        int[] emptyArmor = {1, 3, 2, 1}, chargedArmor = {3, 8, 6, 3};
        Set<ResourceLocation> ids = new HashSet<>();
        for (int i = 0; i < ModItems.ECLIPSE_SUIT.size(); i++) {
            ItemStack volt = EnergyItem.full(ModItems.VOLT_SUIT.get(i).toStack());
            h.assertTrue(attribute(volt, Attributes.KNOCKBACK_RESISTANCE) == 0, "volt suit has no knockback resistance");

            ItemStack piece = ModItems.ECLIPSE_SUIT.get(i).toStack();
            h.assertFalse(piece.isDamageableItem() || piece.isEnchantable(), "no durability or enchanting: " + piece);
            h.assertTrue(attribute(piece, Attributes.ARMOR) == emptyArmor[i]
                    && attribute(piece, Attributes.ARMOR_TOUGHNESS) == 0
                    && attribute(piece, Attributes.KNOCKBACK_RESISTANCE) == 0, "empty eclipse piece should match leather: " + piece);
            EnergyItem.full(piece);
            h.assertTrue(attribute(piece, Attributes.ARMOR) == chargedArmor[i]
                    && attribute(piece, Attributes.ARMOR_TOUGHNESS) == 3
                    && Math.abs(attribute(piece, Attributes.KNOCKBACK_RESISTANCE) - 0.1) < 1e-6, "charged eclipse piece should match netherite: " + piece);
            for (var entry : piece.getAttributeModifiers().modifiers()) {
                if (entry.attribute().equals(Attributes.ARMOR)) {
                    h.assertTrue(ids.add(entry.modifier().id()), "modifier ids must not collide across slots: " + entry.modifier().id());
                }
            }
        }

        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "eclipse"));
        player.setGameMode(GameType.SURVIVAL);
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        ItemStack[] suit = new ItemStack[4];
        int cap = PoweredSuit.Tier.ECLIPSE.capacity;
        for (int i = 0; i < 4; i++) {
            suit[i] = EnergyItem.full(ModItems.ECLIPSE_SUIT.get(i).toStack());
            player.setItemSlot(slots[i], suit[i]);
        }
        DamageSource hit = h.getLevel().damageSources().cactus();
        float reduced = suitHit(player, hit, 10, 10);
        h.assertTrue(Math.abs(reduced - 6.0F) < 1e-4F, "full eclipse suit should take 40% off, got " + reduced);
        int[] shares = {2250, 6000, 4500, 2250};
        for (int i = 0; i < 4; i++) {
            h.assertTrue(EnergyItem.energy(suit[i]) == cap - shares[i], "slot " + slots[i] + " drained " + (cap - EnergyItem.energy(suit[i])));
        }
        h.succeed();
    }

    private static ServerPlayer novaPlayer(GameTestHelper h, int joules) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "nova"));
        player.setGameMode(GameType.SURVIVAL);
        for (DeferredItem<PoweredArmorItem> piece : ModItems.NOVA_SUIT) {
            ItemStack stack = piece.toStack();
            EnergyItem.charge(stack, joules);
            player.setItemSlot(piece.get().getEquipmentSlot(), stack);
        }
        return player;
    }

    /** Nearly every hit, at a price; and what is almost empty helps almost nothing. */
    @GameTest(template = EMPTY)
    public static void novaSuitTakesNearlyEveryHit(GameTestHelper h) {
        DamageSource hit = h.getLevel().damageSources().cactus();
        ServerPlayer full = novaPlayer(h, Integer.MAX_VALUE), poor = novaPlayer(h, 1), mixed = novaPlayer(h, Integer.MAX_VALUE);
        ItemStack chest = full.getItemBySlot(EquipmentSlot.CHEST);
        h.assertTrue(attribute(chest, Attributes.ARMOR) == 8 && attribute(chest, Attributes.ARMOR_TOUGHNESS) == 4
                && Math.abs(attribute(chest, Attributes.KNOCKBACK_RESISTANCE) - 0.2) < 1e-6, "charged chestplate");
        float left = suitHit(full, hit, 20, 10);
        h.assertTrue(Math.abs(left - 1.5F) < 1e-3F, "should take 85% off, left " + left);
        int paid = PoweredSuit.Tier.NOVA.capacity - EnergyItem.energy(chest);
        h.assertTrue(paid == 40_000, "40% of 2500 * 20 * 2, took " + paid);
        float almost = suitHit(poor, hit, 20, 10);
        h.assertTrue(almost > 9.99F && almost < 10 && EnergyItem.energy(poor.getItemBySlot(EquipmentSlot.CHEST)) == 0, "one joule should not stop a blast, left " + almost);
        mixed.setItemSlot(EquipmentSlot.CHEST, EnergyItem.full(ModItems.VOLT_CHESTPLATE.toStack()));
        float both = suitHit(mixed, hit, 20, 10);
        h.assertTrue(Math.abs(both - 10 * (1 - 0.6 * 0.85 - 0.4 * 0.2)) < 1e-3, "each piece for its own share, left " + both);
        h.succeed();
    }

    /** What goggles, electric leggings and spring boots do, only while it is charged. */
    @GameTest(template = EMPTY)
    public static void novaSuitHasTheGearBuiltIn(GameTestHelper h) {
        int joules = 1_000_000;
        ServerPlayer player = novaPlayer(h, joules);
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD), leggings = player.getItemBySlot(EquipmentSlot.LEGS), boots = player.getItemBySlot(EquipmentSlot.FEET);
        h.assertTrue(attribute(leggings, Attributes.MOVEMENT_SPEED) > 0 && attribute(boots, Attributes.JUMP_STRENGTH) > 0 && attribute(boots, Attributes.STEP_HEIGHT) > 0, "runs and jumps");
        h.assertTrue(attribute(ModItems.NOVA_LEGGINGS.toStack(), Attributes.MOVEMENT_SPEED) == 0 && attribute(EnergyItem.full(ModItems.ECLIPSE_LEGGINGS.toStack()), Attributes.MOVEMENT_SPEED) == 0,
                "not empty, nor the suit before");
        player.tickCount = 20;
        player.setSprinting(true);
        ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
        h.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION) && EnergyItem.energy(helmet) == joules - ElectricGear.SEEING && EnergyItem.energy(leggings) == joules - ElectricGear.RUNNING, "sees and runs");
        ElectricGear.onChange(new LivingEquipmentChangeEvent(player, EquipmentSlot.HEAD, helmet, EnergyItem.full(ModItems.GOGGLES.toStack())));
        h.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "goggles instead see as well");
        LivingFallEvent fall = new LivingFallEvent(player, 23, 1);
        ElectricGear.onFall(fall);
        h.assertTrue(fall.isCanceled() && EnergyItem.energy(boots) == joules - 20 * ElectricGear.FALL, "catches falls");
        h.succeed();
    }

    /** With the key: off at once, stays off, costs nothing, and on again. */
    @GameTest(template = EMPTY)
    public static void nightVisionCanBeSwitchedOff(GameTestHelper h) {
        for (ItemStack worn : List.of(EnergyItem.full(ModItems.GOGGLES.toStack()), EnergyItem.full(ModItems.NOVA_HELMET.toStack()))) {
            ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "switch"));
            h.assertFalse(ElectricGear.switchNightVision(player), "wears nothing");
            player.setItemSlot(EquipmentSlot.HEAD, worn);
            player.tickCount = 20;
            ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
            h.assertTrue(ElectricGear.switchNightVision(player) && !player.hasEffect(MobEffects.NIGHT_VISION), "off at once");
            int left = EnergyItem.energy(worn);
            ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
            h.assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION) && EnergyItem.energy(worn) == left, "stays off for nothing");
            ElectricGear.switchNightVision(player);
            ElectricGear.onPlayerTick(new PlayerTickEvent.Post(player));
            h.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "and on again");
        }
        h.succeed();
    }

    /** Boots that can't pay for all of a fall only take a part of it. */
    @GameTest(template = EMPTY)
    public static void almostEmptyBootsCatchPartOfAFall(GameTestHelper h) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "faller"));
        ItemStack boots = ModItems.SPRING_BOOTS.toStack();
        EnergyItem.charge(boots, 10 * ElectricGear.FALL);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        LivingFallEvent fall = new LivingFallEvent(player, 43, 1); // 40 too many
        ElectricGear.onFall(fall);
        h.assertTrue(!fall.isCanceled() && Math.abs(fall.getDamageMultiplier() - 0.75F) < 1e-3F && EnergyItem.energy(boots) == 0, "a quarter less, was " + fall.getDamageMultiplier());
        h.succeed();
    }

    /** The Eclipse piece counts, not the charged goggles beside it, even if it is empty itself. */
    @GameTest(template = EMPTY)
    public static void novaSuitUpgradeKeepsTheRightCharge(GameTestHelper h) {
        ItemStack n = ModItems.NIOBIUM_PLATE.toStack(), m = ModItems.MOON_CRYSTAL.toStack(), e = ItemStack.EMPTY;
        List<ItemStack> built = List.of(EnergyItem.full(ModItems.GOGGLES.toStack()), new ItemStack(ModBlocks.LITHIUM_CELL), EnergyItem.full(ModItems.ELECTRIC_LEGGINGS.toStack()), EnergyItem.full(ModItems.SPRING_BOOTS.toStack()));
        for (int joules : new int[] {0, 1_234_567}) {
            for (int i = 0; i < 4; i++) {
                ItemStack old = ModItems.ECLIPSE_SUIT.get(i).toStack(), side = i == 0 || i == 3 ? e : n;
                EnergyItem.charge(old, joules);
                PoweredSuit.fillOxygen(old, 700);
                CraftingInput grid = CraftingInput.of(3, 3, List.of(n, m, n, n, old, n, side, built.get(i), side));
                ItemStack made = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel())
                        .map(r -> r.value().assemble(grid, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
                h.assertTrue(made.is(ModItems.NOVA_SUIT.get(i)) && EnergyItem.energy(made) == joules && PoweredSuit.oxygen(made) == (i == 1 ? 700 : 0),
                        made + " has " + EnergyItem.energy(made) + " J of " + joules + " and " + PoweredSuit.oxygen(made) + " mB");
            }
        }
        h.succeed();
    }

    /** Upgrading Volt pieces to Eclipse keeps their charge, and ignores components on the glass tank. */
    @GameTest(template = EMPTY)
    public static void eclipseSuitUpgradeKeepsCharge(GameTestHelper h) {
        ItemStack t = ModItems.TITANIUM_PLATE.toStack(), m = ModItems.MOON_CRYSTAL.toStack(), c = ModItems.CIRCUIT.toStack(),
                o = new ItemStack(ModBlocks.TANKS.get(TankMaterial.GLASS)), e = ItemStack.EMPTY;
        int charge = 123_456;
        ItemStack vh = ModItems.VOLT_HELMET.toStack(), vc = ModItems.VOLT_CHESTPLATE.toStack(),
                vl = ModItems.VOLT_LEGGINGS.toStack(), vb = ModItems.VOLT_BOOTS.toStack();
        for (ItemStack piece : List.of(vh, vc, vl, vb)) {
            EnergyItem.charge(piece, charge);
        }
        List<List<ItemStack>> grids = List.of(
                List.of(t, m, t, t, vh, t, e, c, e),
                List.of(t, m, t, t, vc, t, t, o, t),
                List.of(t, c, t, t, vl, t, t, e, t),
                List.of(t, e, t, t, vb, t, e, c, e));
        for (int i = 0; i < 4; i++) {
            CraftingInput grid = CraftingInput.of(3, 3, grids.get(i));
            ItemStack made = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel())
                    .map(r -> r.value().assemble(grid, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
            h.assertTrue(made.is(ModItems.ECLIPSE_SUIT.get(i)) && EnergyItem.energy(made) == charge,
                    "upgraded piece should keep charge, got " + made + " with " + EnergyItem.energy(made));
        }

        // Empty Volt chestplate + water-filled glass tank must not copy water onto the Eclipse chestplate
        ItemStack waterTank = o.copy();
        waterTank.set(ModDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 1000)));
        CraftingInput wetGrid = CraftingInput.of(3, 3, List.of(t, m, t, t, ModItems.VOLT_CHESTPLATE.toStack(), t, t, waterTank, t));
        ItemStack dryChest = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, wetGrid, h.getLevel())
                .map(r -> r.value().assemble(wetGrid, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
        h.assertTrue(dryChest.is(ModItems.ECLIPSE_CHESTPLATE) && PoweredSuit.oxygen(dryChest) == 0 && !dryChest.has(ModDataComponents.FLUID),
                "must not copy fluid from the glass tank");
        h.succeed();
    }

    /** Right-clicking a tank fills the Eclipse Chestplate with oxygen, refuses other fluids, and saves it on the stack. */
    @GameTest(template = EMPTY)
    public static void eclipseSuitOxygenTankFilling(GameTestHelper h) {
        BlockPos tankPos = new BlockPos(2, 2, 2), absPos = h.absolutePos(tankPos);
        h.setBlock(tankPos, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        TankBlockEntity tank = h.getBlockEntity(tankPos);
        tank.tank.fill(new FluidStack(ModFluids.OXYGEN, 3000), IFluidHandler.FluidAction.EXECUTE);

        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack chest = ModItems.ECLIPSE_CHESTPLATE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, chest);
        h.getLevel().getBlockState(absPos).useItemOn(chest, h.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false));
        ItemStack filled = player.getMainHandItem();
        h.assertTrue(PoweredSuit.oxygen(filled) == PoweredSuit.Tier.ECLIPSE.oxygen && tank.tank.getFluidAmount() == 1000,
                "should fill 2000 mB from tank, has " + PoweredSuit.oxygen(filled) + ", tank left " + tank.tank.getFluidAmount());
        h.assertTrue(filled.has(ModDataComponents.FLUID) && PoweredSuit.oxygen(filled.copy()) == PoweredSuit.Tier.ECLIPSE.oxygen,
                "oxygen should be saved on the stack");
        IFluidHandlerItem handler = filled.getCapability(Capabilities.FluidHandler.ITEM);
        h.assertTrue(handler != null && handler.drain(100, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "oxygen only goes in");

        // Refuses water
        tank.tank.drain(3000, IFluidHandler.FluidAction.EXECUTE);
        tank.tank.fill(new FluidStack(Fluids.WATER, 3000), IFluidHandler.FluidAction.EXECUTE);
        ItemStack empty = ModItems.ECLIPSE_CHESTPLATE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, empty);
        h.getLevel().getBlockState(absPos).useItemOn(empty, h.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false));
        h.assertTrue(PoweredSuit.oxygen(player.getMainHandItem()) == 0 && !player.getMainHandItem().has(ModDataComponents.FLUID)
                && tank.tank.getFluidAmount() == 3000, "should refuse water");
        h.succeed();
    }

    /** It floats in front of the player, flies on when they let go, and costs energy all the while. Players and bosses don't. */
    @GameTest(template = EMPTY)
    public static void tractorBeamHoldsCreatures(GameTestHelper h) {
        var pig = h.spawn(EntityType.PIG, new BlockPos(3, 2, 6));
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(p -> h.setBlock(p, Blocks.STONE));
        ServerPlayer player = shooter(h, MiningLaserItem.Mode.MINING);
        ItemStack beam = EnergyItem.full(ModItems.TRACTOR_BEAM.toStack());
        player.setItemInHand(InteractionHand.MAIN_HAND, beam);
        pig.setPos(h.absoluteVec(new Vec3(3.5, 2, 6.5)));
        shoot(player);
        h.assertTrue(player.isUsingItem(), "should have caught it");
        player.moveTo(player.getX(), player.getY(), player.getZ(), 0, -40);
        int[] left = {30};
        h.onEachTick(() -> {
            if (left[0]-- > 0) {
                beam.getItem().onUseTick(h.getLevel(), player, beam, left[0]);
            }
        });
        h.runAfterDelay(29, () -> {
            h.assertTrue(pig.getY() > h.absolutePos(BlockPos.ZERO).getY() + 3.5, "should float, is at " + h.relativeVec(pig.position()));
            h.assertTrue(pig.distanceTo(player) < 6, "in front of them");
            h.assertTrue(EnergyItem.energy(beam) < TractorBeamItem.CAPACITY - 20 * TractorBeamItem.JOULES, "for energy");
            h.assertFalse(TractorBeamItem.canHold(player) || TractorBeamItem.canHold(EntityType.WITHER.create(h.getLevel())), "neither players nor bosses");
            pig.discard();
            beam.getItem().onUseTick(h.getLevel(), player, beam, 1);
            h.assertFalse(player.isUsingItem(), "lets go of what is gone");
            h.succeed();
        });
    }

    /** What is in the stream burns, and what is behind a wall does not; leaves and ice go; and an empty one does nothing. */
    @GameTest(template = EMPTY)
    public static void flamethrowerBurns(GameTestHelper h) {
        BlockPos.betweenClosed(0, 0, 0, 7, 4, 7).forEach(pos -> h.setBlock(pos, pos.getX() % 7 == 0 || pos.getZ() % 7 == 0 || pos.getY() % 4 == 0 ? Blocks.STONE : Blocks.AIR));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(1.5, 1, 2.5)));
        ItemStack thrower = ModItems.FLAMETHROWER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, thrower);
        h.assertFalse(thrower.use(h.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "empty");
        ItemTank tank = FlamethrowerItem.tank(thrower);
        h.assertTrue(tank.fill(new FluidStack(Fluids.WATER, 100), IFluidHandler.FluidAction.EXECUTE) == 0 && tank.fill(new FluidStack(ModFluids.DIESEL.source, 100), IFluidHandler.FluidAction.EXECUTE) == 100
                && tank.fill(new FluidStack(ModFluids.BIODIESEL.source, 9000), IFluidHandler.FluidAction.EXECUTE) == FlamethrowerItem.CAPACITY - 100, "takes both kinds of diesel, but no water");

        Zombie near = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 1, 2.5)), beside = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 1, 5.5));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, near.getBoundingBox().getCenter());
        fire(h, player, thrower, 1);
        h.assertTrue(near.getHealth() < near.getMaxHealth() && near.isOnFire(), "in the stream");
        h.assertTrue(beside.getHealth() == beside.getMaxHealth(), "beside it");
        h.assertTrue(ItemTank.amount(thrower) == FlamethrowerItem.CAPACITY - FlamethrowerItem.THIRST, "costs diesel");
        near.discard();

        BlockPos.betweenClosed(3, 1, 1, 3, 3, 6).forEach(pos -> h.setBlock(pos, Blocks.GLASS));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, beside.getBoundingBox().getCenter());
        fire(h, player, thrower, FlamethrowerItem.INTERVAL * 3);
        h.assertTrue(beside.getHealth() == beside.getMaxHealth(), "behind glass");
        beside.discard();

        BlockPos leaves = new BlockPos(3, 2, 2);
        h.setBlock(leaves, Blocks.OAK_LEAVES);
        h.setBlock(leaves.above(), Blocks.ICE);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, h.absoluteVec(leaves.getCenter()));
        fire(h, player, thrower, 1);
        h.assertBlockPresent(Blocks.AIR, leaves);
        h.assertBlockPresent(Blocks.WATER, leaves.above());
        h.assertBlockPresent(Blocks.GLASS, leaves.below());

        ItemTank.use(thrower, ItemTank.amount(thrower));
        h.setBlock(leaves, Blocks.OAK_LEAVES);
        fire(h, player, thrower, 1);
        h.assertBlockPresent(Blocks.OAK_LEAVES, leaves);
        h.getLevel().getServer().getPlayerList().remove(player);
        h.succeed();
    }

    private static void fire(GameTestHelper h, ServerPlayer player, ItemStack thrower, int ticks) {
        for (int i = 0; i < ticks; i++) {
            thrower.getItem().onUseTick(h.getLevel(), player, thrower, thrower.getUseDuration(player) - i);
        }
    }
}
