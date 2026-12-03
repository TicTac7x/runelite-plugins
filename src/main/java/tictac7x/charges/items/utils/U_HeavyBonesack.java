package tictac7x.charges.items.utils;

import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.events.CustomMenuOptionClicked;
import tictac7x.charges.item.ChargedItemWithStorage;
import tictac7x.charges.item.storage.StorableItem;
import tictac7x.charges.item.storage.StorageItem;
import tictac7x.charges.item.storage.StorageItems;
import tictac7x.charges.item.triggers.OnChatMessage;
import tictac7x.charges.item.triggers.OnConfigMenuOpened;
import tictac7x.charges.item.triggers.OnItemContainerChanged;
import tictac7x.charges.item.triggers.OnItemPickup;
import tictac7x.charges.item.triggers.OnMenuEntryAdded;
import tictac7x.charges.item.triggers.OnMenuOptionClicked;
import tictac7x.charges.item.triggers.TriggerItem;
import tictac7x.charges.store.Provider;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Heavy bonesack, which holds up to 28 bones of any mix of types. Bones are listed highest Prayer experience first,
 * the order the game uses in its check message.
 */
public class U_HeavyBonesack extends ChargedItemWithStorage {
    private static final Pattern CONTENTS = Pattern.compile("(?<quantity>\\d+) x (?<bone>.+?)(?=,|\\.|\\s+\\d+ x |$)");

    /**
     * The game cuts chat messages off at this length, counted with its line breaks.
     */
    private static final int MESSAGE_LIMIT = 200;

    /**
     * Characters each line break loses when the plugin turns it into a space.
     */
    private static final int LINE_BREAK_LOSS = 3;

    /**
     * A tag the cut left unfinished at the end of a message.
     */
    private static final Pattern UNFINISHED_TAG = Pattern.compile("<[a-z]*$");

    /**
     * The start of the bone name in an entry the cut left unfinished.
     */
    private static final Pattern UNFINISHED_ENTRY = Pattern.compile("\\d+ x (?<bone>.*)$");

    /**
     * Config key suffix remembering that bones are missing, so the note survives a restart.
     */
    private static final String MISSING_BONES = "_missing";

    /**
     * Menu id of the "Empty" entry under "Check", which is clicked without a target.
     */
    private static final int CHECK_SUBMENU_EMPTY = 131076;

    /**
     * Ticks within which the item containers answer a click.
     */
    private static final int CLICK_TICKS = 2;

    /**
     * What the last click on the bonesack will do to the item containers.
     */
    private enum Transfer {
        NONE, FILL, EMPTY
    }

    private Transfer transfer = Transfer.NONE;
    private int transferTick;

