package o1.bc3

import scala.util.Random


/**
  * This file has the basic content/data of the game
  */


object Items:
    val adamantineCore  = Item("adamantine core", "A rare power source for ancient constructs or legendary armor.")
    val sturdyKey       = Item("key", "Seems useful...")
    val bookOfKnowledge = Item("book of knowledge", MiscContent.bookOfKnowledgeContent)
    val healthPotion    = Item("potion of healing", "When consumed, restores 2d4 + 2 HP", Some(useHealthPotion))
    val healthPotion2   = Item("potion of greater healing", "When consumed, restores 4d4 + 4 HP", Some(useGreaterHealthPotion))


    private def useHealthPotion(character: combat.Character): String =
        val amount =  character.applyHp(2 * combat.D4.roll + 2)
        s"${character.name} healed ${amount}HP"

    private def useGreaterHealthPotion(character: combat.Character): String =
        val amount = character.applyHp(4 * combat.D4.roll + 4)
        s"${character.name} healed ${amount}HP"


object NPCs:
    import combat.{Character, CharacterClass as CC, Armor, Weapons, Abilities, Stats}

    /**
      * Backstory: Garn was among the dwarves tasked with protecting the Citadel's most sacred chambers.
      * He failed to defend them when the fortress fell, and now sees the opportunity to accompany you as a chance at redemption.
      */
    val garn: NPC = NPC("Garn", "An old but sturdy-looking dwarf, with a thick grey beard braided and bound with small iron rings. His face is weathered, bearing deep wrinkles and a long scar running across his left cheek. " +
        "He wears a suit of darkened dwarven armor, engraved with intricate runes that emit a faint blue glow. " +
        "Eyes hold the weariness of someone who has witnessed great loss.",
        Character("Garn", CC.Cleric, Armor.Medium(14), Weapons.mace, Scripts.garnCombatTakeTurn, false, Abilities.cleric),
        Vector(
            DialogueSet(Vector(
                "Garn: Hold! Another living soul? I thought I was the last one left in this cursed place.",
                "You: Who are you?",
                "Garn: Garn. I was a Rune-Keeper of this fortress, entrusted with guarding its most sacred chambers. Though, judging by what happened here, I cannot say I did a particularly good job.",
                "You: What happened to this place?",
                "Garn: We got attacked. The halls were overrun, and our garrison fell one by one. I was ordered to protect the inner chambers, but I failed. I have been hiding here ever since.",
                "You: I'm looking for the Adamantine Core.",
                "Garn: The Core? Then you intend to venture into the heart of this fortress? You have either remarkable courage or very little sense.",
                "You: I could use some help getting there.",
                "Garn: Perhaps... Perhaps this is my chance to set things right. I know these halls, and my runes can mend wounds as well as protect against harm. You won't have to face whatever lurks below alone.",
                "Garn: Very well. I shall accompany you and get revenge. This time, I will not abandon my post.",
            ), Scripts.garnJoinsYou)
        ));

    private def enemy(name: String, desc: String, c: Character) = NPC(name, desc, c)

    // Barracks
    def imp = enemy("Imp",
        "A spindly red-skinned imp, cackling as it picks through the belongings of the dead.",
        Character("Imp", CC.Wizard, Armor.None(10), Weapons.dagger, Scripts.smallEnemyAi, true, Abilities.wizard))
    def goblin = enemy("Goblin",
        "A scrawny goblin raider wearing a dwarven helmet three sizes too big.",
        Character("Goblin", CC.Rogue, Armor.Light(11), Weapons.shortsword, Scripts.smallEnemyAi, true, Abilities.rogue))

    // Foundry
    def slagGolem = enemy("Slag Golem",
        "A hulking mass of cooled slag and scrap iron, its joints still glowing orange.",
        Character("Slag Golem", CC.Fighter, Armor.Heavy(16), Weapons.slagFists, Scripts.smallEnemyAi, true, Abilities.fighter))
    def emberSprite = enemy("Ember Sprite",
        "A flickering wisp of living flame drifting out of a furnace mouth.",
        Character("Ember Sprite", CC.Wizard, Armor.None(10), Weapons.emberTouch, Scripts.smallEnemyAi, true, Abilities.wizard))

    // Rune Chamber
    def hollowRuneKeeper = enemy("Hollow Rune-Keeper",
        "A dwarf in rune-etched armor much like Garn's, eyes burning a sickly violet.",
        Character("Hollow Rune-Keeper", CC.Cleric, Armor.Medium(14), Weapons.mace, Scripts.smallEnemyAi, true, Abilities.cleric))
    def runeWisp = enemy("Rune Wisp",
        "A knot of crackling rune-light that peeled itself off the walls.",
        Character("Rune Wisp", CC.Rogue, Armor.None(11), Weapons.arcaneLash, Scripts.smallEnemyAi, true, Abilities.rogue))

    /**
      * Workaround to allow custom stats for main boss
      */
    private def boosted(c: Character, stats: Stats): Character =
        c.stats = stats
        c.hp = c.maxHp
        c

    // Warden's Sanctum
    def ironWarden = enemy("Iron Warden", "An ancient dwarven construct, built to guard the Core and still powered by it.",
        boosted(
            Character("Iron Warden", CC.Fighter, Armor.Heavy(16), Weapons.wardenHalberd, Scripts.smallEnemyAi, true, Abilities.fighter),
            Stats(16, 10, 16, 8, 12, 10)))


