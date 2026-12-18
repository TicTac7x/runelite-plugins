package tictac7x.charges.item.overlays;

import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChargedItemOverlayTest {
    @Test
    public void shouldHideGroupStorageOverlayWhenEnabled() {
        int parentId = InterfaceID.Bank.GIM_STORAGE;

        assertTrue(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, true));
    }

    @Test
    public void shouldShowGroupStorageOverlayWhenDisabled() {
        int parentId = WidgetID.GROUP_STORAGE_GROUP_ID << 16;

        assertFalse(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, false));
    }

    @Test
    public void shouldNotHideOverlaysOutsideGroupStorage() {
        int parentId = InterfaceID.Bank.MAIN;

        assertFalse(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, true));
    }
}
