package tictac7x.charges.item;

import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;
import tictac7x.charges.store.ids.*;

import java.util.Optional;

public class ChargedItem extends ChargedItemBase {
    private int charges;

    public ChargedItem(String configKey, int itemId, Provider provider) {
        super(configKey, itemId, provider);
        reloadCharges();
    }

    @Override
    public boolean inInventoryOrEquipment() {
        return super.inInventoryOrEquipment();
    }

    @Override
    public int getCharges(int itemId) {
        for (TriggerItem triggerItem : items) {
            if (triggerItem.itemId == itemId && triggerItem.fixedCharges.isPresent()) {
                return triggerItem.fixedCharges.get();
            }
        }

        return getChargesFromConfig();
    }

    @Override
    public int getTotalCharges() {
        int totalFixedCharges = 0;
        int equipmentFixedCharges = 0;
        boolean fixedItemsFound = false;

        for (TriggerItem triggerItem : items) {
            if (triggerItem.fixedCharges.isPresent()) {
                int inventoryItemQuantity = provider.store.getInventoryItemQuantity(triggerItem.itemId);
                int equipmentItemQuantity = provider.store.getEquipmentItemQuantity(triggerItem.itemId);

                if ((inventoryItemQuantity > 0 || equipmentItemQuantity > 0) && (triggerItem.fixedCharges.get() == ChargeId.UNLIMITED)) {
                    return ChargeId.UNLIMITED;
                }

                totalFixedCharges += inventoryItemQuantity * triggerItem.fixedCharges.get();
                equipmentFixedCharges += equipmentItemQuantity * triggerItem.fixedCharges.get();
                fixedItemsFound = true;
            }
        }

        try {
            if (getChargesFromConfig() == ChargeId.UNKNOWN ) {
                if (fixedItemsFound) {
                    return equipmentFixedCharges > 0 ?
                            equipmentFixedCharges :
                            totalFixedCharges;
                } else {
                    return ChargeId.UNKNOWN;
                }
            }
        } catch (Exception ignored) {}

        return getCharges(itemId);
    }

    public void setCharges(int charges) {
        // Minimum of 0 charges.
        if (charges != ChargeId.UNKNOWN && charges != ChargeId.UNLIMITED) {
            charges = Math.max(0, charges);
        }

        // Maximum charges check.
        if (getMaxCharges().isPresent()) {
            charges = Math.min(charges, getMaxCharges().get());
        }

        this.charges = charges;
    }

    public void decreaseCharges(int charges) {
        setCharges(this.getChargesFromConfig() - charges);
    }

    /**
     * Decrease charges by the expected use of one action that has a useChance out of
     * chanceOutOf chance to use a charge. See ChargedItemBase#owe.
     */
    public void decreaseChargesExpected(int useChance, int chanceOutOf) {
        int charges = oweItem(itemId, useChance, chanceOutOf);
        if (charges > 0) {
            decreaseCharges(charges);
        }
    }

    public void increaseCharges(int charges) {
        setCharges(this.getChargesFromConfig() + charges);
    }

    protected int getChargesFromConfig() {
        return charges;
    }

    @Override
    public void reloadConfiguration(String key) {
        if (configKey.equals(key)) {
            reloadCharges();
        }
    }

    @Override
    public void saveConfiguration() {
        saveCharges();
    }

    public void reloadCharges() {
        Optional<String> charges = Optional.ofNullable(provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, configKey));

        if (!charges.isPresent()) {
            this.charges = ChargeId.UNKNOWN;
            return;
        }

        try {
            this.charges = Integer.parseInt(charges.get());
        } catch (Exception ignored) {
            this.charges = ChargeId.UNKNOWN;
        }
    }

    public void saveCharges() {
        provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, configKey, charges);
    }
}


