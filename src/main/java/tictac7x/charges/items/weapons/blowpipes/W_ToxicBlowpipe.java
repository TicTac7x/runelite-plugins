package tictac7x.charges.items.weapons.blowpipes;

import net.runelite.api.Player;
import net.runelite.api.gameval.*;
import net.runelite.api.widgets.*;
import tictac7x.charges.*;
import tictac7x.charges.item.*;
import tictac7x.charges.item.storage.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

import java.awt.*;
import java.util.*;
import java.util.List;

public class W_ToxicBlowpipe extends ChargedItemWithStorage {
    private static final int ATTACK_ANIMATION = 5061;

    // Animation seen on the previous game tick, to detect the attack animation restarting.
    private int lastAnimation = -1;
    private int lastAnimationFrame = -1;

    public W_ToxicBlowpipe(Provider provider) {
        this(provider, TicTac7xChargesImprovedConfig.toxic_blowpipe, ItemID.TOXIC_BLOWPIPE_LOADED, new TriggerItem[]{
            new TriggerItem(ItemID.TOXIC_BLOWPIPE),
            new TriggerItem(ItemID.TOXIC_BLOWPIPE_LOADED),
        });
    }
    public W_ToxicBlowpipe(Provider provider, String configKey, int itemId, TriggerItem[] items) {
        super(configKey, itemId, provider);

        this.items = items;

        this.storage.storableItems(
            new StorableItem(ItemID.SNAKEBOSS_SCALE),
            new StorableItem(ItemID.BRONZE_DART).checkName("Bronze dart"),
            new StorableItem(ItemID.IRON_DART).checkName("Iron dart"),
            new StorableItem(ItemID.STEEL_DART).checkName("Steel dart"),
            new StorableItem(ItemID.MITHRIL_DART).checkName("Mithril dart"),
            new StorableItem(ItemID.ADAMANT_DART).checkName("Adamant dart"),
            new StorableItem(ItemID.RUNE_DART).checkName("Rune dart"),
            new StorableItem(ItemID.AMETHYST_DART).checkName("Amethyst dart"),
            new StorableItem(ItemID.DRAGON_DART).checkName("Dragon dart")
        );

        this.triggers.addAll(List.of(
            // Check without darts.
            new OnChatMessage("Darts: None\\. Scales: (?<scales>.+) \\(.*\\).").matcherConsumer(m -> {
                StorageItem scales = new StorageItem(ItemID.SNAKEBOSS_SCALE, TicTac7xChargesImprovedPlugin.getNumberFromCommaString(m.group("scales")));
                storage.clearAndPut(scales);
                markExact();
            }),

            // Check with darts. The game prints this same line on its own whenever darts or
            // scales are loaded, so loading needs no extra tracking.
            new OnChatMessage("Darts: (?<dartstype>.+) x (?<dartsamount>.+)\\. Scales: (?<scales>.+) \\(.*\\).").matcherConsumer(m -> {
                storage.clearAndPut(ItemID.SNAKEBOSS_SCALE, TicTac7xChargesImprovedPlugin.getNumberFromCommaString(m.group("scales")));

                Optional<StorageItem> darts = getStorageItemFromName(m.group("dartstype"), TicTac7xChargesImprovedPlugin.getNumberFromCommaString(m.group("dartsamount")));
                if (darts.isPresent()) {
                    storage.put(darts);
                }
                markExact();
            }).onItemClick(),

            // Ran out of scales: "Your Toxic blowpipe is out of charges!"
            new OnChatMessage("Your .*blowpipe is out of charges!").consumer(() -> {
                storage.remove(ItemID.SNAKEBOSS_SCALE);
                resetOwed();
            }),

            // Ran out of darts: "Your blowpipe has run out of darts." The game is authoritative here, so sync the estimate to it.
            new OnChatMessage("Your blowpipe has run out of (?<what>scales and darts|scales|darts)\\.").matcherConsumer(m -> {
                if (m.group("what").contains("scales")) {
                    storage.remove(ItemID.SNAKEBOSS_SCALE);
                }
                if (m.group("what").contains("darts")) {
                    removeAllDarts();
                }
                if (storage.isEmpty()) {
                    markExact();
                } else {
                    resetOwed();
                }
            }),

            // Unload (empty only darts)
            new OnMenuOptionClicked("Unload").onItemClick().runConsumerOnNextGameTick(() -> {
                storage.clearAndPut(storage.getStorage().getItem(ItemID.SNAKEBOSS_SCALE));
                resetOwed();
            }),

            // Uncharge (empty darts and scales)
            new OnScriptPreFired(1651).scriptConsumer((script) -> {
                Optional<Widget> widget = TicTac7xChargesImprovedPlugin.getWidget(provider.client, 584, 5);
                if (
                    widget.isPresent() && Arrays.stream(items).anyMatch(item -> item.itemId == widget.get().getItemId()) &&
                    script.arguments.length >= 5 &&
                    script.arguments[4].toString().equals("Yes")
                ) {
                    provider.store.addConsumerToNextTickQueue(() -> {
                        storage.clear();
                        markExact();
                    });
                }
            }),

            // Attack. AnimationChanged is not fired when the same attack animation restarts
            // back to back (rapid, 2 ticks), which skipped most shots in a continuous fight.
            // Sample the animation every tick instead and count each start or restart.
            new OnGameTick().isEquipped().consumer(() -> {
                Player player = provider.client.getLocalPlayer();
                if (player == null) return;

                int animation = player.getAnimation();
                int frame = player.getAnimationFrame();
                boolean attacked = animation == ATTACK_ANIMATION && (lastAnimation != ATTACK_ANIMATION || frame < lastAnimationFrame);

                lastAnimation = animation;
                lastAnimationFrame = frame;

                if (attacked) {
                    onAttack();
                }
            }),

            // Auto-charge.
            new OnChatMessageItemAutoCharged("Toxic blowpipe", "Zulrah's scales", 1, this, ItemID.SNAKEBOSS_SCALE)
        ));
    }

