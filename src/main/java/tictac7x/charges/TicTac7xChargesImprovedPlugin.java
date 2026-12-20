package tictac7x.charges;

import com.google.common.collect.*;
import com.google.gson.*;
import com.google.inject.*;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.*;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.*;
import net.runelite.client.*;
import net.runelite.client.callback.*;
import net.runelite.client.chat.*;
import net.runelite.client.config.*;
import net.runelite.client.eventbus.*;
import net.runelite.client.events.*;
import net.runelite.client.game.*;
import net.runelite.client.input.*;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.MouseListener;
import net.runelite.client.input.MouseWheelListener;
import net.runelite.client.plugins.*;
import net.runelite.client.ui.overlay.*;
import net.runelite.client.ui.overlay.infobox.*;
import net.runelite.client.ui.overlay.tooltip.*;
import net.runelite.client.util.*;
import tictac7x.charges.events.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.overlays.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.item.triggers.TriggerItem;
import tictac7x.charges.items.barrows.*;
import tictac7x.charges.items.boots.*;
import tictac7x.charges.items.capes.*;
import tictac7x.charges.items.crystal.*;
import tictac7x.charges.items.foods.*;
import tictac7x.charges.items.helms.*;
import tictac7x.charges.items.jewelry.*;
import tictac7x.charges.items.legs.L_MorytaniaLegs;
import tictac7x.charges.items.moons.*;
import tictac7x.charges.items.potions.*;
import tictac7x.charges.items.potions.P_Overload;
import tictac7x.charges.items.potions.cox.*;
import tictac7x.charges.items.potions.toa.*;
import tictac7x.charges.items.shields.*;
import tictac7x.charges.items.utils.*;
import tictac7x.charges.items.weapons.*;
import tictac7x.charges.items.weapons.blowpipes.*;
import tictac7x.charges.items.weapons.tridents.*;
import tictac7x.charges.items.weapons.venator.*;
import tictac7x.charges.store.*;
import tictac7x.charges.store.Provider;
import tictac7x.charges.store.ids.*;

import javax.inject.Inject;
import java.awt.event.*;
import java.util.*;
import java.util.concurrent.*;

@PluginDescriptor(
	name = "Item Charges Improved",
	description = "Show charges of various items",
	tags = {" charges "}
)

public class TicTac7xChargesImprovedPlugin extends Plugin implements KeyListener, MouseListener, MouseWheelListener {
	public static String pluginVersion = "v0.6.18";
	public static String pluginMessage =
		"<colHIGHLIGHT>Item Charges Improved " + pluginVersion + ":<br>" +
		"<colHIGHLIGHT>* Multiple item fixes caused by item renamings.<br>" +
		"<colHIGHLIGHT>* Eternal slayer ring added.<br>" +
		"<colHIGHLIGHT>* Daily reset logic improved.<br>" +
		"<colHIGHLIGHT>* Quetzal and master scroll book dynamic last destination menu entries.<br>" +
		"<colHIGHLIGHT>* Echo Ahrims set support added."
	;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ItemManager itemManager;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private TooltipManager tooltipManager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private Notifier notifier;
	
	@Inject
	private Gson gson;

	@Inject
	private TicTac7xChargesImprovedConfig config;

	@Provides
	TicTac7xChargesImprovedConfig provideConfig(ConfigManager configManager) {
		return configManager.getConfig(TicTac7xChargesImprovedConfig.class);
	}

	private Provider provider;
	private Store store;

	private ChargedItemOverlay overlayChargedItems;

	private Map<Integer, ChargedItemBase> chargedItemsByItemId = new LinkedHashMap<>();
	private List<InfoBox> chargedItemsInfoboxes = new ArrayList<>();


	public static String INFINITE_SYMBOL = OSType.getOSType() == OSType.MacOS ? "inf" : "∞";

