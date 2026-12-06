package tictac7x.charges.items.weapons.revenants;

import net.runelite.api.gameval.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

import java.util.*;
import java.util.regex.*;

public abstract class _RevenantWeapon extends ChargedItem {
    public enum Type {
        BOW("bow", AnimationID.HUMAN_BOW),
        CHAINMACE("chainmace", AnimationID.WILD_CAVE_CHAINMACE_CRUSH, AnimationID.WILD_CAVE_CHAINMACE_STAB),
        // Every combat spell cast while the sceptre is equipped uses a charge, autocast or not.
        SCEPTRE("sceptre",
            // Strike, bolt and blast spells.
            AnimationID.HUMAN_CASTSTRIKE,
            AnimationID.HUMAN_CASTSTRIKE_STAFF,
            AnimationID.HUMAN_CASTSTRIKE_WALKMERGE,
            AnimationID.HUMAN_CASTSTRIKE_STAFF_WALKMERGE,

            // Wave spells and the powered staff attack.
            AnimationID.HUMAN_CASTWAVE,
            AnimationID.HUMAN_CASTWAVE_STAFF,
            AnimationID.HUMAN_CASTWAVE_WALKMERGE,
            AnimationID.HUMAN_CASTWAVE_STAFF_WALKMERGE,

            // Surge spells.
            AnimationID.HUMAN_CAST_SURGE,
            AnimationID.HUMAN_CAST_SURGE_WALKMERGE,

            // God spells, including Flames of Zamorak.
            AnimationID.HUMAN_CASTING,

            // Rush and blitz spells.
            AnimationID.ZAROS_CASTING,
            AnimationID.ZAROS_CASTING_WALKMERGE,

            // Burst and barrage spells.
            AnimationID.ZAROS_VERTICAL_CASTING,
            AnimationID.ZAROS_VERTICAL_CASTING_WALKMERGE
        );

        private final String nameInMessages;
        private final int[] attackAnimationIds;

        Type(String nameInMessages, int ...attackAnimationIds) {
            this.nameInMessages = nameInMessages;
            this.attackAnimationIds = attackAnimationIds;
        }
    }

    public _RevenantWeapon(String configKey, int itemId, String itemName, Type type, Provider provider) {
        super(configKey, itemId, provider);

        this.triggers.addAll(List.of(
            // Check.
            new OnChatMessage("Your " + type.nameInMessages + " has (?<charges>.+) charges? left powering it.").onItemClick().setDynamicallyCharges(),

            // Activate.
            new OnChatMessage("You use 1000 ether to activate the weapon.").onItemClick().setFixedCharges(0),

            // Charge.
            new OnChatMessage("You add( a further)? .* revenant ether to your weapon, giving it a total of (?<charges>.+) charges?.").onItemClick().setDynamicallyCharges(),

            // Attack.
            new OnAnimationChanged(type.attackAnimationIds).isEquipped().decreaseCharges(1),

            // Auto-charge, the autocast sceptres have an extra " (a)" in their name.
            new OnAutoChargeMessage(Pattern.quote(itemName) + "( \\(a\\))?", "Revenant ether", 1, this)
        ));
    }
}
