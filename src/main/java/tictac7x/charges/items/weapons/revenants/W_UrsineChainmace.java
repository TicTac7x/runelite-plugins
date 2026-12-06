package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_UrsineChainmace extends _RevenantWeapon {
    public W_UrsineChainmace(Provider provider) {
        super(TicTac7xChargesImprovedConfig.ursine_chainmace, ItemID.WILD_CAVE_URSINE_CHARGED, "Ursine chainmace", Type.CHAINMACE, provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_URSINE_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_URSINE_CHARGED),
        };
    }
}
