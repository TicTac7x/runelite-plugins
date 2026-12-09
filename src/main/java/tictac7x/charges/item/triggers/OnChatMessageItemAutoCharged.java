package tictac7x.charges.item.triggers;

import tictac7x.charges.TicTac7xChargesImprovedPlugin;
import tictac7x.charges.item.*;

public class OnChatMessageItemAutoCharged extends OnChatMessage {
    public OnChatMessageItemAutoCharged(String itemName, String usedItemName, double multiplier, ChargedItem chargedItem) {
        super("The banker charges your " + itemName + " using (?<amount>.+?)x " + usedItemName + ".*");

        this.matcherConsumer(m -> {
            chargedItem.increaseCharges((int) Math.round((TicTac7xChargesImprovedPlugin.getNumberFromCommaString(m.group("amount")) * multiplier)));
        });
    }

    public OnChatMessageItemAutoCharged(String itemName, String usedItemName, double multiplier, ChargedItemWithStorage chargedItemWithStorage, int storageItemId) {
        super("The banker charges your " + itemName + " using (?<amount>.+?)x " + usedItemName + ".*");

        this.matcherConsumer(m -> {
            chargedItemWithStorage.storage.add(storageItemId, (int) Math.round((TicTac7xChargesImprovedPlugin.getNumberFromCommaString(m.group("amount")) * multiplier)));
        });
    }
}
