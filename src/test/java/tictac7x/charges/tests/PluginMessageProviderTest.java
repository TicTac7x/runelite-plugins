package tictac7x.charges.tests;

import net.runelite.client.events.PluginMessage;
import org.junit.Test;
import tictac7x.charges.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.store.ids.ChargeId;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PluginMessageProviderTest {
    @Test
    public void providesChargesAndStorageForRequestedItems() {
        PluginMessage event = mock(PluginMessage.class);
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", new int[]{100, 200, 300});
        when(event.getNamespace()).thenReturn(TicTac7xChargesImprovedConfig.group);
        when(event.getName()).thenReturn("charges");
        when(event.getData()).thenReturn(data);

        ChargedItemBase chargedItem = mock(ChargedItemBase.class);
        when(chargedItem.getCharges(100)).thenReturn(50);

        ChargedItemWithStorage chargedItemWithStorage = mock(ChargedItemWithStorage.class);
        StorageItems storageItems = mock(StorageItems.class);
        when(chargedItemWithStorage.getCharges(200)).thenReturn(75);
        when(chargedItemWithStorage.getStorage()).thenReturn(storageItems);
        when(storageItems.getItems()).thenReturn(Collections.singletonList(new StorageItem(400, 12)));

        Map<Integer, ChargedItemBase> chargedItems = new HashMap<>();
        chargedItems.put(100, chargedItem);
        chargedItems.put(200, chargedItemWithStorage);

        new PluginMessageProvider(event, chargedItems);

        Map<Integer, Integer> charges = (Map<Integer, Integer>) data.get("charges");
        Map<Integer, Map<Integer, Integer>> storage = (Map<Integer, Map<Integer, Integer>>) data.get("storage");
        assertEquals(Integer.valueOf(50), charges.get(100));
        assertEquals(Integer.valueOf(75), charges.get(200));
        assertEquals(Integer.valueOf(ChargeId.UNKNOWN), charges.get(300));
        assertEquals(Integer.valueOf(12), storage.get(200).get(400));
        assertFalse(storage.containsKey(100));
    }

    @Test
    public void acceptsIntegerCollectionsAndIgnoresInvalidValues() {
        PluginMessage event = mock(PluginMessage.class);
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", Arrays.asList(100, "invalid", 200));
        when(event.getNamespace()).thenReturn(TicTac7xChargesImprovedConfig.group);
        when(event.getName()).thenReturn("charges");
        when(event.getData()).thenReturn(data);

        ChargedItemBase chargedItem = mock(ChargedItemBase.class);
        when(chargedItem.getCharges(100)).thenReturn(25);

        new PluginMessageProvider(event, Collections.singletonMap(100, chargedItem));

        Map<Integer, Integer> charges = (Map<Integer, Integer>) data.get("charges");
        assertEquals(2, charges.size());
        assertEquals(Integer.valueOf(25), charges.get(100));
        assertEquals(Integer.valueOf(ChargeId.UNKNOWN), charges.get(200));
    }

    @Test
    public void ignoresOtherPluginMessages() {
        PluginMessage event = mock(PluginMessage.class);
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", new int[]{100});
        when(event.getNamespace()).thenReturn("other-plugin");
        when(event.getName()).thenReturn("charges");
        when(event.getData()).thenReturn(data);

        new PluginMessageProvider(event, Collections.emptyMap());

        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }

    @Test
    public void ignoresOtherMessageNames() {
        PluginMessage event = mock(PluginMessage.class);
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", new int[]{100});
        when(event.getNamespace()).thenReturn(TicTac7xChargesImprovedConfig.group);
        when(event.getName()).thenReturn("other");
        when(event.getData()).thenReturn(data);

        new PluginMessageProvider(event, Collections.emptyMap());

        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }

    @Test
    public void ignoresUnsupportedItemIdInput() {
        PluginMessage event = mock(PluginMessage.class);
        Map<String, Object> data = new HashMap<>();
        data.put("itemIds", "100");
        when(event.getNamespace()).thenReturn(TicTac7xChargesImprovedConfig.group);
        when(event.getName()).thenReturn("charges");
        when(event.getData()).thenReturn(data);

        new PluginMessageProvider(event, Collections.emptyMap());

        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }
}
