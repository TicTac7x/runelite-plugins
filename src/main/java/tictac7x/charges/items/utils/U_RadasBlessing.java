package tictac7x.charges.items.utils;

import net.runelite.api.gameval.*;
import tictac7x.charges.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

import java.util.List;

public class U_RadasBlessing extends ChargedItem {
    public U_RadasBlessing(Provider provider) {
        super(TicTac7xChargesImprovedConfig.radas_blessing, ItemID.ZEAH_BLESSING_EASY, provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.ZEAH_BLESSING_EASY).maxCharges(3),
            new TriggerItem(ItemID.ZEAH_BLESSING_MEDIUM).maxCharges(5),
            new TriggerItem(ItemID.ZEAH_BLESSING_HARD).maxCharges(3),
            new TriggerItem(ItemID.ZEAH_BLESSING_ELITE).unlimitedCharges(),
        };

        this.triggers.addAll(List.of(
            new OnChatMessage("You have used (?<used>.+) of your (?<total>.+) Kourend Woodland teleports for today.").setDifferenceCharges(),
            new OnChatMessage("You have used (?<used>.+) of your (?<total>.+) Mount Karuulm teleports for today.").setDifferenceCharges(),
            new OnChatMessage("You have already used your available (?:Kourend Woodland|Mount Karuulm) teleports for today. Try again tomorrow after the blessing has recharged.").stringConsumer(message -> setCharges(0)),

            new OnResetDaily().specificItem(ItemID.ZEAH_BLESSING_EASY).setFixedCharges(3),
            new OnResetDaily().specificItem(ItemID.ZEAH_BLESSING_MEDIUM).setFixedCharges(5),
            new OnResetDaily().specificItem(ItemID.ZEAH_BLESSING_HARD).setFixedCharges(3)
        ));
    }
}
