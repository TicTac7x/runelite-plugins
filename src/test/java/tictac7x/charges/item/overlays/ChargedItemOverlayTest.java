package tictac7x.charges.item.overlays;

import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChargedItemOverlayTest {
    @Test
    public void shouldHideGroupStorageOverlayWhenEnabled() {
        int parentId = InterfaceID.Bankmain.GIM_STORAGE;

        assertTrue(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, true));
    }

    @Test
    public void shouldShowGroupStorageOverlayWhenDisabled() {
        int parentId = InterfaceID.Bankmain.GIM_STORAGE;

        assertFalse(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, false));
    }

    @Test
    public void shouldNotHideOverlaysOutsideGroupStorage() {
        int parentId = InterfaceID.Bankmain.ITEMS_CONTAINER;

        assertFalse(ChargedItemOverlay.shouldHideGroupStorageOverlay(parentId, true));
    }
}
