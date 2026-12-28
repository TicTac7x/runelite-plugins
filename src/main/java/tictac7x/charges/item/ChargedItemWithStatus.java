package tictac7x.charges.item;

import tictac7x.charges.*;
import tictac7x.charges.store.*;

import java.awt.*;

public class ChargedItemWithStatus extends ChargedItem {
    private TicTac7xChargesImprovedConfig.ItemActivity status;

    public ChargedItemWithStatus(String configKey, int itemId, Provider provider) {
        super(configKey, itemId, provider);
        reloadActivity();
    }

    public boolean isDeactivated() {
        return status == TicTac7xChargesImprovedConfig.ItemActivity.DEACTIVATED;
    }

    public boolean isActivated() {
        return status == TicTac7xChargesImprovedConfig.ItemActivity.ACTIVATED;
    }

    public String getConfigStatusKey() {
        return configKey + "_status";
    }

    public void deactivate() {
        setActivity(TicTac7xChargesImprovedConfig.ItemActivity.DEACTIVATED);
    }

    public void activate() {
        setActivity(TicTac7xChargesImprovedConfig.ItemActivity.ACTIVATED);
    }

    private void setActivity(TicTac7xChargesImprovedConfig.ItemActivity status) {
        this.status = status;
    }

    private void reloadActivity() {
        String status = provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, getConfigStatusKey());

        if (TicTac7xChargesImprovedConfig.ItemActivity.DEACTIVATED.toString().equals(status)) {
            this.status = TicTac7xChargesImprovedConfig.ItemActivity.DEACTIVATED;
        } else if (TicTac7xChargesImprovedConfig.ItemActivity.ACTIVATED.toString().equals(status)) {
            this.status = TicTac7xChargesImprovedConfig.ItemActivity.ACTIVATED;
        } else {
            this.status = null;
        }
    }

    @Override
    public void reloadConfiguration(String key) {
        super.reloadConfiguration(key);

        if (getConfigStatusKey().equals(key)) {
            reloadActivity();
        }
    }

    @Override
    public void saveConfiguration() {
        super.saveConfiguration();

        if (status == null) {
            provider.configManager.unsetConfiguration(TicTac7xChargesImprovedConfig.group, getConfigStatusKey());
        } else {
            provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, getConfigStatusKey(), status);
        }
    }

    @Override
    public boolean inInventoryOrEquipment() {
        return super.inInventoryOrEquipment();
    }

    @Override
    public Color getTextColor(int itemId) {
        Color defaultColor = super.getTextColor(itemId);

        if (provider.config.getColorUnknown().equals(defaultColor)) {
            return provider.config.getColorUnknown();
        }

        if (provider.config.getColorEmpty().equals(defaultColor) || isDeactivated()) {
            return provider.config.getColorEmpty();
        }

        if (isActivated()) {
            return provider.config.getColorActivated();
        }

        return defaultColor;
    }

    @Override
    public Color getTotalTextColor() {
        Color defaultColor = super.getTotalTextColor();

        if (provider.config.getColorUnknown().equals(defaultColor)) {
            return provider.config.getColorUnknown();
        }

        if (provider.config.getColorEmpty().equals(defaultColor) || isDeactivated()) {
            return provider.config.getColorEmpty();
        }

        if (isActivated()) {
            return provider.config.getColorActivated();
        }

        return defaultColor;
    }
}