	@Override
	protected void startUp() {
		keyManager.registerKeyListener(this);
		mouseManager.registerMouseListener(this);
		mouseManager.registerMouseWheelListener(this);

		store = new Store(client, itemManager, configManager);
		provider = new Provider(client, clientThread, pluginManager, configManager, itemManager, infoBoxManager, chatMessageManager, tooltipManager, notifier, this, config, store, gson);
		store.addProvider(provider);

		// Register charged items.

		// Crystal armor set
		addChargedItem(new A_CrystalBody(provider));
		addChargedItem(new A_CrystalHelm(provider));
		addChargedItem(new A_CrystalLegs(provider));

		// Boots
		addChargedItem(new B_FremennikSeaBoots(provider));

		// Capes
		addChargedItem(new C_ArdougneCloak(provider));
		addChargedItem(new C_Coffin(provider));
		addChargedItem(new C_ForestryBasket(provider));
		addChargedItem(new C_ForestryKit(provider));
		addChargedItem(new C_LogBasket(provider));
		addChargedItem(new C_MagicCape(provider));

		// Foods
		addChargedItem(new F_Apples(provider));
		addChargedItem(new F_Bananas(provider));
		addChargedItem(new F_Cabbages(provider));
		addChargedItem(new F_Onions(provider));
		addChargedItem(new F_Oranges(provider));
		addChargedItem(new F_Potatoes(provider));
		addChargedItem(new F_Strawberries(provider));
		addChargedItem(new F_Tomatoes(provider));

		// Helms
		addChargedItem(new H_CircletOfWater(provider));
		addChargedItem(new H_KandarinHeadgear(provider));
		addChargedItem(new H_SerpentineHelm(provider));
		addChargedItem(new H_MagmaHelm(provider));
		addChargedItem(new H_TanzaniteHelm(provider));

		// Jewelery
		addChargedItem(new J_AbyssalBracelet(provider));
		addChargedItem(new J_AlchemistsAmulet(provider));
		addChargedItem(new J_AmuletOfBloodFury(provider));
		addChargedItem(new J_AmuletOfBounty(provider));
		addChargedItem(new J_AmuletOfChemistry(provider));
		addChargedItem(new J_AmuletOfGlory(provider));
		addChargedItem(new J_BindingNecklace(provider));
		addChargedItem(new J_BraceletOfClay(provider));
		addChargedItem(new J_BraceletOfSlaughter(provider));
		addChargedItem(new J_BurningAmulet(provider));
		addChargedItem(new J_Camulet(provider));
		addChargedItem(new J_CastleWarsBracelet(provider));
		addChargedItem(new J_DesertAmulet(provider));
		addChargedItem(new J_DigsitePendant(provider));
		addChargedItem(new J_EfaritaysAid(provider));
		addChargedItem(new J_EscapeCrystal(provider));
		addChargedItem(new J_ExpeditiousBracelet(provider));
		addChargedItem(new J_FlamtaerBracelet(provider));
		addChargedItem(new J_GamesNecklace(provider));
		addChargedItem(new J_GiantsoulAmulet(provider));
		addChargedItem(new J_InoculationBracelet(provider));
		addChargedItem(new J_NecklaceOfPassage(provider));
		addChargedItem(new J_PhoenixNecklace(provider));
		addChargedItem(new J_DodgyNecklace(provider));
		addChargedItem(new J_PendantOfAtes(provider));
		addChargedItem(new J_CombatBracelet(provider));
		addChargedItem(new J_CowbellAmulet(provider));
		addChargedItem(new J_CelestialRing(provider));
		addChargedItem(new J_RingOfDueling(provider));
		addChargedItem(new J_RingOfForging(provider));
		addChargedItem(new J_RingOfWealth(provider));
		addChargedItem(new J_RingOfTheElements(provider));
		addChargedItem(new J_RingOfEndurance(provider));
		addChargedItem(new J_ExplorersRing(provider));
		addChargedItem(new J_RingOfPursuit(provider));
		addChargedItem(new J_RingOfRecoil(provider));
		addChargedItem(new J_RingOfReturning(provider));
		addChargedItem(new J_RingOfShadows(provider));
		addChargedItem(new J_SlayerRing(provider));
		addChargedItem(new J_RingOfSuffering(provider));
		addChargedItem(new J_SkillsNecklace(provider));
		addChargedItem(new J_XericsTalisman(provider));
		addChargedItem(new J_SailorsAmulet(provider));

		// Legs
		addChargedItem(new L_MorytaniaLegs(provider));

		// Potions
		addChargedItem(new P_Absorption(provider));
		addChargedItem(new P_Agility(provider));
		addChargedItem(new P_AgilityMix(provider));
		addChargedItem(new P_AncientBrew(provider));
		addChargedItem(new P_AncientBrewMix(provider));
		addChargedItem(new P_Antidote(provider));
		addChargedItem(new P_AntidoteMix(provider));
		addChargedItem(new P_AntidotePlusPlus(provider));
		addChargedItem(new P_Antifire(provider));
		addChargedItem(new P_AntifireMix(provider));
		addChargedItem(new P_Antipoison(provider));
		addChargedItem(new P_AntipoisonMix(provider));
		addChargedItem(new P_Antivenom(provider));
		addChargedItem(new P_AntivenomPlus(provider));
		addChargedItem(new P_ArmadylBrew(provider));
		addChargedItem(new P_Attack(provider));
		addChargedItem(new P_AttackMix(provider));
		addChargedItem(new P_Bastion(provider));
		addChargedItem(new P_Battlemage(provider));
		addChargedItem(new P_BlackWarlockMix(provider));
		addChargedItem(new P_BlightedSuperRestore(provider));
		addChargedItem(new P_Combat(provider));
		addChargedItem(new P_CombatMix(provider));
		addChargedItem(new P_Defence(provider));
		addChargedItem(new P_DefenceMix(provider));
		addChargedItem(new P_DivineBastion(provider));
		addChargedItem(new P_DivineBattlemage(provider));
		addChargedItem(new P_DivineMagic(provider));
		addChargedItem(new P_DivineRanging(provider));
		addChargedItem(new P_DivineSuperAttack(provider));
		addChargedItem(new P_DivineSuperCombat(provider));
		addChargedItem(new P_DivineSuperDefence(provider));
		addChargedItem(new P_DivineSuperStrength(provider));
		addChargedItem(new P_Egniol(provider));
		addChargedItem(new P_Energy(provider));
		addChargedItem(new P_EnergyMix(provider));
		addChargedItem(new P_ExtendedAntifire(provider));
		addChargedItem(new P_ExtendedAntifireMix(provider));
		addChargedItem(new P_ExtendedAntivenom(provider));
		addChargedItem(new P_ExtendedStamina(provider));
		addChargedItem(new P_ExtendedSuperAntifire(provider));
		addChargedItem(new P_ExtendedSuperAntifireMix(provider));
		addChargedItem(new P_ExtremeEnergy(provider));
		addChargedItem(new P_Fishing(provider));
		addChargedItem(new P_FishingMix(provider));
		addChargedItem(new P_ForgottenBrew(provider));
		addChargedItem(new P_Goading(provider));
		addChargedItem(new P_GuthixBalance(provider));
		addChargedItem(new P_GuthixRest(provider));
		addChargedItem(new P_HaemostaticDressing(provider));
		addChargedItem(new P_Hunter(provider));
		addChargedItem(new P_HuntingMix(provider));
		addChargedItem(new P_Magic(provider));
		addChargedItem(new P_MagicEssence(provider));
		addChargedItem(new P_MagicEssenceMix(provider));
		addChargedItem(new P_MagicMix(provider));
		addChargedItem(new P_MenaphiteRemedy(provider));
		addChargedItem(new P_Moonlight(provider));
		addChargedItem(new P_MoonlightMothMix(provider));
		addChargedItem(new P_Overload(provider));
		addChargedItem(new P_Prayer(provider));
		addChargedItem(new P_PrayerMix(provider));
		addChargedItem(new P_PrayerRegeneration(provider));
		addChargedItem(new P_Ranging(provider));
		addChargedItem(new P_RangingMix(provider));
		addChargedItem(new P_RelycimsBalm(provider));
		addChargedItem(new P_RelycimsMix(provider));
		addChargedItem(new P_Restore(provider));
		addChargedItem(new P_RestoreMix(provider));
		addChargedItem(new P_RubyHarvestMix(provider));
		addChargedItem(new P_SanfewSerum(provider));
		addChargedItem(new P_SapphireGlacialisMix(provider));
		addChargedItem(new P_SaradominBrew(provider));
		addChargedItem(new P_Serum_207(provider));
		addChargedItem(new P_Serum_208(provider));
		addChargedItem(new P_SnowyKnightMix(provider));
		addChargedItem(new P_Stamina(provider));
		addChargedItem(new P_StaminaMix(provider));
		addChargedItem(new P_Strength(provider));
		addChargedItem(new P_StrengthMix(provider));
		addChargedItem(new P_SunlightMothMix(provider));
		addChargedItem(new P_SuperAntifire(provider));
		addChargedItem(new P_SuperAntifireMix(provider));
		addChargedItem(new P_SuperAntipoison(provider));
		addChargedItem(new P_SuperAntipoisonMix(provider));
		addChargedItem(new P_SuperAttack(provider));
		addChargedItem(new P_SuperAttackMix(provider));
		addChargedItem(new P_SuperCombat(provider));
		addChargedItem(new P_SuperCompost(provider));
		addChargedItem(new P_SuperDefence(provider));
		addChargedItem(new P_SuperDefenceMix(provider));
		addChargedItem(new P_SuperEnergy(provider));
		addChargedItem(new P_SuperEnergyMix(provider));
		addChargedItem(new P_SuperFishing(provider));
		addChargedItem(new P_SuperHunting(provider));
		addChargedItem(new P_SuperMagic(provider));
		addChargedItem(new P_SuperRanging(provider));
		addChargedItem(new P_SuperRestore(provider));
		addChargedItem(new P_SuperRestoreMix(provider));
		addChargedItem(new P_SuperStrength(provider));
		addChargedItem(new P_SuperStrengthMix(provider));
		addChargedItem(new P_Surge(provider));
		addChargedItem(new P_ZamorakBrew(provider));
		addChargedItem(new P_ZamorakMix(provider));
		// COX potions
		addChargedItem(new P_Elder(provider));
		addChargedItem(new P_ElderMinus(provider));
		addChargedItem(new P_ElderPlus(provider));
		addChargedItem(new P_Kodai(provider));
		addChargedItem(new P_KodaiMinus(provider));
		addChargedItem(new P_KodaiPlus(provider));
		addChargedItem(new tictac7x.charges.items.potions.cox.P_Overload(provider));
		addChargedItem(new P_OverloadMinus(provider));
		addChargedItem(new P_OverloadPlus(provider));
		addChargedItem(new P_PrayerEnhance(provider));
		addChargedItem(new P_PrayerEnhanceMinus(provider));
		addChargedItem(new P_PrayerEnhancePlus(provider));
		addChargedItem(new P_Revitalisation(provider));
		addChargedItem(new P_RevitalisationMinus(provider));
		addChargedItem(new P_RevitalisationPlus(provider));
		addChargedItem(new P_Twisted(provider));
		addChargedItem(new P_TwistedMinus(provider));
		addChargedItem(new P_TwistedPlus(provider));
		addChargedItem(new P_XericsAid(provider));
		addChargedItem(new P_XericsAidMinus(provider));
		addChargedItem(new P_XericsAidPlus(provider));
		// TOA potions
		addChargedItem(new P_Ambrosia(provider));
		addChargedItem(new P_BlessedCrystalScarab(provider));
		addChargedItem(new P_LiquidAdrenaline(provider));
		addChargedItem(new P_Nectar(provider));
		addChargedItem(new P_SilkDressing(provider));
		addChargedItem(new P_SmellingSalts(provider));
		addChargedItem(new P_TearsOfElidinis(provider));

		// Shields
		addChargedItem(new S_Chronicle(provider));
		addChargedItem(new S_CrystalShield(provider));
		addChargedItem(new S_DragonfireShield(provider));
		addChargedItem(new S_FaladorShield(provider));
		addChargedItem(new S_GhommalsHilt(provider));
		addChargedItem(new S_KharedstMemoirs(provider));
		addChargedItem(new S_TomeOfEarth(provider));
		addChargedItem(new S_TomeOfFire(provider));
		addChargedItem(new S_TomeOfWater(provider));

		// Utilities
		addChargedItem(new U_AshSanctifier(provider));
		addChargedItem(new U_BloodEssence(provider));
		addChargedItem(new U_BoneCrusher(provider));
		addChargedItem(new U_BottomlessCompostBucket(provider));
		addChargedItem(new U_BottomlessMilkBucket(provider));
		addChargedItem(new U_BowStringSpool(provider));
		addChargedItem(new U_ChuggingBarrel(provider));
		addChargedItem(new U_CoalBag(provider));
		addChargedItem(new U_CrystalSaw(provider));
		addChargedItem(new U_Ectophial(provider));
		addChargedItem(new U_ColossalPouch(provider));
		addChargedItem(new U_FishBarrel(provider));
		addChargedItem(new U_FlamtaerBag(provider));
		addChargedItem(new U_FungicideSpray(provider));
		addChargedItem(new U_FurPouch(provider));
		addChargedItem(new U_GemBag(provider));
		addChargedItem(new U_GemPouch(provider));
		addChargedItem(new U_GemSack(provider));
		addChargedItem(new U_GemSatchel(provider));
		addChargedItem(new U_GemTote(provider));
		addChargedItem(new U_GricollersCan(provider));
		addChargedItem(new U_HerbSack(provider));
		addChargedItem(new U_SilklinedHerbSack(provider));
		addChargedItem(new U_HuntsmansKit(provider));
		addChargedItem(new U_ImpInABox(provider));
		addChargedItem(new U_JarGenerator(provider));
		addChargedItem(new U_MasterScrollBook(provider));
		addChargedItem(new U_MeatPouch(provider));
		addChargedItem(new U_OgreBellows(provider));
		addChargedItem(new U_QuetzalWhistle(provider));
		addChargedItem(new U_PlankSack(provider));
		addChargedItem(new U_ReagentPouch(provider));
		addChargedItem(new U_RoyalSeedPod(provider));
		addChargedItem(new U_SeedBox(provider));
		addChargedItem(new U_SoulBearer(provider));
		addChargedItem(new U_StrangeOldLockpick(provider));
		addChargedItem(new U_TackleBox(provider));
		addChargedItem(new U_TeleportCrystal(provider));
		addChargedItem(new U_EternalTeleportCrystal(provider));
		addChargedItem(new U_WateringCan(provider));
		addChargedItem(new U_Waterskin(provider));

		// Weapons
		addChargedItem(new W_AbyssalTentacle(provider));
		addChargedItem(new W_Arclight(provider));
		addChargedItem(new W_BlazingBlowpipe(provider));
		addChargedItem(new W_BowOfFaerdhinen(provider));
		addChargedItem(new W_BryophytasStaff(provider));
		addChargedItem(new W_CamphorBlowpipe(provider));
		addChargedItem(new W_CrawsBow(provider));
		addChargedItem(new W_CrystalBow(provider));
		addChargedItem(new W_CrystalHalberd(provider));
		addChargedItem(new W_EchoVenatorBow(provider));
		addChargedItem(new W_EnchantedLyre(provider));
		addChargedItem(new W_EyeOfAyak(provider));
		addChargedItem(new W_InfernalAxe(provider));
		addChargedItem(new W_IronwoodBlowpipe(provider));
		addChargedItem(new W_IbansStaff(provider));
		addChargedItem(new W_PharaohsSceptre(provider));
		addChargedItem(new W_RosewoodBlowpipe(provider));
		addChargedItem(new W_SanguinestiStaff(provider));
		addChargedItem(new W_ScytheOfVitur(provider));
		addChargedItem(new W_SkullSceptre(provider));
		addChargedItem(new W_SlayerStaffE(provider));
		addChargedItem(new W_ToxicBlowpipe(provider));
		addChargedItem(new W_TridentOfTheSeas(provider));
		addChargedItem(new W_TridentOfTheSeasE(provider));
		addChargedItem(new W_TridentOfTheSeasO(provider));
		addChargedItem(new W_TridentOfTheSeasEO(provider));
		addChargedItem(new W_TridentOfTheSwamp(provider));
		addChargedItem(new W_TridentOfTheSwampE(provider));
		addChargedItem(new W_TridentOfTheSwampO(provider));
		addChargedItem(new W_TridentOfTheSwampEO(provider));
		addChargedItem(new W_TumekensShadow(provider));
		addChargedItem(new W_VenatorBow(provider));
		addChargedItem(new W_WarpedSceptre(provider));
		addChargedItem(new W_WebweaverBow(provider));
		addChargedItem(new W_WesternBanner(provider));

		// Barrows armor sets
		addChargedItem(new AhrimsHood(provider));
		addChargedItem(new AhrimsRobetop(provider));
		addChargedItem(new AhrimsRobeskirt(provider));
		addChargedItem(new AhrimsStaff(provider));

		addChargedItem(new EchoAhrimsHood(provider));
		addChargedItem(new EchoAhrimsRobetop(provider));
		addChargedItem(new EchoAhrimsRobeskirt(provider));
		addChargedItem(new EchoAhrimsStaff(provider));

		addChargedItem(new DharoksHelm(provider));
		addChargedItem(new DharoksPlatebody(provider));
		addChargedItem(new DharoksPlatelegs(provider));
		addChargedItem(new DharoksGreataxe(provider));

		addChargedItem(new GuthansHelm(provider));
		addChargedItem(new GuthansPlatebody(provider));
		addChargedItem(new GuthansChainskirt(provider));
		addChargedItem(new GuthansWarspear(provider));

		addChargedItem(new KarilsCoif(provider));
		addChargedItem(new KarilsLeathertop(provider));
		addChargedItem(new KarilsLeatherskirt(provider));
		addChargedItem(new KarilsCrossbow(provider));

		addChargedItem(new ToragsHelm(provider));
		addChargedItem(new ToragsPlatebody(provider));
		addChargedItem(new ToragsPlatelegs(provider));
		addChargedItem(new ToragsHammers(provider));

		addChargedItem(new VeracsHelm(provider));
		addChargedItem(new VeracsBrassard(provider));
		addChargedItem(new VeracsPlateskirt(provider));
		addChargedItem(new VeracsFlail(provider));

		// Moons armor set.
		addChargedItem(new BloodMoonHelm(provider));
		addChargedItem(new BloodMoonChestplate(provider));
		addChargedItem(new BloodMoonTassets(provider));
		addChargedItem(new BlueMoonHelm(provider));
		addChargedItem(new BlueMoonChestplate(provider));
		addChargedItem(new BlueMoonTassets(provider));
		addChargedItem(new EclipseMoonHelm(provider));
		addChargedItem(new EclipseMoonChestplate(provider));
		addChargedItem(new EclipseMoonTassets(provider));

		Collection<ChargedItemBase> chargedItems = new LinkedHashSet<>(chargedItemsByItemId.values());
		store.setChargedItems(chargedItems);


		// Items overlays.
		overlayChargedItems = new ChargedItemOverlay(provider, chargedItems);
		overlayManager.add(overlayChargedItems);

		// Items infoboxes.
		for (ChargedItemBase chargedItem : chargedItems) {
			ChargedItemInfobox chargedItemInfobox = new ChargedItemInfobox(provider, chargedItem);
			chargedItemsInfoboxes.add(chargedItemInfobox);
			infoBoxManager.addInfoBox(chargedItemInfobox);
		}
	}

