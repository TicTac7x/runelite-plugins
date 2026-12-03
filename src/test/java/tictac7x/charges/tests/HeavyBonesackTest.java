package tictac7x.charges.tests;

import net.runelite.api.ChatMessageType;
import net.runelite.api.Player;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;
import tictac7x.charges.TicTac7xChargesImprovedConfig;
import tictac7x.charges.events.CustomChatMessage;
import tictac7x.charges.events.CustomItemContainerChanged;
import tictac7x.charges.events.CustomMenuOptionClicked;
import tictac7x.charges.item.storage.StorageItem;
import tictac7x.charges.items.utils.U_HeavyBonesack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Chat messages follow the screenshots of issue 671 and messages logged in game.
 */
public class HeavyBonesackTest extends BaseTest {
    @Test
    public void checkSingleMessageWithMultipleTypes() {
        U_HeavyBonesack bonesack = bonesack();

        chat("Your bonesack currently contains: 11 x Dragon bones 3 x Babydragon bones 2 x Bones");

        assertEquals(11, bonesack.storage.getStorage().count(ItemID.DRAGON_BONES));
        assertEquals(3, bonesack.storage.getStorage().count(ItemID.BABYDRAGON_BONES));
        assertEquals(2, bonesack.storage.getStorage().count(ItemID.BONES));
        assertEquals(16, bonesack.getTotalCharges());
    }

