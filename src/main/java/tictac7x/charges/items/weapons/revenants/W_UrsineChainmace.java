package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_UrsineChainmace extends W_ViggorasChainmace {
    public W_UrsineChainmace(Provider provider) {
        super(TicTac7xChargesImprovedConfig.ursine_chainmace, ItemID.WILD_CAVE_URSINE_CHARGED, "Ursine chainmace", provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_URSINE_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_URSINE_CHARGED),
        };

        // Special attack.
        this.triggers.add(new OnAnimationChanged(AnimationID.HUMAN_SPECIAL_URSINE, AnimationID.HUMAN_SPECIAL02_URSINE).isEquipped().decreaseCharges(1));
    }
}
