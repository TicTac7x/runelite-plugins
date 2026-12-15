package tictac7x.charges.items.capes;

import net.runelite.api.*;
import net.runelite.api.gameval.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.*;
import tictac7x.charges.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;
import net.runelite.api.gameval.*;
import tictac7x.charges.store.ids.*;
import tictac7x.charges.store.utils.*;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import java.util.stream.*;

public class C_LogBasket extends ChargedItemWithStorage {
    private Optional<StorageItem> lastLogs = Optional.empty();
    private int infernalQuantityTracker = 0;
    private Optional<Integer> lastLogUsedFromBasketForBeehive = Optional.empty();

    private List<StorableLog> storableLogs = List.of(
        new StorableLog(ItemID.LOGS, "Logs", 1, 1, 1).displayName("Regular logs").checkName("some logs", "x Logs"),
        new StorableLog(ItemID.ACHEY_TREE_LOGS, "Achey tree logs", 2, 2, 2).checkName("Achey tree logs"),
        new StorableLog(ItemID.OAK_LOGS, "Oak logs", 3, 3, 3).checkName("Oak logs"),
        new StorableLog(ItemID.WILLOW_LOGS, "Willow logs", 4, 4, 4).checkName("Willow logs"),
        new StorableLog(ItemID.TEAK_LOGS, "Teak logs", 5, 5, 5).checkName("Teak logs"),
        new StorableLog(ItemID.JATOBA_LOGS, "Jatoba logs", 18, 12, 15).checkName("Jatoba logs"),
        new StorableLog(ItemID.JUNIPER_LOGS, "Juniper logs", 6, -1, 14).checkName("Juniper logs"),
        new StorableLog(ItemID.MAPLE_LOGS, "Maple logs", 7, 6, 6).checkName("Maple logs"),
        new StorableLog(ItemID.HOLLOW_BARK, "Bark", 8, 7, 7).checkName("Bark"),
        new StorableLog(ItemID.MAHOGANY_LOGS, "Mahogany logs", 9, 8, 8).checkName("Mahogany logs"),
        new StorableLog(ItemID.ARCTIC_PINE_LOG, "Arctic pine logs", 10, -1, 12).checkName("Arctic pine logs"),
        new StorableLog(ItemID.YEW_LOGS, "Yew logs", 11, 9, 9).checkName("Yew logs"),
        new StorableLog(ItemID.BLISTERWOOD_LOGS, "Blisterwood logs", 12, 11, 13).checkName("Blisterwood logs"),
        new StorableLog(ItemID.CAMPHOR_LOGS, "Camphor logs", 15, 13, 16).checkName("Camphor logs"),
        new StorableLog(ItemID.MAGIC_LOGS, "Magic logs", 13, 10, 10).checkName("Magic logs"),
        new StorableLog(ItemID.IRONWOOD_LOGS, "Ironwood logs", 16, 14, 17).checkName("Ironwood logs"),
        new StorableLog(ItemID.REDWOOD_LOGS, "Redwood logs", 14, -1, 11).checkName("Redwood logs"),
        new StorableLog(ItemID.ROSEWOOD_LOGS, "Rosewood logs", 17, 15, 18).checkName("Rosewood logs")
    );

    public C_LogBasket(String configKey, int closedItemId, int openItemId, Storage storage, Provider provider) {
        super(configKey, closedItemId, provider);
        this.storage = storage;
        setup(closedItemId, openItemId);
    }

    public C_LogBasket(Provider provider) {
        super(TicTac7xChargesImprovedConfig.log_basket, ItemID.LOG_BASKET_CLOSED, provider);
        setup(ItemID.LOG_BASKET_CLOSED, ItemID.LOG_BASKET_OPEN);
    }

