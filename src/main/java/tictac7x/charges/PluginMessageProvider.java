package tictac7x.charges;

import net.runelite.client.events.PluginMessage;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.store.ids.*;

import java.util.*;

public class PluginMessageProvider {
    public PluginMessageProvider(PluginMessage event, Map<Integer, ChargedItemBase> chargedItemsByItemId) {
        if (!event.getNamespace().equals(TicTac7xChargesImprovedConfig.group) || !event.getName().equals("charges")) return;

        Map<String, Object> data = event.getData();
        Object requested = data.get("itemIds");
        List<Integer> itemIds = new ArrayList<>();
        if (requested instanceof int[]) {
            for (int itemId : (int[]) requested) {
                itemIds.add(itemId);
            }
        } else if (requested instanceof Collection<?>) {
            for (Object itemId : (Collection<?>) requested) {
                if (itemId instanceof Integer) {
                    itemIds.add((Integer) itemId);
                }
            }
        } else {
            return;
        }

        Map<Integer, Integer> charges = new HashMap<>();
        Map<Integer, Map<Integer, Integer>> storage = new HashMap<>();
        for (int itemId : itemIds) {
            ChargedItemBase chargedItem = chargedItemsByItemId.get(itemId);
            charges.put(itemId, chargedItem == null ? ChargeId.UNKNOWN : chargedItem.getCharges(itemId));
            if (chargedItem instanceof ChargedItemWithStorage) {
                Map<Integer, Integer> stored = new HashMap<>();
                for (StorageItem storageItem : ((ChargedItemWithStorage) chargedItem).getStorage().getItems()) {
                    stored.merge(storageItem.itemId, storageItem.getQuantity(), Integer::sum);
                }
                storage.put(itemId, stored);
            }
        }

        data.put("charges", charges);
        data.put("storage", storage);
    }
}