object Rooms:
    val entrance = Area(
        "The Iron Threshold (entrance)",
        "A massive stone entry hall carved directly into the mountain. Rusted iron supports line the walls, and the remains of an enormous dwarven gate stand partially open. The air is cold and still, with the distant sound of dripping water.")

    val hallway = Area(
        "The Sentinel's Passage (hallway)",
        "A long, narrow corridor connecting the outer fortress to its inner sections. Old banners hang torn from the walls, and empty guard posts suggest that this passage was once heavily defended. The silence is occasionally interrupted by distant metallic noises.")

    val keyRoom = Area(
        "The Abandoned Watchpost (room)",
        "A small former guard station branching off from the main corridor. Its stone walls are covered in faded military markings, and broken furniture is scattered across the floor. It appears to have been abandoned in a hurry.")

    val companionRoom = Area(
        "The Last Watch (room)",
        "A small dwarven guardroom branching off the main passage, once used by the fortress's sentries during their shifts. Its thick stone walls have kept it relatively intact, though deep claw marks and signs of a desperate struggle remain. The room is unusually quiet, and a lone survivor has taken shelter here, seemingly having spent quite some time avoiding whatever now roams the fortress.")

    // Basic encounter
    val barracks = Area(
        "The Barracks",
        "A large communal sleeping chamber where dwarven soldiers once rested between shifts. Rows of stone beds and rusted weapon racks remain, while the room itself shows signs of a violent struggle.")

    // Harder encounter left
    val foundry = Area(
        "The Foundry",
        "An enormous industrial chamber containing the remains of the Citadel's metalworking operations. Large furnaces dominate the room, their interiors still glowing faintly with residual heat. The walls are blackened by centuries of smoke.",
        "But what is that...")

    // Harder encounter right
    val runeChamber = Area(
        "The Rune Chamber",
        "A secluded chamber covered in intricate dwarven runes. Strange markings cover the floor and walls, and a faint magical hum resonates throughout the room. Whatever purpose this chamber once served, it was clearly important.",
        "You have a bad feeling about this room...")

    // Breather room
    val hallOfAncestors = Area(
        "The Hall of Ancestors",
        "A spacious gathering hall adorned with enormous stone carvings depicting dwarven kings, warriors, and craftsmen. Inscriptions along the walls tell fragments of the Citadel's history, including its construction and the importance of the Adamantine Core. Unlike the rest of the fortress, this room feels relatively undisturbed.",
        "You should take a breather.")

    // Boss room
    val scanctum = Area(
        "The Warden's Sanctum",
        "A vast circular chamber deep within the mountain. Massive pillars support the ceiling, and elaborate dwarven engravings cover the surrounding walls. At the far end stands an imposing structure built to protect something of immense importance. The atmosphere is oppressive, and the room feels unmistakably like the fortress's final line of defence.")

    // Win room
    val vault = Area(
        "The Adamantine Vault",
        "A secluded chamber hidden behind the Warden's Sanctum. At its centre lies the legendary Adamantine Core, surrounded by an ancient dwarven mechanism. Its metallic surface reflects a faint, unnatural light, illuminating the otherwise dark chamber.")


    /**
      * Paths between rooms
      */

    entrance.setNeighbor("gate", Path(hallway, "You see enemies aproaching...", Scripts.doorCombatTrigger))
    hallway.setNeighbors(Vector(
        "sturdy door"      -> Path(barracks, "Sturdy door is locked!", () => Scripts.keyOpenCond(Items.sturdyKey)),
        "small door left"  -> Path(keyRoom),
        "small door right" -> Path(companionRoom),
        "gate"             -> Path(entrance)
    ))

    keyRoom      .setNeighbor("small door", Path(hallway))
    companionRoom.setNeighbor("small door", Path(hallway))

    barracks.setNeighbors(Vector(
        "heavy metal door" -> Path(foundry, "You see enemies aproaching...", Scripts.doorCombatTrigger),
        "old door"         -> Path(runeChamber, "You see enemies aproaching...", Scripts.doorCombatTrigger),
        "sturdy door"      -> Path(hallway, "Sturdy door is locked!", () => Scripts.keyOpenCond(Items.sturdyKey))
    ))

    foundry.setNeighbors(Vector(
        "carved door"      -> Path(hallOfAncestors, "You see enemies aproaching...", Scripts.doorCombatTrigger),
        "heavy metal door" -> Path(barracks),
    ))

    runeChamber.setNeighbors(Vector(
        "carved door"    -> Path(hallOfAncestors, "You see enemies aproaching...", Scripts.doorCombatTrigger),
        "old door"       -> Path(barracks),
    ))

    hallOfAncestors.setNeighbors(Vector(
        "dark passage"      -> Path(scanctum),
        "carved door left"  -> Path(foundry),
        "carved door right" -> Path(runeChamber),
    ))

    scanctum.setNeighbors(Vector(
        "vault door"   -> Path(vault, "An Iron Warden attacks you", Scripts.doorCombatTrigger),
        "dark passage" -> Path(hallOfAncestors),
    ))

    vault.setNeighbor("vault door", Path(scanctum))


    /**
      * Items in rooms
      */

    hallway        .addItem(Items.bookOfKnowledge)
    keyRoom        .addItem(Items.sturdyKey)
    keyRoom        .addItem(Items.healthPotion)
    vault          .addItem(Items.adamantineCore)
    hallOfAncestors.addItem(Items.healthPotion2)

    /**
      *  Callbacks etc. in rooms
      */

    // For testing
    //entrance.addNpc(NPCs.goblin)
    //entrance.addNpc(NPCs.easyEnemy2)

    companionRoom.onEnter.register(Scripts.companionRoomOnEnter)
    companionRoom.addNpc(NPCs.garn)

    barracks.onEnter.register(Scripts.enterBarracksWithEnemies)
    barracks.onEnter.register(Scripts.barracksEnterWithoutGarn)

    barracks.addNpc(NPCs.imp)
    barracks.addNpc(NPCs.goblin)

    foundry.addNpc(NPCs.slagGolem)
    foundry.addNpc(NPCs.emberSprite)

    runeChamber.addNpc(NPCs.hollowRuneKeeper)
    runeChamber.addNpc(NPCs.runeWisp)

    scanctum.addNpc(NPCs.ironWarden)


