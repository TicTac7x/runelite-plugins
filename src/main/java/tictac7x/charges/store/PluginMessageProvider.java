package tictac7x.charges.store;

import net.runelite.client.events.PluginMessage;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.item.triggers.TriggerItem;
import tictac7x.charges.store.ids.*;

import java.util.*;

/**
 * Provides item charge and storage information to other plugins through PluginMessage.
 *
 * Expects a message with namespace "tictac7x-charges", name "charges", and an "itemIds"
 * value containing an integer, an int[], a collection of integers, or a comma-separated string.
 *
 * Adds two entries to the message data:
 * - "charges": Map of item IDs to their charges. Unknown items return -1; unlimited items return -2.
 * - "storage": Map of item IDs to their stored item IDs and quantities.
 *
 * Example:
 * <pre>
 * Map<String, Object> data = new HashMap<>();
 * data.put("itemIds", "12926, 12924, 12934");
 * eventBus.post(new PluginMessage("tictac7x-charges", "charges", data));
 * </pre>
 */
public class PluginMessageProvider {
    private final Map<Integer, ChargedItemBase> chargedItemsByItemId = new HashMap<>();

    public PluginMessageProvider(ChargedItemBase[] chargedItems) {
        for (ChargedItemBase chargedItem : chargedItems) {
            for (TriggerItem triggerItem : chargedItem.items) {
                chargedItemsByItemId.putIfAbsent(triggerItem.itemId, chargedItem);
            }
        }
    }

    public void onPluginMessage(PluginMessage event) {
        if (
            !TicTac7xChargesImprovedConfig.group.equals(event.getNamespace()) ||
            !"charges".equals(event.getName()) ||
            !event.getData().containsKey("itemIds")
        ) return;

        Map<String, Object> data = event.getData();
        Object requested = data.get("itemIds");
        List<Integer> itemIds = new ArrayList<>();

        if (requested instanceof Integer) {
            itemIds.add((Integer) requested);
        } else if (requested instanceof int[]) {
            for (int itemId : (int[]) requested) {
                itemIds.add(itemId);
            }
        } else if (requested instanceof Collection) {
            for (Object itemId : (Collection<?>) requested) {
                if (itemId instanceof Integer) {
                    itemIds.add((Integer) itemId);
                }
            }
        } else if (requested instanceof String) {
            for (String itemId : ((String) requested).split(",")) {
                try {
                    itemIds.add(Integer.parseInt(itemId.trim()));
                } catch (NumberFormatException ignored) {}
            }
        } else {
            return;
        }

        Map<Integer, Integer> charges = new HashMap<>();
        Map<Integer, Map<Integer, Integer>> storage = new HashMap<>();

        for (int itemId : itemIds) {
            Optional<ChargedItemBase> chargedItem = Optional.ofNullable(chargedItemsByItemId.get(itemId));
            charges.put(itemId, chargedItem.isPresent() ? chargedItem.get().getCharges(itemId) : ChargeId.UNKNOWN);

            if (chargedItem.isPresent() && chargedItem.get() instanceof ChargedItemWithStorage) {
                Map<Integer, Integer> stored = new HashMap<>();
                for (StorageItem storageItem : ((ChargedItemWithStorage) chargedItem.get()).getStorage().getItems()) {
                    stored.merge(storageItem.itemId, storageItem.getQuantity(), Integer::sum);
                }
                storage.put(itemId, stored);
            }
        }

        data.put("charges", charges);
        data.put("storage", storage);
    }
}