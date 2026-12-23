package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import io.github.nishiki001.rttc.content.paint.PaintSprayerItem;
import java.util.stream.Stream;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.dev.DevShots;
import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.content.gear.BackpackItem;
import io.github.nishiki001.rttc.content.manual.ManualItem;
import io.github.nishiki001.rttc.content.radio.RadioBlockEntity;
import io.github.nishiki001.rttc.content.rail.RoutingRailBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModMenus;
import io.github.nishiki001.rttc.registry.ModParticles;
import io.github.nishiki001.rttc.world.classic.ClassicWorld;
import io.github.nishiki001.rttc.world.classic.ClassicWorldPayload;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only entry point. Never referenced from common code. */
@Mod(value = RTTC.MODID, dist = Dist.CLIENT)
public final class RTTCClient {
    public RTTCClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(ForcedProgrammerArt::onAddPackFinders);
        modBus.addListener(RegisterSpriteSourceTypesEvent.class, e -> e.register(RTTC.id("brighten"), BrightenedTextures.TYPE));
        modBus.addListener(RegisterMenuScreensEvent.class, e -> {
            e.register(ModMenus.BLOOMERY.get(), BloomeryScreen::new);
            e.register(ModMenus.CRUCIBLE.get(), CrucibleScreen::new);
            e.register(ModMenus.STEAM_BLOOMERY.get(), BloomeryScreen::steam);
            e.register(ModMenus.STEAM_CRUCIBLE.get(), CrucibleScreen::steam);
            e.register(ModMenus.BLAST_FURNACE.get(), BlastFurnaceScreen::new);
            e.register(ModMenus.SORTING_PIPE.get(), SortingPipeScreen::new);
            e.register(ModMenus.ELECTRIC_MACHINE.get(), ElectricScreen::new);
            e.register(ModMenus.PANEL.get(), PanelScreen::new);
            ModMenus.HIVES.values().forEach(menu -> e.register(menu.get(), HiveScreen::new));
            e.register(ModMenus.ACCUMULATOR.get(), AccumulatorScreen::new);
            e.register(ModMenus.CULTIVATOR.get(), CultivatorScreen::new);
            e.register(ModMenus.REACTOR.get(), ReactorScreen::new);
            e.register(ModMenus.KEYPAD.get(), KeypadScreen::new);
            e.register(ModMenus.WORKBENCH.get(), WorkbenchScreen::new);
            e.register(ModMenus.BACKPACK.get(), ContainerScreen::new);
            ModMenus.METAL_CHESTS.values().forEach(menu -> e.register(menu.get(), MetalChestScreen::new));
        });
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, e -> {
            e.registerBlockEntityRenderer(ModBlockEntities.WATER_WHEEL.get(), RotorRenderer.WaterWheel::new);
            e.registerBlockEntityRenderer(ModBlockEntities.WINDMILL.get(), RotorRenderer.Windmill::new);
            e.registerBlockEntityRenderer(ModBlockEntities.BELLOWS.get(), BellowsRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.AGITATED_VAT.get(), AgitatedVatRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.STEAM_ENGINE.get(), SteamRenderers.Engine::new);
            e.registerEntityRenderer(ModEntities.DYNAMITE.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer(ModEntities.WEATHER_ROCKET.get(), context -> new ThrownItemRenderer<>(context, 2, true));
            e.registerEntityRenderer(ModEntities.PRIMED_CHARGE.get(), TntRenderer::new);
            e.registerEntityRenderer(ModEntities.NUKE_BLAST.get(), NoopRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.CRATE.get(), CrateRenderer::new);
            e.registerEntityRenderer(ModEntities.LIFT_CAGE.get(), LiftCageRenderer::new);
            e.registerEntityRenderer(ModEntities.TUBE_RIDE.get(), NoopRenderer::new);
            e.registerEntityRenderer(ModEntities.ROCKET_SEAT.get(), NoopRenderer::new);
            e.registerEntityRenderer(ModEntities.GRAPPLE_HOOK.get(), GrappleHookRenderer::new);
            e.registerEntityRenderer(ModEntities.ZIP_SEAT.get(), NoopRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.DISPLAY_BOARD.get(), DisplayBoardRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.LEVEL_CROSSING.get(), LevelCrossingRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.RADAR.get(), RadarRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.NEON_SIGN.get(), NeonSignRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.PARCEL_OFFICE.get(), ParcelOfficeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.MISSION_CONTROL.get(), MoonRocketRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.SHOWCASE.get(), ShowcaseRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.WEATHER_STATION.get(), WeatherStationRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.STATION_CLOCK.get(), StationClockRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.ZIP_POST.get(), context -> new RopeRenderer<>(LiftCageRenderer.ROPE));
            e.registerBlockEntityRenderer(ModBlockEntities.POWER_POLE.get(), context -> new RopeRenderer<>(RopeRenderer.WIRE));
            e.registerEntityRenderer(ModEntities.HOT_AIR_BALLOON.get(), HotAirBalloonRenderer::new);
            e.registerEntityRenderer(ModEntities.STEAMBOAT.get(), SteamboatRenderer::new);
            e.registerEntityRenderer(ModEntities.ROAD_CAR.get(), RoadCarRenderer::new);
            e.registerEntityRenderer(ModEntities.TANK_CART.get(), TankCartRenderer::new);
            e.registerEntityRenderer(ModEntities.LOCOMOTIVE.get(), context -> new LocomotiveRenderer<>(context, LocomotiveRenderer.STEAM));
            e.registerEntityRenderer(ModEntities.DIESEL_LOCOMOTIVE.get(), context -> new LocomotiveRenderer<>(context, LocomotiveRenderer.DIESEL));
            e.registerEntityRenderer(ModEntities.TUNNEL_BORE.get(), TunnelBoreRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.CULTIVATOR.get(), CultivatorRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.FAN.get(), FanRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.STAMP_MILL.get(), StampMillRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.BEAM_ENGINE.get(), BeamEngineRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.TRIP_HAMMER.get(), SteamRenderers.TripHammer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.DRILL.get(), DrillRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.PUMP.get(), PumpRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.FILLER.get(), AreaMachineRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.SENTRY_GUN.get(), SentryGunRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.BUILDER.get(), AreaMachineRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.QUARRY.get(), QuarryRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.PROJECTOR.get(), ForceFieldRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.REACTOR.get(), NuclearRenderers.Reactor::new);
            e.registerBlockEntityRenderer(ModBlockEntities.REFINERY.get(), OilRenderers.Refinery::new);
            e.registerBlockEntityRenderer(ModBlockEntities.DIESEL_ENGINE.get(), OilRenderers.Engine::new);
            e.registerBlockEntityRenderer(ModBlockEntities.STEAM_TURBINE.get(), NuclearRenderers.Turbine::new);
            e.registerBlockEntityRenderer(ModBlockEntities.ITEM_PIPE.get(), ItemPipeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.SORTING_PIPE.get(), ItemPipeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.EXTRACTOR_PIPE.get(), ItemPipeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.ACTUATOR.get(), SteamRenderers.Actuator::new);
            e.registerBlockEntityRenderer(ModBlockEntities.TANK.get(), TankRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.FLUID_PIPE.get(), FluidPipeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.FLUID_EXTRACTOR_PIPE.get(), FluidPipeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.SHEARER.get(), ShearerRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.CENTRIFUGE.get(), CentrifugeRenderer::new);
            e.registerBlockEntityRenderer(ModBlockEntities.METAL_CHEST.get(), MetalChestRenderer::new);
        });
        modBus.addListener(RegisterClientExtensionsEvent.class, e -> e.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return RTTC.id("block/steam");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return getStillTexture();
            }
        }, ModFluids.STEAM_TYPE));
        modBus.addListener(RegisterClientExtensionsEvent.class, e -> {
            e.registerFluidType(LiquidLook.tinted(0xFF6B4220), ModFluids.CREOSOTE.type);
            e.registerFluidType(new LiquidLook(RTTC.id("block/oil_still"), RTTC.id("block/oil_flow"), 0xFFFFFFFF, 0xFF101014), ModFluids.OIL.type);
            e.registerFluidType(LiquidLook.tinted(0xFF7FE02A), ModFluids.EXPERIENCE.type);
            e.registerFluidType(LiquidLook.tinted(0xFFD09A30), ModFluids.DIESEL.type);
            e.registerFluidType(new LiquidLook(RTTC.id("block/tar_still"), RTTC.id("block/tar_flow"), 0xFFFFFFFF, 0xFF1A130C), ModFluids.TAR.type);
        });
        modBus.addListener(RegisterClientExtensionsEvent.class,
                e -> ModItems.METAL_CHESTS.forEach(chest -> e.registerItem(MetalChestRenderer.ITEM, chest.get())));
        modBus.addListener(RegisterParticleProvidersEvent.class, e -> {
            e.registerSpriteSet(ModParticles.BLAST_SMOKE.get(), BlastSmokeParticle.Provider::new);
            e.registerSpriteSet(ModParticles.BEE.get(), BeeParticle.Provider::new);
        });
        modBus.addListener(RegisterDimensionSpecialEffectsEvent.class, e -> e.register(RTTC.id("moon"), new MoonSky()));
        modBus.addListener(EntityRenderersEvent.AddLayers.class, e -> e.getSkins().forEach(skin -> {
            if (e.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new HangGliderLayer(renderer));
            }
        }));
        modBus.addListener(ModelEvent.RegisterAdditional.class, e -> {
            e.register(HangGliderLayer.WING);
            e.register(RotorRenderer.WaterWheel.WHEEL);
            e.register(RotorRenderer.Windmill.HUB);
            e.register(RotorRenderer.Windmill.SAIL);
            e.register(BellowsRenderer.LEATHER);
            e.register(BellowsRenderer.BOARD);
            e.register(AgitatedVatRenderer.PROPELLER);
            e.register(SteamRenderers.FLYWHEEL);
            e.register(SteamRenderers.HAMMER_HEAD);
            e.register(SteamRenderers.COLLAR);
            e.register(FanRenderer.BLADES);
            e.register(CentrifugeRenderer.FRAME);
            e.register(SentryGunRenderer.GUN);
            e.register(TunnelBoreRenderer.HEAD);
            LocomotiveRenderer.STEAM.register(e);
            LocomotiveRenderer.DIESEL.register(e);
            LocomotiveRenderer.BORE.register(e);
            e.register(HotAirBalloonRenderer.BASKET);
            e.register(SteamboatRenderer.HULL);
            e.register(SteamboatRenderer.WHEEL);
            e.register(RoadCarRenderer.BODY);
            e.register(RoadCarRenderer.WHEEL);
            e.register(WeatherStationRenderer.CUPS);
            e.register(HotAirBalloonRenderer.CLOTH);
            e.register(HotAirBalloonRenderer.FLAME);
            e.register(LiftCageRenderer.CAGE);
            e.register(LiftCageRenderer.ROPE);
            e.register(RopeRenderer.WIRE);
            e.register(LevelCrossingRenderer.ARM);
            e.register(LevelCrossingRenderer.LAMP);
            e.register(StampMillRenderer.STAMP);
            e.register(PumpRenderer.HOSE);
            e.register(OilRenderers.PISTON);
            MoonRocketRenderer.STAGES.stream().distinct().forEach(e::register);
            e.register(StampMillRenderer.CAM);
            e.register(StampMillRenderer.GUIDE);
            e.register(BeamEngineRenderer.BEAM);
            e.register(BeamEngineRenderer.CRANK);
            e.register(BeamEngineRenderer.BEARING_BLOCK);
            e.register(BeamEngineRenderer.PIVOT_BLOCK);
            e.register(BeamEngineRenderer.ROD);
            e.register(DrillRenderer.ROD);
            e.register(DrillRenderer.BIT);
            e.register(QuarryRenderer.BEAM);
            e.register(QuarryRenderer.BEAM_BEGIN);
            e.register(QuarryRenderer.BEAM_END);
            e.register(QuarryRenderer.POST_TOP);
            ItemPipeRenderer.sleeves().forEach(e::register);
            e.register(ShearerRenderer.ROLLER);
            e.register(NuclearRenderers.FUEL_ROD);
            e.register(NuclearRenderers.CHANNEL);
            e.register(NuclearRenderers.REFLECTOR);
            e.register(NuclearRenderers.BRONZE_BLADES);
            e.register(NuclearRenderers.STEEL_BLADES);
            e.register(QuarryRenderer.HEAD);
        });
        modBus.addListener(RegisterGuiLayersEvent.class, e -> e.registerAbove(VanillaGuiLayers.HOTBAR, RTTC.id("worn_gear"), WornGear::render));
        NeoForge.EVENT_BUS.addListener(WornGear::onInput);
        FlashPayload.clientHandler = FlashRenderer::add;
        NeoForge.EVENT_BUS.addListener(FlashRenderer::render);
        modBus.addListener(ClassicLook::wrapModels);
        modBus.addListener(ClassicLook::blockColors);
        NeoForge.EVENT_BUS.addListener(CouplingRenderer::onJoin);
        NeoForge.EVENT_BUS.addListener(CouplingRenderer::onLeave);
        NeoForge.EVENT_BUS.addListener(CouplingRenderer::onUnload);
        NeoForge.EVENT_BUS.addListener(CouplingRenderer::render);
        modBus.addListener(ClassicLook::itemColors);
        modBus.addListener(RegisterColorHandlersEvent.Block.class, e -> e.register((state, level, pos, layer) -> {
            int color = state.getValue(RoutingRailBlock.COLOR);
            return color == 0 ? -1 : DyeColor.byId(color - 1).getTextureDiffuseColor();
        }, ModBlocks.ROUTING_RAIL.get()));
        modBus.addListener(RegisterColorHandlersEvent.Block.class, e -> e.register((state, level, pos, layer) -> state.getValue(DyedBlock.COLOUR).getTextureDiffuseColor(), ModBlocks.ENDER_CRATE.get(), ModBlocks.ENDER_TANK.get(), ModBlocks.SMOKE_MACHINE.get()));
        modBus.addListener(RegisterColorHandlersEvent.Item.class, e -> e.register((stack, layer) -> DyedBlock.colour(stack).getTextureDiffuseColor(), ModBlocks.ENDER_CRATE, ModBlocks.ENDER_TANK, ModBlocks.SMOKE_MACHINE));
        modBus.addListener(RegisterColorHandlersEvent.Block.class, e -> e.register((state, level, pos, knob) ->
                level != null && pos != null && level.getBlockEntity(pos) instanceof RadioBlockEntity radio ? radio.colour(knob).getTextureDiffuseColor() : -1, ModBlocks.RADIO.get()));
        modBus.addListener(RegisterColorHandlersEvent.Block.class, e -> Stream.of(ModBlocks.REDSTONE_CABLES, ModBlocks.NEON_TUBES).forEach(blocks -> blocks.forEach((color, cable) -> e.register((state, level, pos, layer) -> color.getTextureDiffuseColor(), cable.get()))));
        modBus.addListener(RegisterColorHandlersEvent.Item.class, e -> Stream.of(ModBlocks.REDSTONE_CABLES, ModBlocks.NEON_TUBES).forEach(blocks -> blocks.forEach((color, cable) -> e.register((stack, layer) -> layer == 0 ? color.getTextureDiffuseColor() : -1, cable))));
        modBus.addListener(RegisterColorHandlersEvent.Item.class,
                e -> e.register((stack, layer) -> layer == 0 ? DyedItemColor.getOrDefault(stack, BackpackItem.LEATHER) : -1, ModItems.BACKPACK));
        modBus.addListener(RegisterColorHandlersEvent.Item.class, e -> e.register((stack, layer) -> layer == 1 ? PaintSprayerItem.tint(stack) : -1, ModItems.PAINT_SPRAYER));
        modBus.addListener(ClassicTextures::onAddPackFinders);
        ClassicWorldPayload.clientHandler = classic -> {
            ClassicWorld.setActive(classic);
            ClassicLook.setActive(classic);
            return ClassicTextures.setOn(classic);
        };
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, e -> ClassicWorld.setActive(false));
        ManualItem.open = ManualScreen::open;
        modBus.addListener(RegisterKeyMappingsEvent.class, e -> {
            e.register(ManualScreen.KEY);
            e.register(HornKey.KEY);
        });
        NeoForge.EVENT_BUS.addListener(HornKey::onTick);
        NeoForge.EVENT_BUS.addListener(ManualScreen::onTick);
        NeoForge.EVENT_BUS.addListener(ManualScreen::onKey);
        DevShots.registerIfRequested(); // dev only, inactive without -Drttc.devshots
    }
}
