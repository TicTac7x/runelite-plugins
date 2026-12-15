package tictac7x.charges.tests;

import net.runelite.api.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import org.junit.*;
import tictac7x.charges.*;
import tictac7x.charges.events.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.items.weapons.blowpipes.*;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ToxicBlowpipeTest extends _BaseTest {
    private void mockName(int itemId, String name) {
        ItemComposition composition = mock(ItemComposition.class);
        lenient().when(composition.getName()).thenReturn(name);
        lenient().when(itemManager.getItemComposition(itemId)).thenReturn(composition);
    }

    private void useOnBlowpipe(int itemId, String name) {
        store.onMenuOptionClicked(new CustomMenuOptionClicked(0, name, "Use", 0, "WIDGET_TARGET", itemId, -1));
        store.onMenuOptionClicked(new CustomMenuOptionClicked(0, name + " -> Toxic blowpipe", "Use", 0, "WIDGET_TARGET_ON_WIDGET", ItemID.TOXIC_BLOWPIPE_LOADED, -1));
    }

    private void inventory(StorageItem... items) {
        store.onItemContainerChanged(new CustomItemContainerChanged(InventoryID.INV, List.of(items)));
    }

    @Test
    public void loadingIsSyncedFromTheGameMessageOnly() {
        mockName(ItemID.SNAKEBOSS_SCALE, "Zulrah's scales");
        mockName(ItemID.AMETHYST_DART, "Amethyst dart");
        mockName(ItemID.TOXIC_BLOWPIPE_LOADED, "Toxic blowpipe");

        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});

        // Empty blowpipe, 8 darts and 10 scales in the inventory.
        inventory(
            new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1),
            new StorageItem(ItemID.AMETHYST_DART, 8),
            new StorageItem(ItemID.SNAKEBOSS_SCALE, 10)
        );
        assertEquals("0", blowpipe.getTotalChargesString());

        // Load darts: the game prints the contents, then the darts leave the inventory.
        useOnBlowpipe(ItemID.AMETHYST_DART, "Amethyst dart");
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Darts: Amethyst dart x 8. Scales: 0 (0)."));
        inventory(
            new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1),
            new StorageItem(ItemID.SNAKEBOSS_SCALE, 10)
        );
        assertEquals(8, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
        assertEquals(0, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        assertEquals("0", blowpipe.getTotalChargesString());

        // Load scales the same way. Must end at 10, not 20.
        useOnBlowpipe(ItemID.SNAKEBOSS_SCALE, "Zulrah's scales");
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Darts: Amethyst dart x 8. Scales: 10 (1)."));
        inventory(
            new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1)
        );
        assertEquals(8, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
        assertEquals(10, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        assertEquals("8", blowpipe.getTotalChargesString());
    }

    @Test
    public void expectedUseAccumulatesAndMarksEstimate() {
        lenient().when(config.showEstimateMarker()).thenReturn(true);
        lenient().when(config.showEstimateReminder()).thenReturn(true);

        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));

        blowpipe.storage.put(ItemID.SNAKEBOSS_SCALE, 30);
        blowpipe.storage.put(ItemID.AMETHYST_DART, 20);
        blowpipe.markExact();
        assertFalse(blowpipe.isEstimate());
        assertEquals("20", blowpipe.getTotalChargesString());

        // 2/3 of attacks use a scale: nothing after one, one after two, two after three.
        blowpipe.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(30, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        assertTrue(blowpipe.isEstimate());
        assertEquals("~20", blowpipe.getTotalChargesString());
        blowpipe.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(29, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        blowpipe.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(28, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));

        // 20 % dart use with an assembler: one dart per five shots.
        for (int i = 0; i < 4; i++) blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(20, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
        blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(19, blowpipe.getStorage().count(ItemID.AMETHYST_DART));

        // The reminder goes out once per session, on a container update while estimated.
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));
        verify(chatMessageManager, times(1)).queue(any());

        // A sync clears the estimate and the partial use.
        blowpipe.markExact();
        assertFalse(blowpipe.isEstimate());
        assertEquals("19", blowpipe.getTotalChargesString());
        blowpipe.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(28, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
    }

    @Test
    public void runningOutOfScalesKeepsThePartialDartUse() {
        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));

        blowpipe.storage.put(ItemID.SNAKEBOSS_SCALE, 1);
        blowpipe.storage.put(ItemID.AMETHYST_DART, 10);
        blowpipe.markExact();

        // Four shots at 20 %: 80 % of a dart owed, none removed yet.
        for (int i = 0; i < 4; i++) blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(10, blowpipe.getStorage().count(ItemID.AMETHYST_DART));

        // Scales run out. Only the scales' partial use may be dropped.
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your Toxic blowpipe is out of charges!"));
        assertEquals(0, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        assertEquals("0", blowpipe.getTotalChargesString());

        // The fifth shot still completes the owed dart.
        blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(9, blowpipe.getStorage().count(ItemID.AMETHYST_DART));

        // Running out of darts clears the dart use but a Check-level sync is only claimed when everything is empty.
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your blowpipe has run out of darts."));
        assertEquals(0, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
        assertFalse(blowpipe.isEstimate());
    }

    @Test
    public void partialUseSurvivesAClientRestart() {
        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));

        blowpipe.storage.put(ItemID.SNAKEBOSS_SCALE, 30);
        blowpipe.storage.put(ItemID.AMETHYST_DART, 20);
        blowpipe.markExact();
        assertNull(configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, TicTac7xChargesImprovedConfig.toxic_blowpipe + TicTac7xChargesImprovedConfig._owed));

        // Four shots at 20 % and one attack's worth of scales: 80 % of a dart and 2/3 of a scale owed.
        for (int i = 0; i < 4; i++) blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        blowpipe.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(20, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
        assertEquals(30, blowpipe.getStorage().count(ItemID.SNAKEBOSS_SCALE));
        assertNotNull(configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, TicTac7xChargesImprovedConfig.toxic_blowpipe + TicTac7xChargesImprovedConfig._owed));

        // Restart: a fresh instance continues from the saved state instead of starting at zero.
        // (The storage itself loads on the client thread, which the tests call directly.)
        W_ToxicBlowpipe restarted = new W_ToxicBlowpipe(provider);
        restarted.storage.loadStorage();
        store.setChargedItems(new ChargedItemBase[]{restarted});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));
        assertTrue(restarted.isEstimate());
        assertEquals(20, restarted.getStorage().count(ItemID.AMETHYST_DART));

        restarted.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(19, restarted.getStorage().count(ItemID.AMETHYST_DART));
        restarted.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        assertEquals(29, restarted.getStorage().count(ItemID.SNAKEBOSS_SCALE));

        // Running out of scales drops only the scales' share from the saved state.
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your Toxic blowpipe is out of charges!"));
        restarted.removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);
        W_ToxicBlowpipe afterRunOut = new W_ToxicBlowpipe(provider);
        afterRunOut.storage.loadStorage();
        assertTrue(afterRunOut.isEstimate());
        for (int i = 0; i < 4; i++) afterRunOut.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(19, afterRunOut.getStorage().count(ItemID.AMETHYST_DART));
        afterRunOut.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(18, afterRunOut.getStorage().count(ItemID.AMETHYST_DART));

        // A sync clears the saved state, and a fresh instance starts clean.
        afterRunOut.markExact();
        assertNull(configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, TicTac7xChargesImprovedConfig.toxic_blowpipe + TicTac7xChargesImprovedConfig._owed));
        W_ToxicBlowpipe synced = new W_ToxicBlowpipe(provider);
        synced.storage.loadStorage();
        assertFalse(synced.isEstimate());
        for (int i = 0; i < 4; i++) synced.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(18, synced.getStorage().count(ItemID.AMETHYST_DART));
    }

    @Test
    public void staleOwedIsIgnoredWhenChargesAreExact() {
        // Charges marked exact but a leftover owed entry in the config: the entry must not be used.
        configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, TicTac7xChargesImprovedConfig.toxic_blowpipe + TicTac7xChargesImprovedConfig._exact, "true");
        configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, TicTac7xChargesImprovedConfig.toxic_blowpipe + TicTac7xChargesImprovedConfig._owed, "{\"" + ItemID.AMETHYST_DART + "\":80}");

        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));
        blowpipe.storage.put(ItemID.SNAKEBOSS_SCALE, 30);
        blowpipe.storage.put(ItemID.AMETHYST_DART, 20);

        assertFalse(blowpipe.isEstimate());
        blowpipe.removeExpected(ItemID.AMETHYST_DART, 20, 100);
        assertEquals(20, blowpipe.getStorage().count(ItemID.AMETHYST_DART));
    }

    @Test
    public void chargesAreTheScarcerOfDartsAndScales() {
        W_ToxicBlowpipe blowpipe = new W_ToxicBlowpipe(provider);
        store.setChargedItems(new ChargedItemBase[]{blowpipe});
        inventory(new StorageItem(ItemID.TOXIC_BLOWPIPE_LOADED, 1));

        blowpipe.storage.put(ItemID.SNAKEBOSS_SCALE, 600);
        assertEquals("0", blowpipe.getTotalChargesString());
        assertEquals(config.getColorEmpty(), blowpipe.getTotalTextColor());

        blowpipe.storage.put(ItemID.DRAGON_DART, 50);
        assertEquals("50", blowpipe.getTotalChargesString());

        // Darts gone, scales left: must read 0, never fall back to the scale count.
        blowpipe.storage.remove(ItemID.DRAGON_DART);
        assertEquals("0", blowpipe.getTotalChargesString());
        assertEquals(config.getColorEmpty(), blowpipe.getTotalTextColor());
    }
}
