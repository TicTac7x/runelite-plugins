package tictac7x.charges.items.utils;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.ChargedItemWithStorage;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.Provider;
import tictac7x.charges.store.ids.WidgetId;

import java.util.*;
import java.util.regex.*;

public class U_HeavyBonesack extends ChargedItemWithStorage {
    private Pattern multipleBonesCheckPattern = Pattern.compile(" ?(?<quantity>.+?) x (?<type>.+?)(?= \\d+ x |$)");

    public U_HeavyBonesack(Provider provider) {
        super(TicTac7xChargesImprovedConfig.heavy_bonesack, ItemID.HEAVY_BONESACK, provider);

        this.storage = storage.setMaximumTotalQuantity(28).storableItems(
            new StorableItem(ItemID.DRAGON_BONES_SUPERIOR),
            new StorableItem(ItemID.GIANT_BONES),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_OURG),
            new StorableItem(ItemID.DAGANNOTH_KING_BONES),
            new StorableItem(ItemID.HYDRA_BONES),
            new StorableItem(ItemID.FROST_DRAGON_BONES),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_RAURG),
            new StorableItem(ItemID.LAVA_DRAGON_BONES),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_FAYG),
            new StorableItem(ItemID.DRAKE_BONES),
            new StorableItem(ItemID.DRAGON_BONES),
            new StorableItem(ItemID.WYVERN_BONES),
            new StorableItem(ItemID.STRYKEWYRM_BONES),
            new StorableItem(ItemID.WYRM_BONES),
            new StorableItem(ItemID.BULL_BONES),
            new StorableItem(ItemID.BABYDRAGON_BONES),
            new StorableItem(ItemID.TBWT_BEAST_BONES),
            new StorableItem(ItemID.ZOGRE_BONES),
            new StorableItem(ItemID.BABYWYRM_BONES),
            new StorableItem(ItemID.MM_NORMAL_GORILLA_MONKEY_BONES),
            new StorableItem(ItemID.MM_BEARDED_GORILLA_MONKEY_BONES),
            new StorableItem(ItemID.MM_MEDIUM_NINJA_MONKEY_BONES),
            new StorableItem(ItemID.MM_SMALL_NINJA_MONKEY_BONES),
            new StorableItem(ItemID.TBWT_BURNT_JOGRE_BONES),
            new StorableItem(ItemID.DORGESH_CONSTRUCTION_BONE),
            new StorableItem(ItemID.DORGESH_CONSTRUCTION_BONE_CURVED),
            new StorableItem(ItemID.TBWT_JOGRE_BONES),
            new StorableItem(ItemID.BIG_BONES),
            new StorableItem(ItemID.BAT_BONES),
            new StorableItem(ItemID.MM_NORMAL_MONKEY_BONES),
            new StorableItem(ItemID.MM_SMALL_ZOMBIE_MONKEY_BONES),
            new StorableItem(ItemID.MM_LARGE_ZOMBIE_MONKEY_BONES),
            new StorableItem(ItemID.WOLF_BONES),
            new StorableItem(ItemID.BONES),
            new StorableItem(ItemID.BONES_BURNT),
            new StorableItem(ItemID.SHADE_BLEACHED_BONES),
            new StorableItem(ItemID.ALAN_BONES)
        );

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.HEAVY_BONESACK),
            new TriggerItem(ItemID.HEAVY_BONESACK_OPEN),
        };

        this.triggers.addAll(List.of(
            // Check empty
            new OnChatMessage("Your bonesack is currently empty.").emptyStorage(),

            // Check
            new OnChatMessage("Your bonesack currently contains: (?<bones>.*)").matcherConsumer(m -> {
                storage.clear();
                Matcher items = multipleBonesCheckPattern.matcher(m.group("bones"));

                while (items.find()) {
                    storage.put(getStorageItemFromName(items.group("type"), Integer.parseInt(items.group("quantity"))));
                }
            }),

            // Fill from inventory
            new OnItemContainerChanged(InventoryID.INV).fillStorageFromInventory().onMenuOption("Fill"),

            // Empty to inventory
            new OnChatMessage("You remove .+ sets? of bones from your bonesack. The bonesack is now empty.").emptyStorage(),

            // Use bones on sack
            new OnItemContainerChanged(InventoryID.INV).fillStorageFromInventory().onUseChargedItemOnStorageItem(storage.getStorableItems()),

            // Use sack on bones
            new OnItemContainerChanged(InventoryID.INV).fillStorageFromInventory().onUseStorageItemOnChargedItem(storage.getStorableItems()),

            // Detailed empty menu entry
            new OnMenuEntryAdded("Empty").replaceOption(TicTac7xChargesImprovedPlugin.menuOptionEmptyToBank).isWidgetVisible(WidgetId.BANK, WidgetId.DEPOSIT_BOX),

            // Empty to bank
            new OnMenuOptionClicked(TicTac7xChargesImprovedPlugin.menuOptionEmptyToBank).onItemClick().isWidgetVisible(WidgetId.BANK, WidgetId.DEPOSIT_BOX).runConsumerOnNextGameTick(() -> storage.clear()),

            // Pickup
            new OnItemPickup(storage.getStorableItems()).isByOne().requiredItem(ItemID.HEAVY_BONESACK_OPEN).pickUpToStorage(),

            // Containers emptied
            new OnChatMessageContainersEmptied(),

            // Hide destroy
            new OnMenuEntryAdded("Destroy").hide(),

            // Simplified menu
            new OnMenuOpened()
                .moveSubMenuEntries()
                .renameOption("Count bones", "Check")
                .orderOptions("Fill", "Check", "Empty", "Open", "Close", "Wear", "Remove", "Use", "Examine", "Destroy")
        ));
    }
}
