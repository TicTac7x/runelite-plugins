
package tictac7x.charges.item.listeners;

import net.runelite.api.*;
import net.runelite.api.events.*;
import tictac7x.charges.TicTac7xChargesImprovedPlugin;
import tictac7x.charges.item.*;
import tictac7x.charges.item.triggers.*;
import tictac7x.charges.store.*;

import java.util.*;

public class ListenerOnMenuOpened extends ListenerBase {
    public ListenerOnMenuOpened(Provider provider) {
        super(provider);
    }

    public void trigger(MenuOpened menuOpened, ChargedItemBase chargedItem) {
        for (TriggerBase triggerBase : chargedItem.triggers) {
            if (!isValidTrigger(chargedItem, triggerBase, menuOpened)) continue;
            OnMenuOpened trigger = (OnMenuOpened) triggerBase;
            boolean triggerUsed = false;

            if (trigger.menuConsumer.isPresent()) {
                triggerUsed = true;
                trigger.menuConsumer.get().accept(menuOpened);
            }

            if (trigger.moveSubMenuEntries) {
                triggerUsed = true;
                moveSubMenuEntries(menuOpened, trigger);
            }

            if (trigger.optionOrder.isPresent()) {
                triggerUsed = true;
                orderOptions(trigger.optionOrder.get());
            }

            if (super.trigger(trigger, chargedItem)) {
                triggerUsed = true;
            }

            if (triggerUsed) return;
        }
    }

    private void moveSubMenuEntries(MenuOpened menuOpened, OnMenuOpened trigger) {
        Menu menu = provider.client.getMenu();

        for (MenuEntry parent : menuOpened.getMenuEntries()) {
            Menu submenu = parent.getSubMenu();

            if (submenu == null) continue;

            int insertIndex = menu.getMenuEntries().length - 1;

            for (MenuEntry source : submenu.getMenuEntries()) {
                String option = trigger.renameOptions
                        .map(options -> options.getOrDefault(source.getOption(), source.getOption()))
                        .orElse(source.getOption());

                boolean alreadyExists = Arrays.stream(menu.getMenuEntries())
                        .anyMatch(entry -> entry != parent && entry.getOption().equals(option));

                if (alreadyExists) continue;

                MenuEntry target = menu.createMenuEntry(insertIndex++);

                target.setOption(option);
                target.setTarget(parent.getTarget());
                target.setIdentifier(source.getIdentifier());
                target.setType(source.getType());
                target.setParam0(source.getParam0());
                target.setParam1(source.getParam1());
                target.setItemId(source.getItemId());
                target.setWorldViewId(source.getWorldViewId());
                target.setForceLeftClick(source.isForceLeftClick());
                target.setDeprioritized(source.isDeprioritized());
                target.onClick(source.onClick());
            }

            parent.deleteSubMenu();
            menu.removeMenuEntry(parent);
        }

        menuOpened.setMenuEntries(menu.getMenuEntries());
    }

    private void orderOptions(List<String> options) {
        Menu menu = provider.client.getMenu();
        MenuEntry[] entries = menu.getMenuEntries();

        Arrays.sort(entries, Comparator.comparingInt((MenuEntry entry) -> {
            int index = options.indexOf(entry.getOption());
            return index == -1 ? Integer.MAX_VALUE : index;
        }).reversed());

        menu.setMenuEntries(entries);
    }

    public boolean isValidTrigger(ChargedItemBase chargedItem, TriggerBase triggerBase, MenuOpened menuOpened) {
        if (!(triggerBase instanceof OnMenuOpened)) return false;

        // Item check.
        boolean itemCheck = false;
        String itemName = null;

        for (MenuEntry menuEntry : menuOpened.getMenuEntries()) {
            if (menuEntry.getItemId() == chargedItem.itemId) {
                itemCheck = true;
                break;
            }

            if (menuEntry.getItemId() == -1) {
                if (itemName == null) {
                    itemName = provider.itemManager.getItemComposition(chargedItem.itemId).getName();
                }

                if (TicTac7xChargesImprovedPlugin.getCleanText(menuEntry.getTarget()).equals(itemName)) {
                    itemCheck = true;
                    break;
                }
            }
        }

        if (!itemCheck) return false;

        return super.isValidTrigger(triggerBase, chargedItem);
    }
}