/**
  * Small callback functions that behave like scripts
  */
object Scripts:
    def keyOpenCond(key: Item): Boolean =
        if ContextProvider.get.player.has(key.name) then
            ContextProvider.get.roundEvents += Event(s"Door opened with ${key.name}")
            true
        else false

    def companionRoomOnEnter(): Boolean =
        ContextProvider.get.roundEvents += Event("Is that a friendly face? Might want to ask for directions...")
        true // Only show this hint once

    def garnJoinsYou() =
        ContextProvider.get.player.location.removeNpc(NPCs.garn.name)
        ContextProvider.get.party.garnData = Some(NPCs.garn.characterData)
        ContextProvider.get.roundEvents += Event("Garn joined your party\n\nYou can inspect your party by using the command: party")
        Rooms.companionRoom.description = MiscContent.companionRoomDesc2

    def enterBarracksWithEnemies(): Boolean =
        if ContextProvider.get.player.location.hostileCombatNpcs.nonEmpty then
            ContextProvider.get.roundEvents += Event("You hear a faint growl, there seems to be something here...")
            false
        else
            true

    def barracksEnterWithoutGarn(): Boolean =
        // We want to make sure the player goes to get the companion first, or it'll be difficult
        if ContextProvider.get.party.garnData.isEmpty then
            ContextProvider.get.roundEvents += Event("This place seems dangerous. Probably should check the hallway area fully before continuing...")
            false
        else
            true

    /**
      * Trigger combat if trying to walk through a marked door with hostile npcs in current room
      */
    def doorCombatTrigger(): Boolean =
        val hostiles = ContextProvider.get.player.location.hostileCombatNpcs
        if hostiles.nonEmpty then
            ContextProvider.get.combatState.encounter = Some(combat.Encounter(ContextProvider.get.party.asVector ++ hostiles))
            ContextProvider.get.state = ContextProvider.get.combatState
            false
        else true

    def garnCombatTakeTurn(combatCtx: combat.TurnContext): String =
        ContextProvider.get.player.startCombatTurn(combatCtx)

    def smallEnemyAi(combatCtx: combat.TurnContext): String =
        val target = combatCtx.enemies(Random.nextInt(combatCtx.enemies.size))
        combatCtx.self.weaponAttack(target)


