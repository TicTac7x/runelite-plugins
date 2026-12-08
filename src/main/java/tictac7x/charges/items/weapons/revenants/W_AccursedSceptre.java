package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_AccursedSceptre extends W_ThammaronsSceptre {
    public W_AccursedSceptre(Provider provider) {
        // The autocast variant has " (a)" appended to its name.
        super(TicTac7xChargesImprovedConfig.accursed_sceptre, ItemID.WILD_CAVE_ACCURSED_CHARGED, "Accursed sceptre( \\(a\\))?", provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_ACCURSED_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_ACCURSED_CHARGED),

            // Autocast (a) variant.
            new TriggerItem(ItemID.WILD_CAVE_ACCURSED_UNCHARGED_RECOL).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_ACCURSED_CHARGED_RECOL),
        };

        // Special attack.
        this.triggers.add(new OnAnimationChanged(AnimationID.HUMAN_SPECIAL_ACCURSED).isEquipped().decreaseCharges(1));
    }
}
