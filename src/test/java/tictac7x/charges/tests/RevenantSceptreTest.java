package tictac7x.charges.tests;

import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import org.junit.*;
import tictac7x.charges.events.*;
import tictac7x.charges.items.weapons.revenants.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RevenantSceptreTest extends _BaseTest {
    @Test
    public void AccursedSceptre() {
        W_AccursedSceptre sceptre = new W_AccursedSceptre(provider);
        setupEquipmentItem(sceptre);

        // Check
        store.onMenuOptionClicked(new CustomMenuOptionClicked(-1, "Accursed sceptre", "Check", -1, "", ItemID.WILD_CAVE_ACCURSED_CHARGED, -1));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your sceptre has 51 charges left powering it."));
        assertEquals(51, sceptre.getTotalCharges());

        // Charge
        store.onMenuOptionClicked(new CustomMenuOptionClicked(-1, "Revenant ether -> Accursed sceptre", "Use", -1, "", ItemID.WILD_CAVE_ACCURSED_CHARGED, -1));
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "You add a further 1 revenant ether to your weapon, giving it a total of 1 charge."));
        assertEquals(1, sceptre.getTotalCharges());

        // Bank auto-charge
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "The banker charges your Accursed sceptre (a) using 628x Revenant ether."));
        assertEquals(629, sceptre.getTotalCharges());

        // Autocast attack
        Player player = mock(Player.class);
        when(client.getLocalPlayer()).thenReturn(player);
        when(player.getAnimation()).thenReturn(AnimationID.ZAROS_VERTICAL_CASTING_WALKMERGE);
        AnimationChanged animationChanged = new AnimationChanged();
        animationChanged.setActor(player);
        store.onAnimationChanged(animationChanged);
        assertEquals(628, sceptre.getTotalCharges());

        // Special attack
        when(player.getAnimation()).thenReturn(AnimationID.HUMAN_SPECIAL_ACCURSED);
        store.onAnimationChanged(animationChanged);
        assertEquals(627, sceptre.getTotalCharges());
    }
}
