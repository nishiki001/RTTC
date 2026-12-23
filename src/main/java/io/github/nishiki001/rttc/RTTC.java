package io.github.nishiki001.rttc;

import io.github.nishiki001.rttc.content.arcade.ArcadePayloads;
import io.github.nishiki001.rttc.content.biofuel.PlantOil;
import io.github.nishiki001.rttc.content.cablecar.CableCar;
import io.github.nishiki001.rttc.content.comfort.Graves;
import io.github.nishiki001.rttc.content.comfort.SleepingBagBlock;
import io.github.nishiki001.rttc.content.desk.DeskPayloads;
import io.github.nishiki001.rttc.content.export.ExportGoods;
import io.github.nishiki001.rttc.content.gear.NightVision;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.content.party.ConfettiItem;
import io.github.nishiki001.rttc.content.raid.Raider;
import io.github.nishiki001.rttc.content.rail.Horn;
import io.github.nishiki001.rttc.content.rail.ScheduleMenu;
import io.github.nishiki001.rttc.content.storm.LightningTowers;
import io.github.nishiki001.rttc.machine.PanelPayload;
import net.neoforged.bus.api.EventPriority;
import io.github.nishiki001.rttc.content.gear.HangGliderItem;
import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.content.parcel.ParcelOrder;
import io.github.nishiki001.rttc.content.village.Engineer;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import io.github.nishiki001.rttc.content.monster.MonsterBait;
import io.github.nishiki001.rttc.machine.Carrier;
import com.mojang.logging.LogUtils;
import io.github.nishiki001.rttc.content.anchor.WorldAnchorBlockEntity;
import io.github.nishiki001.rttc.content.copper.PlainCopper;
import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.content.gear.DivingHelmetItem;
import io.github.nishiki001.rttc.content.gear.ElectricGear;
import io.github.nishiki001.rttc.content.gear.JetpackItem;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.gear.ZeroGItem;
import io.github.nishiki001.rttc.content.lift.LiftCage;
import io.github.nishiki001.rttc.content.mischief.Explosives;
import io.github.nishiki001.rttc.content.rail.Locomotive;
import io.github.nishiki001.rttc.content.rail.Trains;
import io.github.nishiki001.rttc.content.scrap.ScrapBoxItem;
import io.github.nishiki001.rttc.content.stoneage.CharcoalPit;
import io.github.nishiki001.rttc.content.storage.CrateBlock;
import io.github.nishiki001.rttc.data.RTTCDataGen;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.network.SettlingNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRegistries;
import io.github.nishiki001.rttc.world.classic.ClassicWorld;
import io.github.nishiki001.rttc.world.classic.ClassicWorldPayload;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slf4j.Logger;

@Mod(RTTC.MODID)
public final class RTTC {
    public static final String MODID = "rttc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RTTC(IEventBus modBus, ModContainer container) {
        ModRegistries.register(modBus);
        modBus.addListener(RTTCDataGen::gather);
        modBus.addListener(Explosives::onSetup);
        modBus.addListener(ScrapBoxItem::onSetup);
        modBus.addListener(ConfettiItem::onSetup);
        modBus.addListener(Timber::onSetup);
        modBus.addListener(Graves::onSetup);
        modBus.addListener((RegisterTicketControllersEvent event) -> List.of(Locomotive.TICKETS, WorldAnchorBlockEntity.TICKETS).forEach(event::register));
        modBus.addListener(ModBlockEntities::registerCapabilities);
        modBus.addListener((RegisterDataMapTypesEvent event) -> List.of(MonsterBait.MAP, ParcelOrder.MAP, PlantOil.MAP, ExportGoods.ITEMS, ExportGoods.FLUIDS).forEach(event::register));
        modBus.addListener(ClassicWorldPayload::register);
        modBus.addListener(JetpackItem.Jets::register);
        modBus.addListener(Horn::register);
        modBus.addListener(ArcadePayloads::register);
        modBus.addListener(DeskPayloads::register);
        modBus.addListener(ScheduleMenu::register);
        modBus.addListener(NightVision::register);
        modBus.addListener(FlashPayload::register);
        modBus.addListener(PanelPayload::register);
        modBus.addListener(PlainCopper::hideFromCreative);
        modBus.addListener(ClassicWorldPayload::addTask);
        NeoForge.EVENT_BUS.addListener(ClassicWorld::onServerStarted);
        NeoForge.EVENT_BUS.addListener(Engineer::onTrades);
        NeoForge.EVENT_BUS.addListener(ClassicWorld::onServerStopped);
        NeoForge.EVENT_BUS.addListener(PlainCopper::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(CharcoalPit::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(RiceBlock::onToolUse);
        NeoForge.EVENT_BUS.addListener(Moon::onBreathe); // before the helmet
        NeoForge.EVENT_BUS.addListener(DivingHelmetItem::onBreathe);
        NeoForge.EVENT_BUS.addListener(Moon::onJoin);
        NeoForge.EVENT_BUS.addListener(Moon::onCropGrow);
        NeoForge.EVENT_BUS.addListener(Moon::onTreeGrow);
        NeoForge.EVENT_BUS.addListener(Moon::onBonemeal);
        NeoForge.EVENT_BUS.addListener(HangGliderItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LightningTowers::onLightning); // only if nobody cancelled it
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Graves::onDrops);
        NeoForge.EVENT_BUS.addListener(SleepingBagBlock::onSetSpawn);
        NeoForge.EVENT_BUS.addListener(JetpackItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ElectricGear::onAttributes);
        NeoForge.EVENT_BUS.addListener(PoweredSuit::onAttributes);
        NeoForge.EVENT_BUS.addListener(ZeroGItem::onAttributes);
        NeoForge.EVENT_BUS.addListener(ZeroGItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PoweredSuit::onDamage);
        NeoForge.EVENT_BUS.addListener(ElectricGear::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ElectricGear::onJump);
        NeoForge.EVENT_BUS.addListener(ElectricGear::onFall);
        NeoForge.EVENT_BUS.addListener(ElectricGear::onChange);
        NeoForge.EVENT_BUS.addListener(JetpackItem::onTravel);
        NeoForge.EVENT_BUS.addListener(LiftCage::onDismount);
        NeoForge.EVENT_BUS.addListener(CableCar::onDismount);
        NeoForge.EVENT_BUS.addListener(LiftCage::onLogout);
        NeoForge.EVENT_BUS.addListener(Carrier::onLogout);
        NeoForge.EVENT_BUS.addListener(CrateBlock::onLeftClick);
        NeoForge.EVENT_BUS.addListener(Trains::onJoin);
        NeoForge.EVENT_BUS.addListener(Trains::onLeave);
        NeoForge.EVENT_BUS.addListener(Trains::onTravel);
        NeoForge.EVENT_BUS.addListener(Trains::onLogout);
        NeoForge.EVENT_BUS.addListener(Trains::onInteract);
        NeoForge.EVENT_BUS.addListener(Trains::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ForceFields::onSpawn);
        NeoForge.EVENT_BUS.addListener(Raider::onJoin);
        NeoForge.EVENT_BUS.addListener(Raider::onLeave);
        NeoForge.EVENT_BUS.addListener(ForceFields::onExplosion);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, SettlingNetworks::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, BlockNetworks::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Unload.class, BlockNetworks::onChunkUnload);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
