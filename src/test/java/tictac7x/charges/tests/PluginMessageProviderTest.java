package tictac7x.charges.tests;

import net.runelite.client.events.PluginMessage;
import org.junit.Test;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.item.ChargedItemBase;
import tictac7x.charges.item.ChargedItemWithStorage;
import tictac7x.charges.item.storage.StorageItems;
import tictac7x.charges.item.storage.StorageItem;
import tictac7x.charges.item.triggers.TriggerItem;
import tictac7x.charges.store.PluginMessageProvider;
import tictac7x.charges.store.ids.ChargeId;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PluginMessageProviderTest {
    private static final int ITEM_ID = 100;
    private static final int SECOND_ITEM_ID = 101;

    @Test
    public void provideIntArray() {
        ChargedItemBase chargedItem = chargedItem(ITEM_ID);
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem});
        Map<String, Object> data = data(new int[]{ITEM_ID, 999});

        provider.provide(event(data));

        assertEquals(Map.of(ITEM_ID, 25, 999, ChargeId.UNKNOWN), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideIntegerCollection() {
        ChargedItemBase chargedItem = chargedItem(ITEM_ID, SECOND_ITEM_ID);
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem});
        Map<String, Object> data = data(Arrays.asList(ITEM_ID, "invalid", SECOND_ITEM_ID));

        provider.provide(event(data));

        assertEquals(Map.of(ITEM_ID, 25, SECOND_ITEM_ID, 25), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideCommaSeparatedString() {
        ChargedItemBase chargedItem = chargedItem(ITEM_ID, SECOND_ITEM_ID);
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem});
        Map<String, Object> data = data(" " + ITEM_ID + ", invalid, " + SECOND_ITEM_ID + ", , 999 ");

        provider.provide(event(data));

        assertEquals(Map.of(ITEM_ID, 25, SECOND_ITEM_ID, 25, 999, ChargeId.UNKNOWN), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideStorageContents() {
        ChargedItemWithStorage chargedItem = mock(ChargedItemWithStorage.class);
        chargedItem.items = new TriggerItem[]{new TriggerItem(ITEM_ID)};
        when(chargedItem.getCharges(ITEM_ID)).thenReturn(7);

        StorageItems storageItems = new StorageItems();
        storageItems.put(new StorageItem(200, 3));
        storageItems.put(new StorageItem(201, 5));
        when(chargedItem.getStorage()).thenReturn(storageItems);

        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem});
        Map<String, Object> data = data(new int[]{ITEM_ID});

        provider.provide(event(data));

        assertEquals(Map.of(ITEM_ID, 7), data.get("charges"));
        assertEquals(Map.of(ITEM_ID, Map.of(200, 3, 201, 5)), data.get("storage"));
    }

    @Test
    public void ignoresMessagesThatDoNotMatch() {
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem(ITEM_ID)});

        Map<String, Object> wrongNamespace = data(new int[]{ITEM_ID});
        provider.provide(new PluginMessage("other-plugin", "charges", wrongNamespace));
        assertFalse(wrongNamespace.containsKey("charges"));

        Map<String, Object> wrongName = data(new int[]{ITEM_ID});
        provider.provide(new PluginMessage(TicTac7xChargesImprovedConfig.group, "other", wrongName));
        assertFalse(wrongName.containsKey("charges"));

        Map<String, Object> missingItemIds = new HashMap<>();
        provider.provide(event(missingItemIds));
        assertFalse(missingItemIds.containsKey("charges"));
    }

    @Test
    public void ignoresUnsupportedItemIdsType() {
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{chargedItem(ITEM_ID)});
        Map<String, Object> data = data(ITEM_ID);

        provider.provide(event(data));

        assertEquals(ITEM_ID, data.get("itemIds"));
        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }

    private ChargedItemBase chargedItem(int... itemIds) {
        ChargedItemBase chargedItem = mock(ChargedItemBase.class);
        chargedItem.items = Arrays.stream(itemIds)
            .mapToObj(TriggerItem::new)
            .toArray(TriggerItem[]::new);
        when(chargedItem.getCharges(anyInt())).thenReturn(25);
        return chargedItem;
    }

    private Map<String, Object> data(Object itemIds) {
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", itemIds);
        return data;
    }

    private PluginMessage event(Map<String, Object> data) {
        return new PluginMessage(TicTac7xChargesImprovedConfig.group, "charges", data);
    }
}