	private void addChargedItem(ChargedItemBase chargedItem) {
		for (TriggerItem triggerItem : chargedItem.items) {
			chargedItemsByItemId.putIfAbsent(triggerItem.itemId, chargedItem);
		}
	}

	@Override
	protected void shutDown() {
		keyManager.unregisterKeyListener(this);
		mouseManager.unregisterMouseListener(this);
		mouseManager.unregisterMouseWheelListener(this);
		overlayManager.remove(overlayChargedItems);
		chargedItemsInfoboxes.forEach(chargedItemInfobox -> infoBoxManager.removeInfoBox(chargedItemInfobox));
		chargedItemsInfoboxes.clear();
		chargedItemsByItemId.clear();
	}

	@Subscribe
	public void onChatMessage(ChatMessage event) {
		store.onChatMessage(new CustomChatMessage(
			event.getType(),
			getCleanText(event.getMessage())
		));
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event) {
		List<StorageItem> items = new ArrayList<>();

		for (Item item : event.getItemContainer().getItems()) {
			if (item == null || item.getId() == -1 || item.getId() == 6512) continue;

			ItemComposition itemComposition = itemManager.getItemComposition(item.getId());
			items.add(new StorageItem(
				itemComposition.getId(),
				itemComposition.getPlaceholderTemplateId() != -1 ? 0 : item.getQuantity()
			));
		}

		CustomItemContainerChanged itemContainerChanged = new CustomItemContainerChanged(event.getContainerId(), items);
		store.onItemContainerChanged(itemContainerChanged);
	}

