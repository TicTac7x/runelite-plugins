package tictac7x.charges.item;

import tictac7x.charges.*;
import tictac7x.charges.store.*;

import java.awt.*;

public class ChargedItemWithStatus extends ChargedItem {
    private TicTac7xChargesImprovedConfig.ItemStatus status = TicTac7xChargesImprovedConfig.ItemStatus.DEACTIVATED;

    public ChargedItemWithStatus(String configKey, int itemId, Provider provider) {
        super(configKey, itemId, provider);
        reloadStatus();
    }

    public boolean isDeactivated() {
        return status == TicTac7xChargesImprovedConfig.ItemStatus.DEACTIVATED;
    }

    public boolean isActivated() {
        return status == TicTac7xChargesImprovedConfig.ItemStatus.ACTIVATED;
    }

    public String getConfigStatusKey() {
        return configKey + "_status";
    }

    public void deactivate() {
        setStatus(TicTac7xChargesImprovedConfig.ItemStatus.DEACTIVATED);
    }

    public void activate() {
        setStatus(TicTac7xChargesImprovedConfig.ItemStatus.ACTIVATED);
    }

    private void setStatus(TicTac7xChargesImprovedConfig.ItemStatus status) {
        this.status = status;
    }

    private void reloadStatus() {
        String status = provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, getConfigStatusKey());

        this.status = TicTac7xChargesImprovedConfig.ItemStatus.ACTIVATED.toString().equals(status)
            ? TicTac7xChargesImprovedConfig.ItemStatus.ACTIVATED
            : TicTac7xChargesImprovedConfig.ItemStatus.DEACTIVATED;
    }

    @Override
    public void reloadConfiguration(String key) {
        super.reloadConfiguration(key);

        if (getConfigStatusKey().equals(key)) {
            reloadStatus();
        }
    }

    @Override
    public void saveConfiguration() {
        super.saveConfiguration();
        provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, getConfigStatusKey(), status);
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
