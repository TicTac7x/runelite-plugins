package tictac7x.charges.tests;

import net.runelite.api.gameval.ItemID;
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
    @Test
    public void provideIntArray() {
        ChargedItemBase crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(new int[]{ItemID.CRYSTAL_BOW, ItemID.COINS_995});

        provider.provide(event(data));

        assertEquals(Map.of(ItemID.CRYSTAL_BOW, 25, ItemID.COINS_995, ChargeId.UNKNOWN), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideIntegerCollection() {
        ChargedItemBase crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(Arrays.asList(ItemID.CRYSTAL_BOW, "invalid", ItemID.CRYSTAL_BOW_2500));

        provider.provide(event(data));

        assertEquals(Map.of(ItemID.CRYSTAL_BOW, 25, ItemID.CRYSTAL_BOW_2500, 25), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideCommaSeparatedString() {
        ChargedItemBase crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(" " + ItemID.CRYSTAL_BOW + ", invalid, " + ItemID.CRYSTAL_BOW_2500 + ", , " + ItemID.COINS_995);

        provider.provide(event(data));

        assertEquals(Map.of(
            ItemID.CRYSTAL_BOW, 25,
            ItemID.CRYSTAL_BOW_2500, 25,
            ItemID.COINS_995, ChargeId.UNKNOWN
        ), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideStorageContents() {
        ChargedItemWithStorage herbSack = mock(ChargedItemWithStorage.class);
        herbSack.items = new TriggerItem[]{new TriggerItem(ItemID.SLAYER_HERB_SACK)};
        when(herbSack.getCharges(ItemID.SLAYER_HERB_SACK)).thenReturn(7);

        StorageItems storageItems = new StorageItems();
        storageItems.put(new StorageItem(ItemID.UNIDENTIFIED_GUAM, 3));
        storageItems.put(new StorageItem(ItemID.UNIDENTIFIED_MARENTILL, 5));
        when(herbSack.getStorage()).thenReturn(storageItems);

        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{herbSack});
        Map<String, Object> data = data(new int[]{ItemID.SLAYER_HERB_SACK});

        provider.provide(event(data));

        assertEquals(Map.of(ItemID.SLAYER_HERB_SACK, 7), data.get("charges"));
        assertEquals(Map.of(ItemID.SLAYER_HERB_SACK, Map.of(
            ItemID.UNIDENTIFIED_GUAM, 3,
            ItemID.UNIDENTIFIED_MARENTILL, 5
        )), data.get("storage"));
    }

    @Test
    public void ignoresMessagesThatDoNotMatch() {
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{crystalBow()});

        Map<String, Object> wrongNamespace = data(new int[]{ItemID.CRYSTAL_BOW});
        provider.provide(new PluginMessage("other-plugin", "charges", wrongNamespace));
        assertFalse(wrongNamespace.containsKey("charges"));

        Map<String, Object> wrongName = data(new int[]{ItemID.CRYSTAL_BOW});
        provider.provide(new PluginMessage(TicTac7xChargesImprovedConfig.group, "other", wrongName));
        assertFalse(wrongName.containsKey("charges"));

        Map<String, Object> missingItemIds = new HashMap<>();
        provider.provide(event(missingItemIds));
        assertFalse(missingItemIds.containsKey("charges"));
    }

    @Test
    public void ignoresUnsupportedItemIdsType() {
        PluginMessageProvider provider = new PluginMessageProvider(new ChargedItemBase[]{crystalBow()});
        Map<String, Object> data = data(ItemID.CRYSTAL_BOW);

        provider.provide(event(data));

        assertEquals(ItemID.CRYSTAL_BOW, data.get("itemIds"));
        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }

    private ChargedItemBase crystalBow() {
        ChargedItemBase crystalBow = mock(ChargedItemBase.class);
        crystalBow.items = new TriggerItem[]{
            new TriggerItem(ItemID.CRYSTAL_BOW),
            new TriggerItem(ItemID.CRYSTAL_BOW_2500)
        };
        when(crystalBow.getCharges(anyInt())).thenReturn(25);
        return crystalBow;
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
