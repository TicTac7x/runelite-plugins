package tictac7x.charges.tests;

import net.runelite.api.*;
import org.junit.*;
import tictac7x.charges.events.*;
import tictac7x.charges.items.weapons.W_ScytheOfVitur;

import static org.junit.Assert.*;

public class ScytheOfViturTest extends _BaseTest {
    @Test
    public void ScytheOfVitur() {
        W_ScytheOfVitur scytheOfVitur = new W_ScytheOfVitur(provider);
        setupEquipmentItem(scytheOfVitur);

        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your Sanguine Scythe of vitur has 100 charges remaining."));
        assertEquals(100, scytheOfVitur.getTotalCharges());

        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, "Your sanguine scythe of Vitur has 200 charges remaining."));
        assertEquals(200, scytheOfVitur.getTotalCharges());
    }
}