package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_ViggorasChainmace extends _RevenantWeapon {
    public W_ViggorasChainmace(Provider provider) {
        this(TicTac7xChargesImprovedConfig.viggoras_chainmace, ItemID.WILD_CAVE_CHAINMACE_CHARGED, "Viggora's chainmace", provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_CHAINMACE_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_CHAINMACE_CHARGED),
        };
    }

    protected W_ViggorasChainmace(String configKey, int itemId, String itemNameRegex, Provider provider) {
        super(configKey, itemId, itemNameRegex, provider,
            AnimationID.WILD_CAVE_CHAINMACE_CRUSH,
            AnimationID.WILD_CAVE_CHAINMACE_STAB
        );
    }
}
