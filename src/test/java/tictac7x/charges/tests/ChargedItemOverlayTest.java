package tictac7x.charges.tests;

import net.runelite.api.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import org.junit.Test;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.item.overlays.ChargedItemBase;
import tictac7x.charges.item.overlays.ChargedItemOverlay;
import tictac7x.charges.store.Provider;

import java.awt.Graphics2D;

import static org.mockito.Mockito.*;

public class ChargedItemOverlayTest {
    @Test
    public void shouldCheckGroupStorageConfigForGroupStorageItems() {
        TicTac7xChargesImprovedConfig config = mock(TicTac7xChargesImprovedConfig.class);
        when(config.showOverlays()).thenReturn(true);
        when(config.showGroupStorageOverlays()).thenReturn(false);

        createOverlay(config).renderItemOverlay(mock(Graphics2D.class), 0, createWidgetItem(InterfaceID.Bankmain.GIM_STORAGE));

        verify(config).showGroupStorageOverlays();
    }

    @Test
    public void shouldNotCheckGroupStorageConfigForOtherItems() {
        TicTac7xChargesImprovedConfig config = mock(TicTac7xChargesImprovedConfig.class);
        when(config.showOverlays()).thenReturn(true);

        createOverlay(config).renderItemOverlay(mock(Graphics2D.class), 0, createWidgetItem(InterfaceID.Bankmain.ITEMS_CONTAINER));

        verify(config, never()).showGroupStorageOverlays();
    }

    @Test
    public void shouldReturnWhenWidgetItemIsNull() {
        TicTac7xChargesImprovedConfig config = mock(TicTac7xChargesImprovedConfig.class);

        createOverlay(config).renderItemOverlay(mock(Graphics2D.class), 0, null);

        verifyNoInteractions(config);
    }

    private WidgetItem createWidgetItem(int parentId) {
        Widget widget = mock(Widget.class);
        when(widget.getParentId()).thenReturn(parentId);

        WidgetItem widgetItem = mock(WidgetItem.class);
        when(widgetItem.getWidget()).thenReturn(widget);
        return widgetItem;
    }

    private ChargedItemOverlay createOverlay(TicTac7xChargesImprovedConfig config) {
        Provider provider = new Provider(null, null, null, null, null, null, null, null, null, null, config, null, null);
        return new ChargedItemOverlay(provider, new ChargedItemBase[0]);
    }
}
