package tictac7x.charges.item.triggers;

import net.runelite.api.events.*;

import java.util.*;
import java.util.function.*;

public class OnMenuOpened extends TriggerBase {
    public Optional<Consumer<MenuOpened>> menuConsumer = Optional.empty();
    public boolean moveSubMenuEntries;
    public Optional<Map<String, String>> renameOptions = Optional.empty();
    public Optional<List<String>> optionOrder = Optional.empty();

    public OnMenuOpened menuConsumer(Consumer<MenuOpened> menuConsumer) {
        this.menuConsumer = Optional.of(menuConsumer);
        return this;
    }

    public OnMenuOpened moveSubMenuEntries() {
        this.moveSubMenuEntries = true;
        return this;
    }

    public OnMenuOpened renameOption(String option, String newOption) {
        if (renameOptions.isEmpty()) {
            renameOptions = Optional.of(new HashMap<>());
        }

        renameOptions.get().put(option, newOption);
        return this;
    }

    public OnMenuOpened orderOptions(String... options) {
        this.optionOrder = Optional.of(Arrays.asList(options));
        return this;
    }
}