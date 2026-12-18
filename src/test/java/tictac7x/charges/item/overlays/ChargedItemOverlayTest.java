package tictac7x.charges.item.overlays;

import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChargedItemOverlayTest {
    @Test
    public void shouldShowGroupStorageOverlayWhenEnabled() {
        int parentId = InterfaceID.Bankmain.GIM_STORAGE;

        assertTrue(ChargedItemOverlay.shouldShowGroupStorageOverlay(parentId, new TicTac7xChargesImprovedConfig() {
            @Override
            public boolean showGroupStorageOverlays() { return true; }
        }));
    }

    @Test
    public void shouldNotShowGroupStorageOverlayWhenDisabled() {
        int parentId = InterfaceID.Bankmain.GIM_STORAGE;

        assertFalse(ChargedItemOverlay.shouldShowGroupStorageOverlay(parentId, new TicTac7xChargesImprovedConfig() {
            @Override
            public boolean showGroupStorageOverlays() { return false; }
        }));
    }

    @Test
    public void shouldShowOverlaysOutsideGroupStorage() {
        int parentId = InterfaceID.Bankmain.ITEMS_CONTAINER;

        assertTrue(ChargedItemOverlay.shouldShowGroupStorageOverlay(parentId, new TicTac7xChargesImprovedConfig() {
            @Override
            public boolean showGroupStorageOverlays() { return false; }
        }));
    }
}