	@Subscribe
	public void onGraphicChanged(GraphicChanged event) {
		if (event == null || event.getActor() == null || event.getActor() != client.getLocalPlayer()) return;

		List<Integer> graphicIds = new ArrayList<>();
		for (ActorSpotAnim spotAnim : event.getActor().getSpotAnims()) {
			graphicIds.add(spotAnim.getId());
		}
		store.onGraphicChanged(new CustomGraphicChanged(event.getActor().getName(), graphicIds));
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event) {
		store.onHitSplatApplied(event);
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event) {
		store.onAnimationChanged(event);
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event) {
		store.onWidgetLoaded(event);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event) {
		// Widget menu option
		if (event.getMenuAction() == MenuAction.WIDGET_CONTINUE) {
			Optional<Widget> selectedWidget = Optional.ofNullable(event.getWidget());
			if (selectedWidget.isEmpty()) return;

			Optional<Widget> parentWidget = Optional.ofNullable(selectedWidget.get().getParent());
			if (parentWidget.isEmpty()) return;

			List<String> options = new ArrayList<>();
			for (Widget subWidget : parentWidget.get().getDynamicChildren()) {
				if (subWidget.getText().isBlank()) continue;
				options.add(subWidget.getText());
			}

			CustomWidgetMenuOptionClicked widgetMenuOptionClicked = new CustomWidgetMenuOptionClicked(
				selectedWidget.get().getId(),
				options,
				selectedWidget.get().getText()
			);

			store.onWidgetMenuOptionClicked(widgetMenuOptionClicked);

		// Regular menu option
		} else {
			int impostorId;
			try {
				impostorId = client.getObjectDefinition(event.getMenuEntry().getIdentifier()).getImpostor().getId();
			} catch (Exception ignored) {
				impostorId = -1;
			}

			CustomMenuOptionClicked menuOptionClicked = new CustomMenuOptionClicked(
				event.getId(),
				event.getMenuTarget().replaceAll("</?col.*?>", ""),
				event.getMenuOption().replaceAll("</?col.*?>", ""),
				event.getMenuAction().getId(),
				event.getMenuAction().name(),
				event.getItemId(),
				impostorId
			);

			store.onMenuOptionClicked(menuOptionClicked);
		}
	}

