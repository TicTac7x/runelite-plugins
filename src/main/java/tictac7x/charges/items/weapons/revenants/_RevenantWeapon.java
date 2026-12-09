package tictac7x.charges.items.weapons.revenants;

import tictac7x.charges.item.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

import java.util.*;

public abstract class _RevenantWeapon extends ChargedItem {
    public _RevenantWeapon(String configKey, int itemId, String itemNameRegex, Provider provider, int ...attackAnimationIds) {
        super(configKey, itemId, provider);

        this.triggers.addAll(List.of(
            // Check.
            new OnChatMessage("Your \\w+ has (?<charges>.+) charges? left powering it.").onItemClick().setDynamicallyCharges(),

            // Activate.
            new OnChatMessage("You use 1000 ether to activate the weapon.").onItemClick().setFixedCharges(0),

            // Charge.
            new OnChatMessage("You add( a further)? .* revenant ether to your weapon, giving it a total of (?<charges>.+) charges?.").onItemClick().setDynamicallyCharges(),

            // Attack.
            new OnAnimationChanged(attackAnimationIds).isEquipped().decreaseCharges(1),

            // Auto-charge.
            new OnChatMessageItemAutoCharged(itemNameRegex, "Revenant ether", 1, this)
        ));
    }
}
