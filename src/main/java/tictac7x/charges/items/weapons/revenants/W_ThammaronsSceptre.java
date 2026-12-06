package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_ThammaronsSceptre extends _RevenantWeapon {
    public W_ThammaronsSceptre(Provider provider) {
        super(TicTac7xChargesImprovedConfig.thammarons_sceptre, ItemID.WILD_CAVE_SCEPTRE_CHARGED, "Thammaron's sceptre", Type.SCEPTRE, provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_CHARGED),

            // Autocast (a) variant, shares charges with the regular sceptre.
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_UNCHARGED_RECOL).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_CHARGED_RECOL),
        };
    }
}
