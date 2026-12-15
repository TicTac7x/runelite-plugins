package tictac7x.charges.item;

import com.google.gson.*;
import net.runelite.client.ui.*;
import net.runelite.client.util.*;
import tictac7x.charges.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;
import tictac7x.charges.store.ids.*;

import javax.annotation.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public abstract class ChargedItemBase {
    public Provider provider;

    String configKey;
    public int itemId;

    public TriggerItem[] items = new TriggerItem[]{};
    public List<TriggerBase> triggers = new ArrayList<>();



    public boolean inInventory = false;
    public boolean inEquipment = false;

    // Estimated charges.
    // Some items use their charges randomly (ammo saved by Ava's device, a chance to not use a
    // scale). Instead of rolling dice, the expected use is accumulated per key and a whole unit
    // is consumed once a full one is owed. From then on the charges are an estimate until the
    // item is synced with the game again (markExact). Persisted so a client restart does not
    // drop the partial use.
    private final Map<Integer, Integer> owed = new HashMap<>();
    // false while the charges are an estimate, i.e. expected use has been applied since the last sync with the game.
    private boolean exact;
    private boolean estimateAnnounced = false;

    public ChargedItemBase(
        String configKey,
        int itemId,
        Provider provider
    ) {
        this.provider = provider;

        this.itemId = itemId;
        this.configKey = configKey;
        Optional<String> exactConfig = Optional.ofNullable(provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, configKey + TicTac7xChargesImprovedConfig._exact));
        this.exact = exactConfig.isEmpty() || Boolean.parseBoolean(exactConfig.get());
        loadOwed();
    }

    /**
     * Accumulate the expected use of one action that has a useChance out of chanceOutOf chance
     * to use the item (2 out of 3 attacks use a scale, 20 out of 100 shots lose a dart with an
     * assembler) and return how many whole units are owed now. Marks the charges as an estimate.
     */
    protected int owe(int itemId, int useChance, int chanceOutOf) {
        if (useChance <= 0) return 0;

        int total = owed.getOrDefault(itemId, 0) + useChance;
        owed.put(itemId, total % chanceOutOf);
        saveOwed();
        setExact(false);

        return total / chanceOutOf;
    }

    public boolean owes(int itemId) {
        return owed.containsKey(itemId);
    }

    /**
     * Drop the partially owed use of one item, for example when the game says it ran out,
     * without claiming the charges are exact.
     */
    protected void resetOwed(int itemId) {
        if (owed.remove(itemId) != null) {
            saveOwed();
        }
    }

    /**
     * The charges are known to match the game, for example after a Check message.
     */
    public void markExact() {
        if (!owed.isEmpty()) {
            owed.clear();
            saveOwed();
        }
        setExact(true);
    }

    private void loadOwed() {
        owed.clear();
        // Nothing can be owed while the charges are exact.
        if (exact) return;

        try {
            String json = provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, configKey + TicTac7xChargesImprovedConfig._owed);
            if (json == null) return;

            for (Map.Entry<String, JsonElement> entry : new JsonParser().parse(json).getAsJsonObject().entrySet()) {
                int value = entry.getValue().getAsInt();
                if (value > 0) {
                    owed.put(Integer.parseInt(entry.getKey()), value);
                }
            }
        } catch (Exception ignored) {
            owed.clear();
        }
    }

    private void saveOwed() {
        String key = configKey + TicTac7xChargesImprovedConfig._owed;

        if (owed.isEmpty()) {
            provider.configManager.unsetConfiguration(TicTac7xChargesImprovedConfig.group, key);
            return;
        }

        JsonObject json = new JsonObject();
        for (Map.Entry<Integer, Integer> entry : owed.entrySet()) {
            json.addProperty(String.valueOf(entry.getKey()), entry.getValue());
        }
        provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, key, provider.gson.toJson(json));
    }

    private void setExact(boolean value) {
        if (exact == value) return;

        exact = value;
        provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, configKey + TicTac7xChargesImprovedConfig._exact, String.valueOf(value));
    }

    public boolean isEstimate() {
        return !exact;
    }

    protected String markEstimate(String charges) {
        return isEstimate() && provider.config.showEstimateMarker() && getTotalCharges() > 0
            ? "~" + charges
            : charges;
    }

    /**
     * Once per session, when the item is in the inventory or equipment with estimated charges.
     */
    public void announceEstimate() {
        if (estimateAnnounced || !isEstimate() || getTotalCharges() <= 0 || !provider.config.showEstimateReminder()) return;

        estimateAnnounced = true;
        TicTac7xChargesImprovedPlugin.sendChatMessage(provider.chatMessageManager, "<colHIGHLIGHT>[Item Charges Improved] " + getItemName() + " charges are an estimate since they were last synced with the game. Check the item to sync them.");
    }

    public abstract int getCharges(int itemId);

    public abstract int getTotalCharges();

    public String getChargesString(int itemId) {
        return markEstimate(TicTac7xChargesImprovedPlugin.getChargesMinified(getCharges(itemId)));
    }

    public String getLongChargesString(int itemId) {
        int charges = getCharges(itemId);

        // Unlimited.
        if (charges == ChargeId.UNLIMITED) return TicTac7xChargesImprovedPlugin.INFINITE_SYMBOL;

        // Unknown.
        if (charges == ChargeId.UNKNOWN) return "?";

        return String.valueOf(charges);
    }

    public String getTotalChargesString() {
        return markEstimate(TicTac7xChargesImprovedPlugin.getChargesMinified(getTotalCharges()));
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getInfoboxName() {
        return configKey;
    }

    public boolean inInventory() {
        return inInventory;
    }

    public boolean inEquipment() {
        return inEquipment;
    }

    public boolean inInventoryOrEquipment() {
        return inInventory() || inEquipment();
    }

    public String getTooltip() {
        return getItemName() + (needsToBeEquipped() && !inEquipment() ? " (needs to be equipped)" : "") + ": " + ColorUtil.wrapWithColorTag(getLongChargesString(itemId), JagexColors.MENU_TARGET);
    }

    @Nonnull
    private TriggerItem getCurrentItem() {
        for (TriggerItem triggerItem : items) {
            if (triggerItem.itemId == itemId) {
                return triggerItem;
            }
        }

        return null;
    }

    public String getItemName() {
        return provider.itemManager.getItemComposition(itemId).getName();
    }

    public boolean needsToBeEquipped() {
        return getCurrentItem().needsToBeEquipped.isPresent();
    }

    public Optional<Integer> getMaxCharges() {
        for (TriggerItem item : items) {
            if (item.itemId == itemId && item.maxCharges.isPresent()) {
                return item.maxCharges;
            }
        }

        return Optional.empty();
    }

    private Color getColorForCharges(int charges) {
        if (charges == ChargeId.UNKNOWN) {
            return provider.config.getColorUnknown();
        }

        if (charges == 0) {
            return provider.config.getColorEmpty();
        }

        if (needsToBeEquipped() && inEquipment()) {
            return provider.config.getColorActivated();
        }

        if (needsToBeEquipped() && !inEquipment()) {
            return provider.config.getColorEmpty();
        }

        return provider.config.getColorDefault();
    }

    public Color getTotalTextColor() {
        return getColorForCharges(getTotalCharges());
    }

    public Color getTextColor(int itemId) {
        return getColorForCharges(getCharges(itemId));
    }
}