    private void onAttack() {
        // 2/3 chance to use a scale.
        removeExpected(ItemID.SNAKEBOSS_SCALE, 2, 3);

        // Ava's devices save a percentage of darts.
        int dartUseChance = 100 - TicTac7xChargesImprovedPlugin.getRangedAmmoRecoveryRate(provider);
        for (StorageItem item : storage.getStorage().getItems()) {
            if (item.itemId != ItemID.SNAKEBOSS_SCALE) {
                removeExpected(item.itemId, dartUseChance, 100);
            }
        }
    }

    private void removeAllDarts() {
        for (StorageItem item : storage.getStorage().getItems()) {
            if (item.itemId != ItemID.SNAKEBOSS_SCALE) {
                storage.remove(item.itemId);
            }
        }
    }

    private int getScales() {
        return getStorage().count(ItemID.SNAKEBOSS_SCALE);
    }

    private int getDarts() {
        int darts = 0;

        for (StorageItem item : getStorage().getItems()) {
            if (item.itemId != ItemID.SNAKEBOSS_SCALE) {
                darts += item.getQuantity();
            }
        }

        return darts;
    }

    /**
     * A shot needs both a dart and a scale, so the blowpipe has only as many
     * charges as the scarcer of the two. A missing dart or scale entry counts as 0,
     * it must never fall back to the count of whatever is left.
     */
    private int getRemainingCharges() {
        return Math.min(getScales(), getDarts());
    }

    @Override
    public int getCharges(int itemId) {
        return getRemainingCharges();
    }

    @Override
    public int getTotalCharges() {
        return getRemainingCharges();
    }

    @Override
    public Color getTextColor(int itemId) {
        return this.getTotalTextColor();
    }

    @Override
    public Color getTotalTextColor() {
        if (getRemainingCharges() == 0) {
            return provider.config.getColorEmpty();
        }

        return super.getTotalTextColor();
    }
}