    public void setup(int itemId, int openItemId) {
        this.items = new TriggerItem[]{
            new TriggerItem(itemId),
            new TriggerItem(openItemId),
        };

        storage
            .addStorableItems(storableLogs.stream().map(storableLog -> new StorableItem(storableLog.itemId).checkName(storableLog.checkName).displayName(storableLog.displayName)).collect(Collectors.toList()))
            .setMaximumComboQuantity(storableLogs.stream().map(storableLog -> storableLog.itemId).collect(Collectors.toList()), 28);

        this.triggers.addAll(List.of(
            // Check while empty or empty to inventory or bank.
            new OnChatMessage("(Your basket is empty.|The basket is empty.|You empty your basket.|You empty your basket into the bank.)").onItemClick().consumer(() -> {
                emptyStorage();
                markExact();
            }),

            // Check.
            new OnChatMessage("The basket contains:").stringConsumer(s -> {
                emptyStorage();

                Pattern pattern = Pattern.compile("(?<quantity>\\d+).x.(?<logs>.*?)(,|$)");
                Matcher matcher = pattern.matcher(s);

                while (matcher.find()) {
                    storage.put(getStorageItemFromName(matcher.group("logs"), Integer.parseInt(matcher.group("quantity"))));
                }

                infernalQuantityTracker = getTotalCharges();
                markExact();
            }).onItemClick(),

            // Miscellania support.
            new OnChatMessage("You get some maple logs and give them to Lumberjack Leif.").requiredItem(openItemId).addToStorage(ItemID.MAPLE_LOGS, 0),
            new OnChatMessage("You get some teak logs and give them to Carpenter Kjallak.").requiredItem(openItemId).addToStorage(ItemID.TEAK_LOGS, 0),
            new OnChatMessage("You get some mahogany logs and give them to Carpenter Kjallak.").requiredItem(openItemId).addToStorage(ItemID.MAHOGANY_LOGS, 0),

            // Achey tree.
            new OnChatMessage("You get some logs.").onMenuTarget("Achey Tree").consumer(() -> {
                lastLogs = Optional.of(new StorageItem(ItemID.ACHEY_TREE_LOGS, 1));
                storage.add(lastLogs);
                infernalQuantityTracker++;
            }).requiredItem(openItemId),

            // Chop.
            new OnChatMessage("You get (?<logs>some .+).").matcherConsumer(m -> {
                lastLogs = getStorageItemFromName(m.group("logs"), 1);
                storage.add(lastLogs);
                infernalQuantityTracker++;
            }).requiredItem(openItemId),

            // Extra logs from nature offerings.
            new OnChatMessage("The nature offerings enabled you to chop an extra log.").requiredItem(openItemId).runConsumerOnNextGameTick(() -> {
                if (lastLogs.isPresent()) {
                    storage.add(lastLogs.get().itemId, 1);
                }
            }),

            new OnItemPickup(storage.getStorableItems()).isByOne().requiredItem(openItemId).pickUpToStorage(),

            // Fill from inventory.
            new OnItemContainerChanged(InventoryID.INV).onMenuOption("Fill").onItemClick().fillStorageFromInventory(),

            // Partially empty to inventory.
            new OnItemContainerChanged(InventoryID.INV).onMenuOption("Empty").onItemClick().emptyStorageToInventory(),

            // Empty from check dialog.
            new OnItemContainerChanged(InventoryID.INV).onWidgetMenuAction(new WidgetMenuAction("Yes", 0, "Empty the log basket into your inventory?")).emptyStorageToInventory(),

            // Partially empty to inventory from check dialog.
            new OnItemContainerChanged(InventoryID.INV).onMenuOption("Continue").hasChatMessage("You empty as many logs as you can carry.").emptyStorageToInventory(),

            // Use log on basket.
            new OnItemContainerChanged(InventoryID.INV).fillStorageFromInventory().onUseStorageItemOnChargedItem(storage.getStorableItems()),

            // Empty to bank.
            new OnItemContainerChanged(InventoryID.BANK).emptyStorageToBank().onMenuOption("Empty", TicTac7xChargesImprovedPlugin.menuOptionEmptyToBank),

            // Leprechaun.
            new OnMenuOptionClicked("Continue").consumer(() -> {
                Optional<Widget> bankWoodcuttingResourcesWidget = TicTac7xChargesImprovedPlugin.getWidget(provider.client, 219, 1, 2);
                if (bankWoodcuttingResourcesWidget.isPresent() && bankWoodcuttingResourcesWidget.get().getText().equals("Only bank woodcutting resources")) {
                    provider.store.addConsumerToNextTickQueue(() -> emptyStorage());
                }
            }),

            // Beehives.
            new OnXpDrop(Skill.WOODCUTTING).requiredItem(openItemId).onMenuOption("Use").onMenuTarget(storableLogs.stream().map(storableLog -> storableLog.itemName).collect(Collectors.toList())).consumer(this::buildBeehive),
            new OnChatMessage("Well done, you've completed a beehive. The bees can now be safely rehomed.").consumer(() -> {
                if (lastLogUsedFromBasketForBeehive.isPresent()) {
                    storage.add(lastLogUsedFromBasketForBeehive.get(), 1);
                    lastLogUsedFromBasketForBeehive = Optional.empty();
                }
            }),

            // Replace "Empty" with proper Empty to bank option.
            new OnMenuEntryAdded("Empty").replaceOption(TicTac7xChargesImprovedPlugin.menuOptionEmptyToBank).isWidgetVisible(WidgetId.BANK, WidgetId.DEPOSIT_BOX),

            // Hide destroy.
            new OnMenuEntryAdded("Destroy").hide(),

            // Infernal axe support.
            new OnXpDrop(Skill.FIREMAKING).onMenuOption("Chop down", "Cut").consumer(() -> {
                if (infernalQuantityTracker < 29 && lastLogs.isPresent()) {
                    storage.remove(lastLogs.get().itemId, 1);
                    infernalQuantityTracker--;
                }
            }).requiredItem(openItemId),

            // Containers emptied
            new OnChatMessageContainersEmptied(),

            // Pitfall
            new OnScriptPreFired(6678).onMenuOption("Trap").onMenuTarget("Pit").requiredItem(openItemId).consumer(this::buildTrapfall),

            // Deadfall
            new OnChatMessage("You begin setting up a trap.").onMenuOption("Set-trap").onMenuTarget("Boulder").requiredItem(openItemId).consumer(this::buildDeadfall),
            new OnChatMessage("You need some logs and a knife to set a deadfall trap").requiredItem(openItemId, ItemID.KNIFE).emptyStorage()
        ));
    }

