package o1.bc3.combat

object Explanations:
    val fighter = "Fighters rely primarily on Strength to deal physical damage. They are durable warriors who excel in close combat and can withstand significant punishment. A good choice for players who prefer straightforward combat and survivability."
    val wizard  = "Wizards use Intelligence to cast powerful spells. They can deal substantial magical damage and manipulate the battlefield, but are generally fragile and rely on their abilities to stay out of danger. A good choice for players who enjoy powerful magic and tactical decisions."
    val rogue   = "Rogues rely primarily on Dexterity to attack with precision and avoid danger. They specialize in quick attacks, exploiting enemy weaknesses, and evading incoming damage. A good choice for players who prefer agility and opportunistic combat."

    val str = "STR (Strength):\nPrimary offensive stat for Fighters. Scales heavy melee weapon damage (swords, axes) and powers combat maneuvers like shoving or grappling enemies."
    var dex = "DEX (Dexterity):\nPrimary offensive stat for Rogues. Scales ranged and finesse weapon damage, increases turn order priority (Initiative), and boosts dodge capability (Armor Class for Light/Medium armor)."
    var con = "CON (Constitution):\nVital for all classes. Increases total Health Points (HP) and helps Wizards and Clerics pass Concentration checks to retain active spells when taking damage."
    var int = "INT (Intelligence):\nPrimary spellcasting stat for Wizards. Directly raises spell attack accuracy and increases the difficulty for enemies attempting to resist Arcane spell DCs."
    var wis = "WIS (Wisdom):\nPrimary spellcasting stat for Clerics. Dictates Divine spell accuracy and save DCs, while providing key defense against crowd-control effects (like enemy fear or charm spells)."
    var cha = "CHA (Charisma):\nUtility defense stat for all classes. Powers resistance against spatial/displacement spells (Banishment, Plane Shift) and enables mid-combat social actions like intimidating enemies into fleeing."

    var allStats = Vector("str" -> str, "dex" -> dex, "con" -> con, "int" -> int, "wis" -> wis, "cha" -> cha)


/**
  * Factory functions to initialize a default instnce of a specific class
  */
object DefaultCharacters:
    def cleric(c: CharacterClass)  = new Character("You", c, Armor.Medium(14), Weapons.mace,      placeholderTakeTurnProc, false, Abilities.cleric)
    def fighter(c: CharacterClass) = new Character("You", c, Armor.Heavy(17),  Weapons.longsword, placeholderTakeTurnProc, false, Abilities.fighter)
    def wizard(c: CharacterClass)  = new Character("You", c, Armor.None(10),   Weapons.dagger,    placeholderTakeTurnProc, false, Abilities.wizard)
    def rogue(c: CharacterClass)   = new Character("You", c, Armor.Light(12),  Weapons.rapier,    placeholderTakeTurnProc, false, Abilities.rogue)


object Weapons:
    // Player weapons, descriptions are more informative
    val mace          = Weapon("Mace",             "Damage: 1d6 + Strength modifier",                () => D6.roll,  _.strMod)
    val longsword     = Weapon("Longsword",        "Damage: 1d8 + Strength modifier",                () => D8.roll,  _.strMod)
    val dagger        = Weapon("Dagger",           "Damage: 1d4 + Dexterity modifier",               () => D4.roll,  _.dexMod)
    val rapier        = Weapon("Rapier",           "Damage: 1d8 + Dexterity modifier",               () => D8.roll,  _.dexMod)

    // Enemy weapons
    val shortsword    = Weapon("Rusty shortsword", "A notched goblin blade. 1d6 + DEX",              () => D6.roll,  _.dexMod)
    val slagFists     = Weapon("Slag fists",       "Molten-cored fists of scrap iron. 1d8 + STR",    () => D8.roll,  _.strMod)
    val emberTouch    = Weapon("Ember touch",      "A searing touch of living flame. 1d6 + DEX",     () => D6.roll,  _.dexMod)
    val arcaneLash    = Weapon("Arcane lash",      "A whip of crackling rune-light. 1d6 + DEX",      () => D6.roll,  _.dexMod)
    val wardenHalberd = Weapon("Warden's halberd", "A massive adamantine-edged halberd. 1d10 + STR", () => D10.roll, _.strMod)


/**
  * Factory functions for creating new instances of abilities.
  * Abilities hold state so they all need to be unique new instances
  */
object Abilities:
    def healingRune   = HealingRune()
    def runicBinding  = RunicBinding()
    def sacredFlame   = SacredFlame()

    def powerStrike   = PowerStrike()
    def shieldBash    = ShieldBash()
    def secondWind    = SecondWind()

    def arcaneBolt    = ArcaneBolt()
    def frostBind     = FrostBind()
    def fireburst     = Fireburst()

    def feint         = Feint()
    def evasiveRoll   = EvasiveRoll()
    def poisonedBlade = PoisonedBlade()

    def cleric  = Vector[Ability](healingRune, runicBinding, sacredFlame)
    def fighter = Vector[Ability](powerStrike, shieldBash,   secondWind)
    def wizard  = Vector[Ability](arcaneBolt,  frostBind,    fireburst)
    def rogue   = Vector[Ability](feint,       evasiveRoll,  poisonedBlade)


private def placeholderTakeTurnProc(ctx: TurnContext): String =
    "CHARACTER TAKE TURN NOT IMPLEMENTED\n"