    public U_HeavyBonesack(Provider provider) {
        super(TicTac7xChargesImprovedConfig.heavy_bonesack, ItemID.HEAVY_BONESACK, provider);

        this.items = new TriggerItem[]{
            new TriggerItem(ItemID.HEAVY_BONESACK),
            new TriggerItem(ItemID.HEAVY_BONESACK_OPEN),
        };

        storage = storage.setMaximumTotalQuantity(28).storableItems(
            new StorableItem(ItemID.DRAGON_BONES_SUPERIOR).checkName("Superior dragon bones"),
            new StorableItem(ItemID.GIANT_BONES).checkName("Giant bones"),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_OURG).checkName("Ourg bones"),
            new StorableItem(ItemID.DAGANNOTH_KING_BONES).checkName("Dagannoth bones"),
            new StorableItem(ItemID.HYDRA_BONES).checkName("Hydra bones"),
            new StorableItem(ItemID.FROST_DRAGON_BONES).checkName("Frost dragon bones"),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_RAURG).checkName("Raurg bones"),
            new StorableItem(ItemID.LAVA_DRAGON_BONES).checkName("Lava dragon bones"),
            new StorableItem(ItemID.ZOGRE_ANCESTRAL_BONES_FAYG).checkName("Fayrg bones"),
            new StorableItem(ItemID.DRAKE_BONES).checkName("Drake bones"),
            new StorableItem(ItemID.DRAGON_BONES).checkName("Dragon bones"),
            new StorableItem(ItemID.WYVERN_BONES).checkName("Wyvern bones"),
            new StorableItem(ItemID.STRYKEWYRM_BONES).checkName("Strykewyrm bones"),
            new StorableItem(ItemID.WYRM_BONES).checkName("Wyrm bones"),
            new StorableItem(ItemID.BULL_BONES).checkName("Bull bones"),
            new StorableItem(ItemID.BABYDRAGON_BONES).checkName("Babydragon bones"),
            new StorableItem(ItemID.TBWT_BEAST_BONES).checkName("Shaikahan bones"),
            new StorableItem(ItemID.ZOGRE_BONES).checkName("Zogre bones"),
            new StorableItem(ItemID.BABYWYRM_BONES).checkName("Wyrmling bones"),
            new StorableItem(ItemID.MM_NORMAL_GORILLA_MONKEY_BONES).checkName("Gorilla bones"),
            new StorableItem(ItemID.MM_BEARDED_GORILLA_MONKEY_BONES).checkName("Bearded gorilla bones"),
            new StorableItem(ItemID.MM_MEDIUM_NINJA_MONKEY_BONES).checkName("Medium ninja monkey bones"),
            new StorableItem(ItemID.MM_SMALL_NINJA_MONKEY_BONES).checkName("Small ninja monkey bones"),
            new StorableItem(ItemID.TBWT_BURNT_JOGRE_BONES).checkName("Burnt jogre bones"),
            new StorableItem(ItemID.DORGESH_CONSTRUCTION_BONE).checkName("Long bone"),
            new StorableItem(ItemID.DORGESH_CONSTRUCTION_BONE_CURVED).checkName("Curved bone"),
            new StorableItem(ItemID.TBWT_JOGRE_BONES).checkName("Jogre bones"),
            new StorableItem(ItemID.BIG_BONES).checkName("Big bones"),
            new StorableItem(ItemID.BAT_BONES).checkName("Bat bones"),
            new StorableItem(ItemID.MM_NORMAL_MONKEY_BONES).checkName("Monkey bones"),
            new StorableItem(ItemID.MM_SMALL_ZOMBIE_MONKEY_BONES).checkName("Small zombie monkey bones"),
            new StorableItem(ItemID.MM_LARGE_ZOMBIE_MONKEY_BONES).checkName("Large zombie monkey bones"),
            new StorableItem(ItemID.WOLF_BONES).checkName("Wolf bones"),
            new StorableItem(ItemID.BONES).checkName("Bones"),
            new StorableItem(ItemID.BONES_BURNT).checkName("Burnt bones"),
            new StorableItem(ItemID.SHADE_BLEACHED_BONES).checkName("Bleached bones"),
            new StorableItem(ItemID.ALAN_BONES).checkName("Alan's bones")
        );

        this.triggers.addAll(List.of(
            // Empty.
            new OnChatMessage("bonesack is (currently|now) empty").matcherConsumer(m -> emptied()),
            new OnChatMessage("You empty all of your containers into the bank.").matcherConsumer(m -> emptied()),

            // Check.
            new OnChatMessage("Your bonesack currently contains:").stringConsumer(this::check),

            // Fill, use bones on the bonesack, or empty.
            new OnMenuOptionClicked("Fill", "Use", "Empty").menuOptionConsumer(this::rememberClick),
            new OnItemContainerChanged(InventoryID.INV).onInventoryDifference(difference -> transfer(difference, true)),
            new OnItemContainerChanged(InventoryID.BANK).onBankDifference(difference -> transfer(difference, false)),

            // Pick up bones while open.
            new OnItemPickup(storage.getStorableItems()).isByOne().requiredItem(ItemID.HEAVY_BONESACK_OPEN).pickUpToStorage(),

            // Hide destroy option.
            new OnMenuEntryAdded("Destroy").hide(),

            // Config menu.
            new OnConfigMenuOpened(provider, getConfigKey())
        ));
    }

    @Override
    public String getTooltip() {
        String tooltip = super.getTooltip();

        if (!isMissingBones() || storage.isEmpty()) {
            return tooltip;
        }

        return tooltip + "</br>Some bones not listed by game";
    }

    private void emptied() {
        storage.clear();
        setMissingBones(false);
    }

    private void rememberClick(CustomMenuOptionClicked click) {
        boolean isOnBonesack = click.target.contains("bonesack");
        transfer = Transfer.NONE;

        if (click.option.equals("Fill") && isOnBonesack) {
            transfer = Transfer.FILL;
        } else if (click.option.equals("Use") && click.target.contains(" -> ") && isOnBonesack) {
            transfer = Transfer.FILL;
        } else if (click.option.equals("Empty") && (isOnBonesack || click.target.isEmpty() && click.eventId == CHECK_SUBMENU_EMPTY)) {
            transfer = Transfer.EMPTY;
        }

        transferTick = provider.client.getTickCount();
    }

    /**
     * Applies an item container change to the bonesack. Each click is applied to one change only, so a later deposit
     * cannot count the same bones twice.
     */
    private void transfer(StorageItems difference, boolean isInventory) {
        if (transfer == Transfer.NONE || provider.client.getTickCount() - transferTick > CLICK_TICKS) {
            return;
        }

        boolean isApplied = false;

        for (StorageItem item : difference.getItems()) {
            if (getPosition(item.itemId) == -1) {
                continue;
            }

            if (transfer == Transfer.FILL && isInventory && item.getQuantity() < 0) {
                storage.add(item.itemId, -item.getQuantity());
                isApplied = true;
            } else if (transfer == Transfer.EMPTY && item.getQuantity() > 0 && storage.hasItem(item.itemId)) {
                storage.remove(item.itemId, item.getQuantity());
                isApplied = true;
            }
        }

        if (isApplied) {
            transfer = Transfer.NONE;
        }

        if (storage.isEmpty()) {
            setMissingBones(false);
        }
    }

    /**
     * Replaces the contents with the listed bones. When the game cut the list off, bones that come after the last
     * listed one keep their tracked quantity, because the game lists bones in the order of the storable items.
     */
    private void check(String message) {
        String text = UNFINISHED_TAG.matcher(message).replaceFirst("");
        List<StorageItem> listed = new ArrayList<>();
        Matcher matcher = CONTENTS.matcher(text);
        int lineBreaks = 0;
        int parsedUpTo = 0;

        while (matcher.find()) {
            lineBreaks++;
            Optional<StorageItem> bone = getBone(matcher.group("bone").trim(), Integer.parseInt(matcher.group("quantity")));
            if (bone.isPresent()) {
                listed.add(bone.get());
                parsedUpTo = matcher.end();
            }
        }

        String unparsed = text.substring(parsedUpTo).trim();
        boolean isAtLimit = message.length() + lineBreaks * LINE_BREAK_LOSS >= MESSAGE_LIMIT;
        boolean isListCutOff = isAtLimit || !text.equals(message) || message.endsWith(" ") || !unparsed.isEmpty();

        List<StorageItem> unlisted = new ArrayList<>();
        if (isListCutOff && !listed.isEmpty()) {
            int lastListed = getPosition(listed.get(listed.size() - 1).itemId);
            for (StorageItem tracked : getStorage().getItems()) {
                if (tracked.getQuantity() > 0 && getPosition(tracked.itemId) > lastListed) {
                    unlisted.add(tracked);
                }
            }
        }

        Matcher unfinished = UNFINISHED_ENTRY.matcher(unparsed);
        String unfinishedName = unfinished.find() ? unfinished.group("bone") : "";
        setMissingBones(isListCutOff && (unlisted.isEmpty() || !isAnyNamed(unlisted, unfinishedName)));

        storage.clear();
        listed.forEach(storage::put);
        unlisted.forEach(storage::put);
    }

    private boolean isAnyNamed(List<StorageItem> bones, String nameStart) {
        for (StorageItem bone : bones) {
            String name = storage.getStorableItems()[getPosition(bone.itemId)].checkName.map(names -> names[0]).orElse("");
            if (name.toLowerCase().startsWith(nameStart.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    private boolean isMissingBones() {
        return "true".equals(provider.configManager.getConfiguration(TicTac7xChargesImprovedConfig.group, getConfigKey() + MISSING_BONES));
    }

    private void setMissingBones(boolean isMissing) {
        provider.configManager.setConfiguration(TicTac7xChargesImprovedConfig.group, getConfigKey() + MISSING_BONES, String.valueOf(isMissing));
    }

    private int getPosition(int itemId) {
        StorableItem[] bones = storage.getStorableItems();

        for (int position = 0; position < bones.length; position++) {
            if (bones[position].itemId == itemId) {
                return position;
            }
        }

        return -1;
    }

    /**
     * Matches the whole name, because many bone names contain other bone names.
     */
    private Optional<StorageItem> getBone(String name, int quantity) {
        for (StorableItem bone : storage.getStorableItems()) {
            if (bone.checkName.isPresent() && bone.checkName.get()[0].equalsIgnoreCase(name)) {
                return Optional.of(new StorageItem(bone.itemId, quantity));
            }
        }

        return Optional.empty();
    }
}
