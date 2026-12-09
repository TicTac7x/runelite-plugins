package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_CrawsBow extends _RevenantWeapon {
    public W_CrawsBow(Provider provider) {
        this(TicTac7xChargesImprovedConfig.craws_bow, ItemID.WILD_CAVE_BOW_UNCHARGED, "Craw's bow", provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_BOW_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_BOW_CHARGED),
        };
    }

    protected W_CrawsBow(String configKey, int itemId, String itemNameRegex, Provider provider) {
        super(configKey, itemId, itemNameRegex, provider, AnimationID.HUMAN_BOW);
    }
}
