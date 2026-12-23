package io.github.nishiki001.rttc.content.orchard;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRegistries;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Our own kinds of wood, with all that vanilla makes of one but signs and boats. */
public enum Timber {
    WALNUT(MapColor.TERRACOTTA_BROWN, MapColor.COLOR_BROWN), MAPLE(MapColor.SAND, MapColor.STONE);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final TagKey<Block> logs = TagKey.create(Registries.BLOCK, RTTC.id(this.id + "_logs"));
    public final TagKey<Item> logItems = TagKey.create(Registries.ITEM, RTTC.id(this.id + "_logs"));
    private final MapColor inside, bark;

    Timber(MapColor inside, MapColor bark) {
        this.inside = inside;
        this.bark = bark;
    }

    /** The blocks. */
    public record Parts(DeferredBlock<RotatedPillarBlock> log, DeferredBlock<RotatedPillarBlock> wood, DeferredBlock<RotatedPillarBlock> strippedLog, DeferredBlock<RotatedPillarBlock> strippedWood,
            DeferredBlock<Block> planks, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab, DeferredBlock<FenceBlock> fence, DeferredBlock<FenceGateBlock> gate,
            DeferredBlock<DoorBlock> door, DeferredBlock<TrapDoorBlock> trapdoor, DeferredBlock<PressurePlateBlock> plate, DeferredBlock<ButtonBlock> button) {
        public List<DeferredBlock<? extends Block>> all() {
            return List.of(this.log, this.wood, this.strippedLog, this.strippedWood, this.planks, this.stairs, this.slab, this.fence, this.gate, this.door, this.trapdoor, this.plate, this.button);
        }

        /** For vanilla's recipes. */
        public BlockFamily family() {
            return new BlockFamily.Builder(this.planks.get()).stairs(this.stairs.get()).slab(this.slab.get()).fence(this.fence.get()).fenceGate(this.gate.get()).door(this.door.get()).trapdoor(this.trapdoor.get())
                    .pressurePlate(this.plate.get()).button(this.button.get()).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
        }
    }

    public Parts register() {
        DeferredBlock<Block> planks = block("planks", Blocks.OAK_PLANKS, this.inside, Block::new);
        return new Parts(
                ModRegistries.BLOCKS.register(this.id + "_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                        .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS).isVertical() ? this.inside : this.bark))),
                block("wood", Blocks.OAK_WOOD, this.bark, RotatedPillarBlock::new),
                ModRegistries.BLOCKS.register("stripped_" + this.id + "_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG).mapColor(this.inside))),
                ModRegistries.BLOCKS.register("stripped_" + this.id + "_wood", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD).mapColor(this.inside))),
                planks,
                block("stairs", Blocks.OAK_STAIRS, this.inside, p -> new StairBlock(planks.get().defaultBlockState(), p)),
                block("slab", Blocks.OAK_SLAB, this.inside, SlabBlock::new),
                block("fence", Blocks.OAK_FENCE, this.inside, FenceBlock::new),
                block("fence_gate", Blocks.OAK_FENCE_GATE, this.inside, p -> new FenceGateBlock(WoodType.OAK, p)),
                block("door", Blocks.OAK_DOOR, this.inside, p -> new DoorBlock(BlockSetType.OAK, p)),
                block("trapdoor", Blocks.OAK_TRAPDOOR, this.inside, p -> new TrapDoorBlock(BlockSetType.OAK, p)),
                block("pressure_plate", Blocks.OAK_PRESSURE_PLATE, this.inside, p -> new PressurePlateBlock(BlockSetType.OAK, p)),
                block("button", Blocks.OAK_BUTTON, this.inside, p -> new ButtonBlock(BlockSetType.OAK, 30, p)));
    }

    private <B extends Block> DeferredBlock<B> block(String name, Block like, MapColor colour, Function<BlockBehaviour.Properties, B> make) {
        return ModRegistries.BLOCKS.register(this.id + "_" + name, () -> make.apply(BlockBehaviour.Properties.ofFullCopy(like).mapColor(colour)));
    }

    /** It burns as vanilla's does. */
    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            ModBlocks.TIMBER.values().forEach(parts -> {
                Stream.of(parts.log, parts.wood, parts.strippedLog, parts.strippedWood).forEach(log -> fire.setFlammable(log.get(), 5, 5));
                Stream.of(parts.planks, parts.stairs, parts.slab, parts.fence, parts.gate).forEach(planks -> fire.setFlammable(planks.get(), 5, 20));
            });
            fire.setFlammable(ModBlocks.MAPLE_LEAVES.get(), 30, 60);
        });
    }
}