	@Subscribe
	public void onScriptPreFired(ScriptPreFired event) {
		store.onScriptPreFired(event);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event) {
		store.onGameStateChanged(event);
	}

	@Subscribe
	public void onStatChanged(StatChanged event) {
		store.onStatChanged(event);
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event) {
		store.onItemDespawned(event);
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event) {
		store.onVarbitChanged(event);
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event) {
		store.onMenuEntryAdded(event);
	}

	@Subscribe
	public void onMenuOpened(MenuOpened event) {
		store.onMenuOpened(event);
	}

	@Subscribe
	public void onGameTick(GameTick event) {
		store.onGameTick(event);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event) {
		store.onConfigChanged(event);
	}

	@Subscribe
	public void onPluginMessage(PluginMessage event) {
		new PluginMessageProvider(event, chargedItemsByItemId);
	}

	@Override
	public void keyPressed(KeyEvent keyEvent) {
		store.onUserAction();
	}

	@Override
	public void keyTyped(KeyEvent keyEvent) {
	}

	@Override
	public void keyReleased(KeyEvent keyEvent) {
	}

	@Override
	public MouseEvent mousePressed(MouseEvent mouseEvent) {
		store.onUserAction();
		return mouseEvent;
	}

	@Override
	public MouseEvent mouseDragged(MouseEvent mouseEvent) {
		store.onUserAction();
		return mouseEvent;
	}

