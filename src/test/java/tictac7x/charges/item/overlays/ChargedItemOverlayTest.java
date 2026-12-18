package tictac7x.charges.item.overlays;

import net.runelite.api.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import static org.mockito.Mockito.*;
import org.junit.Test;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.store.Provider;

import static org.junit.Assert.*;

public class ChargedItemOverlayTest {
    @Test
    public void shouldShowGroupStorageOverlayWhenEnabled() {
        assertTrue(createOverlay(true).shouldShowGroupStorageOverlay(createWidgetItem(InterfaceID.Bankmain.GIM_STORAGE)));
    }

    @Test
    public void shouldNotShowGroupStorageOverlayWhenDisabled() {
        assertFalse(createOverlay(false).shouldShowGroupStorageOverlay(createWidgetItem(InterfaceID.Bankmain.GIM_STORAGE)));
    }

    @Test
    public void shouldShowOverlaysOutsideGroupStorage() {
        assertTrue(createOverlay(false).shouldShowGroupStorageOverlay(createWidgetItem(InterfaceID.Bankmain.ITEMS_CONTAINER)));
    }

    private WidgetItem createWidgetItem(int parentId) {
        Widget widget = mock(Widget.class);
        when(widget.getParentId()).thenReturn(parentId);

        WidgetItem widgetItem = mock(WidgetItem.class);
        when(widgetItem.getWidget()).thenReturn(widget);
        return widgetItem;
    }

    private ChargedItemOverlay createOverlay(boolean showGroupStorageOverlays) {
        TicTac7xChargesImprovedConfig config = new TicTac7xChargesImprovedConfig() {
            @Override
            public boolean showGroupStorageOverlays() {
                return showGroupStorageOverlays;
            }
        };

        Provider provider = new Provider(null, null, null, null, null, null, null, null, null, null, config, null, null);
        return new ChargedItemOverlay(provider, new ChargedItemBase[0]);
    }
}