/**
  * Random shi
  */
object MiscContent:
    val title = "Baldur's Cave 3"

    def welcomeMessage =
        "For starting players:\n" +
        "This game can have quite a few commands, so any time you need help, just type in a random key (or simply press enter) and you'll see the available commands.\n\n" +
        "In commands, \"[something]\" represents a context sensitive parameter.\n" +
        "Like this:        go [path] => go small door\n\n" +
        "Try pressing enter..."

    def enterDungeonMessage =
        "You have entered the Iron Citadel. A heavy, rusted dwarven fortress built deep inside a mountain peak.\n" +
        "There is a valuable Adamantine Core hiding somewhere, and you would like to have it.\n\n" +
        "You can always see available commands by just pressing enter or typing something random."

    def goodbyeMessage(won: Boolean) =
        if won then
            "The heavy core just barely fits into your bag. You will finally be able to use the armor you found months ago! But first, you have to get out of here..."
        else
            "Stuck here for eternity?"

    val bookOfKnowledgeContent =
        "The book reads:\n" +
        "    Wisdom for those who venture beneath the mountain.\n" +
        "    1. The depths are unforgiving to those who wander blindly. Many brave warriors have met their end through a lack of patience.\n" +
        "    2. A keen eye is worth more than a sharp blade. Take note of your surroundings, even the smallest detail may reveal something of importance.\n" +
        "    3. Make use of what you carry, a carefully chosen tool can accomplish what brute force cannot.\n" +
        "    Remember, delver: the mountain yields its secrets to those who know where to look."

    val companionRoomDesc2 =
        "A small dwarven guardroom branching off the main passage, once used by the fortress's sentries during their shifts. Its thick stone walls have kept it relatively intact, though deep claw marks and signs of a desperate struggle remain. The room is unusually quiet, no wonder Garn took shelter here."
