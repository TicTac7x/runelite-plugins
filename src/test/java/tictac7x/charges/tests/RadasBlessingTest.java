package tictac7x.charges.tests;

import net.runelite.api.ChatMessageType;
import net.runelite.api.gameval.*;
import org.junit.Test;
import tictac7x.charges.events.CustomChatMessage;
import tictac7x.charges.events.CustomItemContainerChanged;
import tictac7x.charges.item.ChargedItemBase;
import tictac7x.charges.items.utils.U_RadasBlessing;
import tictac7x.charges.item.storage.*;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

public class RadasBlessingTest extends _BaseTest {
    @Test
    public void shouldTrackDailyTeleportsForEachBlessingTier() {
        when(config.getStorageBank()).thenReturn("");

        U_RadasBlessing blessing = new U_RadasBlessing(provider);
        store.setChargedItems(new ChargedItemBase[]{blessing});

        setBlessingInInventory(ItemID.ZEAH_BLESSING_EASY);
        store.onResetDaily("2026-12-20");
        assertEquals(3, blessing.getCharges(blessing.itemId));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "You have used 1 of your 3 Kourend Woodland teleports for today."));
        assertEquals(2, blessing.getCharges(blessing.itemId));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "You have already used your available Kourend Woodland teleports for today. Try again tomorrow after the blessing has recharged."));
        assertEquals(0, blessing.getCharges(blessing.itemId));

        setBlessingInInventory(ItemID.ZEAH_BLESSING_MEDIUM);
        store.onResetDaily("2026-12-21");
        assertEquals(5, blessing.getCharges(blessing.itemId));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "You have used 2 of your 5 Kourend Woodland teleports for today."));
        assertEquals(3, blessing.getCharges(blessing.itemId));

        setBlessingInInventory(ItemID.ZEAH_BLESSING_HARD);
        store.onResetDaily("2026-12-22");
        assertEquals(3, blessing.getCharges(blessing.itemId));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "You have used 1 of your 3 Mount Karuulm teleports for today."));
        assertEquals(2, blessing.getCharges(blessing.itemId));
    }

    private void setBlessingInInventory(int itemId) {
        store.onItemContainerChanged(new CustomItemContainerChanged(InventoryID.INV, List.of(new StorageItem(itemId, 1))));
    }
}