	@Override
	public MouseEvent mouseMoved(MouseEvent mouseEvent) {
		store.onUserAction();
		return mouseEvent;
	}

	@Override
	public MouseWheelEvent mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
		store.onUserAction();
		return mouseWheelEvent;
	}

	@Override
	public MouseEvent mouseClicked(MouseEvent mouseEvent) {
		return mouseEvent;
	}

	@Override
	public MouseEvent mouseReleased(MouseEvent mouseEvent) {
		return mouseEvent;
	}

	@Override
	public MouseEvent mouseEntered(MouseEvent mouseEvent) {
		return mouseEvent;
	}

	@Override
	public MouseEvent mouseExited(MouseEvent mouseEvent) {
		return mouseEvent;
	}

	public static String getCleanText(String text) {
		return text.replaceAll("</?col.*?>", "").replace("<br>", " ").replace("\u00A0"," ");
	}

	public static String menuOptionEmptyToBank = "Empty-to-bank";
	public static String menuOptionFillFromBank = "Fill-from-bank";
	public static String menuOptionEmptyToInventory = "Empty-to-inventory";
	public static String menuOptionFillFromInventory = "Fill-from-inventory";

	public static int getNumberFromCommaString(String charges) {
		try {
			return Integer.parseInt(charges.replaceAll(",", "").replaceAll("\\.", ""));
		} catch (Exception ignored) {
			return getNumberFromWordRepresentation(charges);
		}
	}

	public static Optional<Widget> getWidget(Client client, int parent, int child) {
		return Optional.ofNullable(client.getWidget(parent, child));
	}

	public static Optional<Widget> getWidget(Client client, int parent, int child, int subChild) {
		return getWidget(client, parent, child, Optional.of(subChild));
	}

	public static Optional<Widget> getWidget(Client client, int parent, int child, Optional<Integer> subChild) {
		Optional<Widget> widget = getWidget(client, parent, child);
		if (!widget.isPresent()) return Optional.empty();

		if (subChild.isPresent()) {
			return Optional.ofNullable(widget.get().getChild(subChild.get()));
		} else {
			return widget;
		}
	}
	
	private static ImmutableMap<String, Integer> TEXT_TO_NUMBER_MAP = ImmutableMap.<String, Integer>builder()
		.put("zero", 0).put("one", 1).put("single", 1).put("two", 2).put("three", 3).put("four", 4).put("five", 5)
		.put("six", 6).put("seven", 7).put("eight", 8).put("nine", 9).put("ten", 10)
		.put("eleven", 11).put("twelve", 12).put("thirteen", 13).put("fourteen", 14).put("fifteen", 15)
		.put("sixteen", 16).put("seventeen", 17).put("eighteen", 18).put("nineteen", 19).put("twenty", 20)
		.put("thirty", 30).put("forty", 40).put("fifty", 50).put("sixty", 60).put("seventy", 70)
		.put("eighty", 80).put("ninety", 90).put("hundred", 100).build();

	public static int getNumberFromWordRepresentation(String charges) {
		// Support strings like "twenty two" and "twenty-two"
		String[] words = charges.toLowerCase().split("[ -]");
		int result = 0;
		int current = 0;

		for (String word : words) {
			if (TEXT_TO_NUMBER_MAP.containsKey(word)) {
				current += TEXT_TO_NUMBER_MAP.get(word);
			} else if (word.equals("hundred")) {
				current *= 100;
			} else if (word.equals("thousand")) {
				result += current * 1000;
				current = 0;
			}
		}

		return result + current;
	}

	public static String getChargesMinified(int charges) {
		// Unlimited.
		if (charges == ChargeId.UNLIMITED) return INFINITE_SYMBOL;

		// Unknown.
		if (charges == ChargeId.UNKNOWN) return "?";

		// Minify to use millions (_M).
		if (charges >= 1000000) return charges / 1000000 + "M";

		// Minify to use thousands (_K).
		if (charges >= 10000) return Math.round(((float) charges / 1000)) + "K";

		// Minify to use thousands with hundreds (_._K)
		if (charges >= 1000) {
			int thousands = charges / 1000;
			int hundreds = Math.min((charges % 1000 + 50) / 100, 9);
			return thousands + (hundreds > 0 ? "." + hundreds : "") + "K";
		}

		// As is.
		return String.valueOf(charges);
	}

	public static boolean guessIfRangedAmmoRetrievalWasSuccessful(Provider provider) {
		int recoveryRate;

		if (provider.store.equipmentContainsItem(ItemID.ANMA_30_REWARD)) {
			recoveryRate = 60;
		} else if (provider.store.equipmentContainsItem(ItemID.ANMA_50_REWARD)) {
			recoveryRate = 72;
		} else if (provider.store.equipmentContainsItem(
			ItemID.AVAS_ASSEMBLER,
			ItemID.AVAS_ASSEMBLER_TROUVER,
			ItemID.AVAS_ASSEMBLER_MASORI,
			ItemID.AVAS_ASSEMBLER_MASORI_TROUVER,
			ItemID.SKILLCAPE_MAX_ASSEMBLER,
			ItemID.SKILLCAPE_MAX_ASSEMBLER_TROUVER,
			ItemID.SKILLCAPE_MAX_ASSEMBLER_MASORI,
			ItemID.SKILLCAPE_MAX_ASSEMBLER_MASORI_TROUVER
		)) {
			recoveryRate = 80;
		} else {
			recoveryRate = 0;
		}

		return ThreadLocalRandom.current().nextInt(1, 101) > recoveryRate;
	}
}

