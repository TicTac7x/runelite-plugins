package tictac7x.charges.events;

import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.client.chat.*;
import tictac7x.charges.*;

public class CustomAnimationChanged {
    public Actor actor;

    public CustomAnimationChanged(AnimationChanged event) {
        this.actor = event.getActor();
    }

    public void showDebugIds(ChatMessageManager chatMessageManager) {
        TicTac7xChargesImprovedPlugin.sendChatMessage(chatMessageManager, "[Item Charges Improved] Animation ID: " + actor.getAnimation());
    }
}
