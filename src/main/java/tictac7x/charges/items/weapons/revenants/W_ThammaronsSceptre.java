package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

public class W_ThammaronsSceptre extends _RevenantWeapon {
    public W_ThammaronsSceptre(Provider provider) {
        // The autocast variant has " (a)" appended to its name.
        this(TicTac7xChargesImprovedConfig.thammarons_sceptre, ItemID.WILD_CAVE_SCEPTRE_CHARGED, "Thammaron's sceptre( \\(a\\))?", provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_UNCHARGED).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_CHARGED),

            // Autocast (a) variant.
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_UNCHARGED_RECOL).fixedCharges(0),
            new TriggerItem(ItemID.WILD_CAVE_SCEPTRE_CHARGED_RECOL),
        };
    }

    // Every combat spell cast with the sceptre equipped uses a charge, autocast or not.
    protected W_ThammaronsSceptre(String configKey, int itemId, String itemNameRegex, Provider provider) {
        super(configKey, itemId, itemNameRegex, provider,
            // Powered staff attack and standard spellbook.
            AnimationID.HUMAN_CASTWAVE_STAFF,
            AnimationID.HUMAN_CASTWAVE_STAFF_WALKMERGE,
            AnimationID.HUMAN_CASTSTRIKE_STAFF,
            AnimationID.HUMAN_CASTSTRIKE_STAFF_WALKMERGE,
            AnimationID.HUMAN_CAST_SURGE,
            AnimationID.HUMAN_CAST_SURGE_WALKMERGE,
            AnimationID.HUMAN_CASTING,
            // Ancient Magicks.
            AnimationID.ZAROS_CASTING,
            AnimationID.ZAROS_CASTING_WALKMERGE,
            AnimationID.ZAROS_VERTICAL_CASTING,
            AnimationID.ZAROS_VERTICAL_CASTING_WALKMERGE
        );
    }
}
