# Item Charges Improved v0.6.18

Show charges of various items that are in inventory or equipped

## Plugin messages

Other plugins can request current item charges by posting a `PluginMessage` with namespace `tictac7x-charges` and name `charges`. The mutable data map must contain `itemIds`, either an `int[]` or a `Collection<Integer>`.

The response adds two entries to the same data map:

* `charges`: a map of item ID to charge count. Unknown or untracked items return `-1`; unlimited items return `-2`.
* `storage`: a map of storage item ID to its contained item IDs and quantities. Only requested items with storage have an entry.

```java
Map<String, Object> data = new HashMap<>();
data.put("itemIds", new int[]{ItemID.TOXIC_BLOWPIPE_LOADED});

eventBus.post(new PluginMessage("tictac7x-charges", "charges", data));

Map<Integer, Integer> charges = (Map<Integer, Integer>) data.get("charges");
Map<Integer, Map<Integer, Integer>> storage = (Map<Integer, Map<Integer, Integer>>) data.get("storage");
```

See [PluginMessageProvider](src/main/java/tictac7x/charges/PluginMessageProvider.java) for the implementation.

## Missing items

If some item is missing, and you would like to see it added, create an issue here in github.

If you find any dialogs or chat messages that don't seem to affect the charges of the items that are in this list, let me know.

## Implemented items

### Armor sets
* Barrows gear
* Crystal armor

### Helms
* Circlet of water
* Kandarin headgear
* Serpentine helm
  * Magma helm
  * Tanzanite helm

### Boots
* Fremennik sea boots

### Capes
* Ardougle cloak
* Coffin
* Forestry basket
* Forestry kit
* Log basket
* Magic cape

### Foods
* Baskets
* Sacks

### Jewelery
* Abyssal bracelet
* Alchemists amulet
* Amulet of blood fury
* Amulet of chemistry
* Amulet of glory
* Binding necklace
* Bracelet of clay
* Bracelet of slaughter
* Burning amulet
* Camulet
* Castle wars bracelet
* Celestial ring
* Combat bracelet
* Cowbell amulet
* Desert amulet
* Digsite pendant
* Dodgy necklace
* Efaritay's aid
* Escape crystal
* Expeditious bracelet
* Explorer's ring
* Flamtaer bracelet
* Games necklace
* Giantsoul amulet
* Inoculation bracelet
* Necklace of passage
* Pendant of Ates
* Phoenix necklace
* Ring of dueling
* Ring of endurance
* Ring of forging
* Ring of pursuit
* Ring of recoil
* Ring of returning
* Ring of shadows
* Ring of suffering
* Ring of the elements
* Ring of wealth
* Sailors' amulet
* Skills necklace
* Slayer ring
* Xeric's talisman

### Legs
* Morytania legs 3/4

### Potions
* All

### Shields
* Chronicle
* Crystal shield
* Dragonfire shield / ward
* Falador shield
* Ghommal's hilt
* Kharedst's memoirs / Book of the dead
* Tome of Earth
* Tome of Fire
* Tome of Water

### Utilities
* Ash sanctifier
* Blood essence
* Bonecrusher
* Bottomless compost bucket
* Bottomless milk bucket
* Chugging barrel
* Coal bag
* Colossal Pouch
* Crystal saw
* Fish barrel
* Fungicide spray
* Fur pouches
* Gem bag
* Gem pouch
* Gem sack
* Gem satchel
* Gem tote
* Gricoller's can
* Herb sack
* Huntsman's kit
* Imp in a box
* Jar generator
* Master scroll book
* Meat pouches
* Ogre bellows
* Plank sack
* Reagent pouch
* Royal seed pod
* Seed box
* Silklined herbsack
* Soul bearer
* Strange old lockpick
* Tackle box
* Teleport crystal
* Watering can
* Waterskins

### Weapons
* Abyssal tentacle
* Arclight
* Blazing blowpipe
* Bow of faerdhinen
* Bryophyta's staff
* Camphor blowpipe
* Craw's bow
* Crystal bow
* Crystal halberd
* Enchanted lyre
* Eye of Ayak
* Iban's staff
* Infernal axe
* Ironwood blowpipe
* Pharaoh's sceptre
* Rosewood blowpipe
* Sanguinesti staff
* Scythe of Vitur
* Skull sceptre
* Slayer staff (e)
* Trident of the Seas / Swamp
* Tumeken's shadow
* Venator bow
  * Echo venator bow
* Warped sceptre
* Webweaver bow
* Western banner

