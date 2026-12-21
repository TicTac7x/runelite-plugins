package tictac7x.charges.tests;

import net.runelite.api.gameval.ItemID;
import net.runelite.client.events.PluginMessage;
import org.junit.Test;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.items.utils.U_HerbSack;
import tictac7x.charges.items.weapons.W_CrystalBow;
import tictac7x.charges.store.PluginMessageProvider;
import tictac7x.charges.store.ids.ChargeId;

import java.util.*;

import static org.junit.Assert.*;

public class PluginMessageProviderTest extends _BaseTest {
    @Test
    public void provideIntArray() {
        W_CrystalBow crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(new int[]{ItemID.CRYSTAL_BOW, ItemID.CRYSTAL_BOW_2500, ItemID.COINS});

        provider.onPluginMessage(event(data));

        assertEquals(Map.of(
            ItemID.CRYSTAL_BOW, 25,
            ItemID.CRYSTAL_BOW_2500, 2500,
            ItemID.COINS, ChargeId.UNKNOWN
        ), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideIntegerCollection() {
        W_CrystalBow crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(Arrays.asList(ItemID.CRYSTAL_BOW, "invalid", ItemID.CRYSTAL_BOW_2500));

        provider.onPluginMessage(event(data));

        assertEquals(Map.of(ItemID.CRYSTAL_BOW, 25, ItemID.CRYSTAL_BOW_2500, 2500), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideCommaSeparatedString() {
        W_CrystalBow crystalBow = crystalBow();
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow});
        Map<String, Object> data = data(" " + ItemID.CRYSTAL_BOW + ", invalid, " + ItemID.CRYSTAL_BOW_2500 + ", , " + ItemID.COINS);

        provider.onPluginMessage(event(data));

        assertEquals(Map.of(
            ItemID.CRYSTAL_BOW, 25,
            ItemID.CRYSTAL_BOW_2500, 2500,
            ItemID.COINS, ChargeId.UNKNOWN
        ), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void provideStorageContents() {
        U_HerbSack herbSack = new U_HerbSack(this.provider);
        herbSack.storage.put(ItemID.UNIDENTIFIED_GUAM, 3);
        herbSack.storage.put(ItemID.UNIDENTIFIED_MARENTILL, 5);

        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{herbSack});
        Map<String, Object> data = data(new int[]{ItemID.SLAYER_HERB_SACK});

        provider.onPluginMessage(event(data));

        assertEquals(Map.of(ItemID.SLAYER_HERB_SACK, 8), data.get("charges"));
        assertEquals(Map.of(ItemID.SLAYER_HERB_SACK, Map.of(
            ItemID.UNIDENTIFIED_GUAM, 3,
            ItemID.UNIDENTIFIED_MARENTILL, 5
        )), data.get("storage"));
    }

    @Test
    public void ignoresMessagesThatDoNotMatch() {
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow()});

        Map<String, Object> wrongNamespace = data(new int[]{ItemID.CRYSTAL_BOW});
        provider.onPluginMessage(new PluginMessage("other-plugin", "charges", wrongNamespace));
        assertFalse(wrongNamespace.containsKey("charges"));

        Map<String, Object> wrongName = data(new int[]{ItemID.CRYSTAL_BOW});
        provider.onPluginMessage(new PluginMessage(TicTac7xChargesImprovedConfig.group, "other", wrongName));
        assertFalse(wrongName.containsKey("charges"));

        Map<String, Object> missingItemIds = new HashMap<>();
        provider.onPluginMessage(event(missingItemIds));
        assertFalse(missingItemIds.containsKey("charges"));
    }

    @Test
    public void provideSingleInteger() {
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow()});
        Map<String, Object> data = data(ItemID.CRYSTAL_BOW);

        provider.onPluginMessage(event(data));

        assertEquals(ItemID.CRYSTAL_BOW, data.get("itemIds"));
        assertEquals(Map.of(ItemID.CRYSTAL_BOW, 25), data.get("charges"));
        assertEquals(Collections.emptyMap(), data.get("storage"));
    }

    @Test
    public void ignoresUnsupportedItemIdsType() {
        PluginMessageProvider provider = new PluginMessageProvider(new tictac7x.charges.item.ChargedItemBase[]{crystalBow()});
        Map<String, Object> data = data((long) ItemID.CRYSTAL_BOW);

        provider.onPluginMessage(event(data));

        assertEquals((long) ItemID.CRYSTAL_BOW, data.get("itemIds"));
        assertFalse(data.containsKey("charges"));
        assertFalse(data.containsKey("storage"));
    }

    private W_CrystalBow crystalBow() {
        W_CrystalBow crystalBow = new W_CrystalBow(this.provider);
        crystalBow.setCharges(25);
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
