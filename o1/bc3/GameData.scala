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
    val dwarvenStout    = Item("dwarven stout", "A dusty bottle of strong dwarven ale. Grants an extra action on the turn it's used.", Some(useStout))
    val smokePellet     = Item("smoke pellet", "A crude goblin smoke bomb. +2 AC against the next attack and advantage on the next DEX save.", Some(useSmokePellet))
    val slagPlate       = Item("slag plate", "A still-warm chunk of the golem's plating. Strap it on for +2 AC for a round.", Some(useSlagPlate))

    private def useHealthPotion(c: combat.Character): String =
        val amount =  c.applyHp(combat.D4.roll + combat.D4.roll + 2)
        s"${c.does("drink", "drinks")} the potion, restoring ${amount} HP"

    private def useGreaterHealthPotion(c: combat.Character): String =
        val amount = c.applyHp(combat.D4.roll + combat.D4.roll + 4)
        s"${c.does("drink", "drinks")} the potion, restoring ${amount} HP"

    private def useStout(c: combat.Character): String =
        c.currActions += 1
        s"${c.does("drink", "drinks")} the stout. +1 action this turn!"

    private def useSmokePellet(c: combat.Character): String =
        c.evasiveAcReady = true
        c.evasiveSaveReady = true
        s"${c.does("vanish", "vanishes")} into a cloud of smoke. +2 AC against the next attack."

    private def useSlagPlate(c: combat.Character): String =
        c.addEffect(combat.Fortified())
        s"${c.does("strap", "straps")} on the slag plate. +2 AC for a round."





object NPCs:
    import combat.{Character, CharacterClass as CC, Armor, Weapons, Abilities, Stats}

    /**
      * Backstory: Garn was among the dwarves tasked with protecting the Citadel's most sacred chambers.
      * He failed to defend them when the fortress fell, and now sees the opportunity to accompany you as a chance at redemption.
      */
    def garn: NPC = NPC("Garn", "An old but sturdy-looking dwarf, with a thick grey beard braided and bound with small iron rings. His face is weathered, bearing deep wrinkles and a long scar running across his left cheek. " +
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
        ))

    // Barracks
    def imp = NPC("Imp",
        "A spindly red-skinned imp, cackling as it picks through the belongings of the dead.",
        Character("Imp", CC.Wizard, Armor.None(10), Weapons.dagger, Scripts.basicEnemyAi, true, Abilities.wizard),
        Vector(
            DialogueSet(Vector(
                "The imp slightly lifts its head from the coin purse it was rifling through, flashing a row of needle-sharp teeth.",
                "Imp: Ooh, fresh pockets! Hold still, let's see what shiny things you brought me!"
            ))
        ),
        Vector(Items.dwarvenStout))

    def goblin = NPC("Goblin",
        "A scrawny goblin raider wearing a dwarven helmet three sizes too big.",
        Character("Goblin", CC.Rogue, Armor.Light(11), Weapons.shortsword, Scripts.basicEnemyAi, true, Abilities.rogue),
        Vector(
            DialogueSet(Vector(
                "The goblin shoves the oversized helmet back from its eyes, squinting at you.",
                "Goblin: You got rations on you? Drop the pack and get lost before I poke holes in you!"
            ))
        ))


    // Foundry
    def slagGolem = NPC("Slag Golem",
        "A hulking mass of cooled slag and scrap iron, its joints still glowing orange.",
        Character("Slag Golem", CC.Fighter, Armor.Heavy(16), Weapons.slagFists, Scripts.basicEnemyAi, true, Abilities.fighter),
        Vector(),
        Vector(Items.slagPlate))

    def emberSprite = NPC("Ember Sprite",
        "A flickering wisp of living flame drifting out of a furnace mouth.",
        Character("Ember Sprite", CC.Wizard, Armor.None(10), Weapons.emberTouch, Scripts.basicEnemyAi, true, Abilities.wizard))


    // Rune Chamber
    def hollowRuneKeeper = NPC("Hollow Rune-Keeper",
        "A dwarf in rune-etched armor much like Garn's, eyes burning a sickly violet.",
        Character("Hollow Rune-Keeper", CC.Cleric, Armor.Medium(13), Weapons.mace, Scripts.basicEnemyAi, true, Abilities.cleric),
        Vector(),
        Vector(Items.smokePellet))

    def runeWisp = NPC("Rune Wisp",
        "A knot of crackling rune-light that peeled itself off the walls.",
        Character("Rune Wisp", CC.Rogue, Armor.None(11), Weapons.arcaneLash, Scripts.basicEnemyAi, true, Abilities.rogue))


    /**
      * Workaround to allow custom stats for main boss
      */
    private def boosted(c: Character, stats: Stats): Character =
        c.stats = stats
        c.hp = c.maxHp
        c

    // Warden's Sanctum
    def ironWarden = NPC("Iron Warden", "An ancient dwarven construct, built to guard the Core and still powered by it.",
        boosted(
            Character("Iron Warden", CC.Fighter, Armor.Heavy(16), Weapons.wardenHalberd, Scripts.basicEnemyAi, true, Abilities.fighter),
            Stats(16, 10, 16, 8, 12, 10)),
            Vector(
                DialogueSet(Vector(
                    "The warden looks at you with an imposing presence.",
                    "It won't let you take the core."
                ))
            )
        )