    @Test
    public void cutOffCheckKeepsBonesTheGameDidNotList() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.WOLF_BONES, 1);
        bonesack.storage.put(ItemID.BONES, 1);
        bonesack.storage.put(ItemID.BONES_BURNT, 1);

        chat("Your bonesack currently contains: 1 x Dragon bones 1 x Wyvern bones 5 x Strykewyrm bones "
            + "10 x Wyrm bones 2 x Wyrmling bones 1 x Jogre bones 2 x Big bones 2 x Bat bones 1 x W");

        assertEquals(1, bonesack.storage.getStorage().count(ItemID.WOLF_BONES));
        assertEquals(1, bonesack.storage.getStorage().count(ItemID.BONES));
        assertEquals(1, bonesack.storage.getStorage().count(ItemID.BONES_BURNT));
        assertEquals(27, bonesack.getTotalCharges());
        assertFalse(bonesack.getTooltip().contains("not listed"));

        chat("Your bonesack currently contains: 1 x Bones 1 x Burnt bones");

        assertEquals(2, bonesack.getTotalCharges());
    }

    @Test
    public void cutOffCheckWarnsWhenNothingStandsInForTheLostBones() {
        U_HeavyBonesack bonesack = bonesack();

        chat("Your bonesack currently contains: 1 x Dragon bones 1 x Wyvern bones 5 x Strykewyrm bones "
            + "10 x Wyrm bones 2 x Wyrmling bones 1 x Jogre bones 2 x Big bones 2 x Bat bones 1 x W");

        assertTrue(bonesack.getTooltip().endsWith("Some bones not listed by game"));

        chat("Your bonesack currently contains: 1 x Bones 1 x Burnt bones");

        assertFalse(bonesack.getTooltip().contains("not listed"));
    }

    @Test
    public void tooltipListsEachType() {
        U_HeavyBonesack bonesack = bonesack();

        chat("Your bonesack currently contains: 11 x Dragon bones 3 x Big bones");

        String tooltip = bonesack.getTooltip();
        assertEquals(2, tooltip.split("</br>").length);
        assertTrue(tooltip.contains(">11</col>"));
        assertTrue(tooltip.contains(">3</col>"));
    }

    @Test
    public void tooltipFollowsGameCheckOrder() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.BAT_BONES, 3);
        bonesack.storage.put(ItemID.BIG_BONES, 1);

        chat("Your bonesack currently contains: 5 x Strykewyrm bones 10 x Wyrm bones 4 x Wyrmling bones "
            + "1 x Big bones 2 x Bat bones");

        List<String> quantities = new ArrayList<>();
        Matcher matcher = Pattern.compile(">(\\d+)</col>").matcher(bonesack.getTooltip());
        while (matcher.find()) {
            quantities.add(matcher.group(1));
        }

        assertEquals(List.of("5", "10", "4", "1", "2"), quantities);
    }

    @Test
    public void tooltipOrdersTiedBonesLikeTheGame() {
        U_HeavyBonesack bonesack = bonesack();

        chat("Your bonesack currently contains: 1 x Burnt bones 2 x Bones 3 x Wolf bones");

        String tooltip = bonesack.getTooltip();
        assertTrue(tooltip.indexOf(">3</col>") < tooltip.indexOf(">2</col>"));
        assertTrue(tooltip.indexOf(">2</col>") < tooltip.indexOf(">1</col>"));
    }

    @Test
    public void tooltipOrdersHigherExperienceTiesLikeTheGame() {
        U_HeavyBonesack bonesack = bonesack();

        chat("Your bonesack currently contains: 1 x Big bones 2 x Jogre bones 3 x Wyvern bones 4 x Dragon bones");

        String tooltip = bonesack.getTooltip();
        assertTrue(tooltip.indexOf(">4</col>") < tooltip.indexOf(">3</col>"));
        assertTrue(tooltip.indexOf(">3</col>") < tooltip.indexOf(">2</col>"));
        assertTrue(tooltip.indexOf(">2</col>") < tooltip.indexOf(">1</col>"));
    }

    @Test
    public void emptyMessages() {
        U_HeavyBonesack bonesack = bonesack();

        bonesack.storage.put(ItemID.DRAGON_BONES, 2);
        chat("You remove 2 sets of bones from your bonesack. The bonesack is now empty.");
        assertEquals(0, bonesack.getTotalCharges());

        bonesack.storage.put(ItemID.DRAGON_BONES, 2);
        chat("Your bonesack is currently empty.");
        assertEquals(0, bonesack.getTotalCharges());
    }

    @Test
    public void cutRightAfterALineBreakKeepsUnlistedBones() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.BONES_BURNT, 1);

        chat("Your bonesack currently contains: 1 x Drake bones 1 x Dragon bones 1 x Wyrm bones 1 x Wyrmling bones "
            + "1 x Jogre bones 1 x Big bones 1 x Bat bones 1 x Wolf bones 1 x Bones ");

        assertEquals(1, bonesack.storage.getStorage().count(ItemID.BONES_BURNT));
        assertEquals(10, bonesack.getTotalCharges());
    }

    @Test
    public void cutInsideALineBreakKeepsTheListedCount() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.BONES, 5);

        chat("Your bonesack currently contains: 1 x Dragon bones 1 x Bones<br");

        assertEquals(1, bonesack.storage.getStorage().count(ItemID.BONES));
    }

    @Test
    public void warnsWhenNoTrackedBoneMatchesTheUnfinishedEntry() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.BONES_BURNT, 1);

        chat("Your bonesack currently contains: 1 x Dragon bones 1 x Wo");

        assertTrue(bonesack.getTooltip().contains("not listed"));
    }

    @Test
    public void emptyingContainersAtTheBankClearsTheNote() {
        U_HeavyBonesack bonesack = bonesack();
        chat("Your bonesack currently contains: 1 x Dragon bones 1 x W");

        chat("You empty all of your containers into the bank.");
        bonesack.storage.put(ItemID.BONES, 1);

        assertFalse(bonesack.getTooltip().contains("not listed"));
    }

    @Test
    public void fillAndUseBonesOnBonesack() {
        U_HeavyBonesack bonesack = bonesack();
        inventory(ItemID.DRAGON_BONES, ItemID.DRAGON_BONES, ItemID.BIG_BONES);

        click("Fill", "Heavy bonesack (open)", -1);
        inventory(ItemID.BIG_BONES);
        click("Use", "Big bones -> Heavy bonesack (open)", -1);
        inventory();

        assertEquals(2, bonesack.storage.getStorage().count(ItemID.DRAGON_BONES));
        assertEquals(1, bonesack.storage.getStorage().count(ItemID.BIG_BONES));
    }

    @Test
    public void partialEmptyIsAppliedOnceAndSaved() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.DRAGON_BONES, 3);

        click("Empty", "", 131076);
        inventory(ItemID.DRAGON_BONES, ItemID.DRAGON_BONES);
        bank();
        bank(ItemID.DRAGON_BONES, ItemID.DRAGON_BONES);

        assertEquals(1, bonesack.storage.getStorage().count(ItemID.DRAGON_BONES));
        bonesack.storage.loadStorage();
        assertEquals(1, bonesack.getTotalCharges());
    }

    @Test
    public void emptyingAnotherItemLeavesTheBonesack() {
        U_HeavyBonesack bonesack = bonesack();
        bonesack.storage.put(ItemID.DRAGON_BONES, 3);

        click("Empty", "Log basket", -1);
        inventory(ItemID.DRAGON_BONES);

        assertEquals(3, bonesack.getTotalCharges());
    }

    @Test
    public void pickingUpBonesWhileOpen() {
        U_HeavyBonesack bonesack = bonesack();
        inventory(ItemID.HEAVY_BONESACK_OPEN);
        WorldPoint location = new WorldPoint(3000, 3000, 0);
        Player player = mock(Player.class);
        Tile tile = mock(Tile.class);
        TileItem item = mock(TileItem.class);
        when(client.getLocalPlayer()).thenReturn(player);
        when(player.getWorldLocation()).thenReturn(location);
        when(tile.getWorldLocation()).thenReturn(location);
        when(item.getId()).thenReturn(ItemID.DRAGON_BONES);
        when(item.getQuantity()).thenReturn(1);

        click("Take", "unsupported", -1);
        store.onItemDespawned(new ItemDespawned(tile, item));

        assertEquals(1, bonesack.storage.getStorage().count(ItemID.DRAGON_BONES));
    }

    private U_HeavyBonesack bonesack() {
        Map<String, String> saved = new HashMap<>();
        lenient().doAnswer(invocation -> saved.put(invocation.getArgument(1), invocation.getArgument(2)))
            .when(configManager).setConfiguration(eq(TicTac7xChargesImprovedConfig.group), anyString(), anyString());
        lenient().when(configManager.getConfiguration(eq(TicTac7xChargesImprovedConfig.group), anyString()))
            .thenAnswer(invocation -> saved.get(invocation.<String>getArgument(1)));

        U_HeavyBonesack bonesack = new U_HeavyBonesack(provider);
        setupInventoryItem(bonesack);
        return bonesack;
    }

    private void chat(String message) {
        store.onChatMessage(new CustomChatMessage(ChatMessageType.GAMEMESSAGE, message));
    }

    private void click(String option, String target, int eventId) {
        store.onMenuOptionClicked(new CustomMenuOptionClicked(eventId, target, option, -1, "", -1, -1));
    }

    private void inventory(int... itemIds) {
        container(InventoryID.INV, itemIds);
    }

    private void bank(int... itemIds) {
        container(InventoryID.BANK, itemIds);
    }

    private void container(int containerId, int... itemIds) {
        List<StorageItem> contents = new ArrayList<>();
        contents.add(new StorageItem(ItemID.HEAVY_BONESACK, 1));
        for (int itemId : itemIds) {
            contents.add(new StorageItem(itemId, 1));
        }

        store.onItemContainerChanged(new CustomItemContainerChanged(containerId, contents));
    }
}