    public void emptyStorage() {
        infernalQuantityTracker = 0;
        lastLogs = Optional.empty();
        storableLogs.forEach(storableLog -> {
            storage.remove(storableLog.itemId);
        });
    }

    public boolean hasLogsInStorage() {
        for (StorableLog storableLog : storableLogs) {
            if (storage.hasItem(storableLog.itemId)) {
                return true;
            }
        }

        return false;
    }

    private void buildTrapfall() {
        List<Integer> logsIds = storableLogs.stream()
            .filter(log -> log.trapfallPriority > 0)
            .sorted(Comparator.comparingInt(log -> log.trapfallPriority))
            .map(storableLog -> storableLog.itemId)
            .collect(Collectors.toList());

        if (provider.store.inventoryContainsItem(logsIds)) return;

        for (int logsId : logsIds) {
            if (storage.hasItem(logsId)) {
                storage.remove(logsId, 1);
                return;
            }
        }
    }

    private void buildDeadfall() {
        List<Integer> logsIds = storableLogs.stream()
            .filter(log -> log.deadfallPriority > 0)
            .sorted(Comparator.comparingInt(log -> log.deadfallPriority))
            .map(storableLog -> storableLog.itemId)
            .collect(Collectors.toList());

        if (provider.store.inventoryContainsItem(logsIds)) return;

        for (int logsId : logsIds) {
            if (storage.hasItem(logsId)) {
                removeExpected(logsId, 25, 100);
                return;
            }
        }
    }

    private void buildBeehive() {
        List<Integer> logsIds = storableLogs.stream()
            .filter(log -> log.beehivePriority > 0)
            .sorted(Comparator.comparingInt(log -> log.beehivePriority))
            .map(storableLog -> storableLog.itemId)
            .collect(Collectors.toList());

        if (provider.store.inventoryContainsItem(logsIds)) {
            lastLogUsedFromBasketForBeehive = Optional.empty();
            return;
        }

        for (int logsId : logsIds) {
            if (storage.hasItem(logsId)) {
                storage.remove(logsId, 1);
                lastLogUsedFromBasketForBeehive = Optional.of(logsId);
                return;
            }
        }
    }

    @Override
    public Color getTextColor(int itemId) {
        return getTotalTextColor();
    }

    @Override
    public Color getTotalTextColor() {
        if (getTotalCharges() == 28) {
            return provider.config.getColorEmpty();
        }

        return super.getTotalTextColor();
    }
}

class StorableLog extends StorableItem {
    public String itemName;
    public final int beehivePriority;
    public final int trapfallPriority;
    public final int deadfallPriority;

    StorableLog(int itemId, String itemName, int beehivePriority, int trapfallPriority, int deadfallPriority) {
        super(itemId);
        this.itemName = itemName;
        this.beehivePriority = beehivePriority;
        this.trapfallPriority = trapfallPriority;
        this.deadfallPriority = deadfallPriority;
    }

    @Override
    public StorableLog displayName(String displayName) {
        super.displayName(displayName);
        return this;
    }

    @Override
    public StorableLog checkName(String... checkName) {
        super.checkName(checkName);
        return this;
    }
}