class World:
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

    entrance.setNeighbor("gate", Path(hallway, "Before going through the door, you see enemies aproaching...", Scripts.doorCombatTrigger))
    hallway.setNeighbors(Vector(
        "sturdy door"      -> Path(barracks, "Sturdy door is locked!", () => Scripts.keyOpenCond(Items.sturdyKey)),
        "small door left"  -> Path(keyRoom),
        "small door right" -> Path(companionRoom),
        "gate"             -> Path(entrance)
    ))

    keyRoom      .setNeighbor("small door", Path(hallway))
    companionRoom.setNeighbor("small door", Path(hallway))

    barracks.setNeighbors(Vector(
        "heavy metal door" -> Path(foundry, "Before going through the door, you see enemies aproaching...", Scripts.doorCombatTrigger),
        "old door"         -> Path(runeChamber, "Before going through the door, you see enemies aproaching...", Scripts.doorCombatTrigger),
        "sturdy door"      -> Path(hallway, "Sturdy door is locked!", () => Scripts.keyOpenCond(Items.sturdyKey))
    ))

    foundry.setNeighbors(Vector(
        "carved door"      -> Path(hallOfAncestors, "Before going through the door, you see enemies aproaching...", Scripts.doorCombatTrigger),
        "heavy metal door" -> Path(barracks),
    ))

    runeChamber.setNeighbors(Vector(
        "carved door"    -> Path(hallOfAncestors, "Before going through the door, you see enemies aproaching...", Scripts.doorCombatTrigger),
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
        val ctx = ContextProvider.get
        ctx.player.location.removeNpc(NPCs.garn.name)
        ctx.party.garnData = Some(NPCs.garn.characterData)
        ctx.roundEvents += Event("Garn joined your party\n\nYou can inspect your party by using the command: party")
        ctx.world.companionRoom.description = MiscContent.companionRoomDesc2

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


    def basicEnemyAi(ctx: combat.TurnContext): String =
        val healingChance = 0.5
        val abilityChance = 0.3

        def validTargets(a: combat.Ability): Seq[combat.Character] =
            ((ctx.allies :+ ctx.self) ++ ctx.enemies).filter(c => c.isAlive && a.isTargetValid(ctx.self, c))

        def useOn(a: combat.Ability, targets: Seq[combat.Character]): String =
            if a.hitsAllTargets then a.use(ctx.self, targets)
            else a.use(ctx.self, Seq(targets(Random.nextInt(targets.size))))

        // Tries abilities in random order and returns the first one that was actually used
        def firstOf(abilities: Seq[combat.Ability], attempt: combat.Ability => Option[String]): Option[String] =
            Random.shuffle(abilities)
                .iterator
                .flatMap(attempt)
                .nextOption()

        // First tries healing
        val healReport =
            if Random.nextDouble() < healingChance then
                val lowHp = (ctx.allies :+ ctx.self).filter(c => c.isAlive && c.hp <= c.maxHp / 2)
                firstOf(
                    ctx.self.availableAbilities.filter(_.isHealing),
                    a => Random.shuffle(lowHp).find(a.isTargetValid(ctx.self, _)).map(t => a.use(ctx.self, Seq(t))))
            else None

        // Sometimes tries offensive abilities
        def tryAbility(a: combat.Ability): Option[String] =
            val targets = validTargets(a)
            Option.when(targets.nonEmpty)(useOn(a, targets))

        def abilityStep(bonus: Boolean): Option[String] =
            if Random.nextDouble() < abilityChance then
                firstOf(ctx.self.availableAbilities.filter(a => !a.isHealing && a.usesBonusAction == bonus), tryAbility)
            else None

        val bonusReport  = abilityStep(bonus = true)
        val actionReport = abilityStep(bonus = false)

        // Last uses a basic weapon attack if it's still possible
        val livingEnemies = ctx.enemies.filter(_.isAlive)
        val attackReport =
            if ctx.self.canUseWeaponAttack && livingEnemies.nonEmpty then
                Some(ctx.self.weaponAttack(livingEnemies(Random.nextInt(livingEnemies.size))))
            else None

        Seq(healReport, bonusReport, actionReport, attackReport).flatten.mkString("\n")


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
            "The heavy core just barely fits into your bag. You will finally be able to use the armor you found months ago!\n\nGame Completed"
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
