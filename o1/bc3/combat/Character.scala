package o1.bc3.combat

case class Stats(
    val str: Int,
    val dex: Int,
    val con: Int,
    val int: Int,
    val wis: Int,
    val cha: Int):

    private def modifier(score: Int): Int = Math.floorDiv(score - 10, 2)

    def strMod = modifier(str)
    def dexMod = modifier(dex)
    def conMod = modifier(con)
    def intMod = modifier(int)
    def wisMod = modifier(wis)
    def chaMod = modifier(cha)

    override def toString: String =
        s"STR: $str  " +
        s"DEX: $dex  " +
        s"CON: $con  " +
        s"INT: $int  " +
        s"WIS: $wis  " +
        s"CHA: $cha"


enum CharacterClass(
    val baseStats: Stats,
    val hitDie: Int,
    setupDefaultCharacter: CharacterClass => Character):

    case Cleric  extends CharacterClass(Stats(13, 10, 14, 8,  15, 12), hitDie = 8,  DefaultCharacters.cleric)
    case Fighter extends CharacterClass(Stats(15, 13, 14, 8,  12, 10), hitDie = 10, DefaultCharacters.fighter)
    case Wizard  extends CharacterClass(Stats(8,  14, 13, 15, 12, 10), hitDie = 6,  DefaultCharacters.wizard)
    case Rogue   extends CharacterClass(Stats(8,  15, 13, 12, 14, 10), hitDie = 8,  DefaultCharacters.rogue)

    /**
      * Creates a preset character for this class
      * The presets are basically player characters for each class
      */
    def defaultCharacter = setupDefaultCharacter(this)

    def levelUpAverage = (hitDie / 2) + 1

    /**
      * Get just the class name: "Wisard", "Rogue" etc.
      */
    def name = productPrefix

    /**
      * Get the name and base stats
      */
    def desc = s"$name [$baseStats]"

    override def toString: String = desc


/**
  * We don't take armor proficiency into a count because that's not noticeable in this game
  * Armor isn't equipable by the player so "correctness" can be enforced
  */
enum Armor(basePoints: Int, statContribution: Stats => Int):
    case None(basePoints: Int)   extends Armor(basePoints, _.dexMod)
    case Light(basePoints: Int)  extends Armor(basePoints, _.dexMod)
    case Medium(basePoints: Int) extends Armor(basePoints, s => math.min(s.dexMod, 2))
    case Heavy(basePoints: Int)  extends Armor(basePoints, s => 0)

    def getAC(stats: Stats) = basePoints + statContribution(stats)


case class Weapon(name: String, desc: String, dice: () => Int, stat: Stats => Int)


/**
  * Represents a combat entity that obeys DND rules (loosely...)
  * Every character is implicitly Level 3 to reduce complexity
  */
class Character(
    val name:           String,
    val characterClass: CharacterClass,
    val armor:          Armor,
    var weapon:         Weapon,
    var takeTurn:       TurnContext => String,
    val isBadGuy:       Boolean,
    abilites:           Vector[Ability] = Vector[Ability]()):

    private var effects  = Vector[Effect]()

    // Having things hit a bit more often feels better
    def playerBonus = if isBadGuy then 0 else 2


    var stats   = characterClass.baseStats
    var hp      = maxHp
    def ac      = armor.getAC(stats) + acModifier
    def isAlive = hp > 0

    var currActions      = 1
    var currBonusActions = 1

    /**
      * Effect related below
      */
    var restrainedStacks = 0
    var staggeredStacks  = 0
    var poisonedStacks   = 0
    var acModifier       = 0
    def isRestrained     = restrainedStacks > 0
    def isStaggered      = staggeredStacks > 0
    def isPoisoned       = poisonedStacks > 0
    // One time buffs (basically only rogue uses these), consumed when they trigger
    var feintReady       = false  // advantage on next attack roll
    var evasiveAcReady   = false  // +2 AC against next incoming attack
    var evasiveSaveReady = false  // advantage on next DEX save
    var bladePoisoned    = false  // next weapon hit adds poison

    def hasDisadvantage = isRestrained || isStaggered || isPoisoned


    def resetAbilityUses() = abilites.foreach(_.resetUses())
    def clearCombatBuffs() =
        feintReady       = false
        evasiveAcReady   = false
        evasiveSaveReady = false
        bladePoisoned    = false


    def maxHp: Int =
        val lvl1Hp     = characterClass.hitDie
        val lvl2And3Hp = 2 * characterClass.levelUpAverage
        val conBonus   = 3 * stats.conMod

        lvl1Hp + lvl2And3Hp + conBonus


    def attackBonus = weapon.stat(stats) + Rules.proficiency + playerBonus
    def spellAttackBonus(castingStat: Stats => Int) = castingStat(stats) + Rules.proficiency + playerBonus


    def attackRoll(target: Character): (Int, String) =
        val advantage    = target.isRestrained || feintReady
        val disadvantage = hasDisadvantage
        feintReady       = false

        if advantage == disadvantage then
            (D20.roll, "")
        else
            val a = D20.roll
            val b = D20.roll

            if advantage then (math.max(a, b), s" (advantage: $a, $b)")
            else              (math.min(a, b), s" (disadvantage: $a, $b)")


    /**
      * Adds the given amount (positive or negative) to curr hp and returns the delta
      */
    def applyHp(amount: Int): Int =
        val oldHp = hp
        hp = math.min(math.max(hp + amount, 0), maxHp)
        hp - oldHp


    /**
      * Every character runs this at the start of their turn
      */
    def startTurn() =
        currActions = 1
        currBonusActions = 1

        def sieve(effect: Effect): Boolean =
            effect.onUpdate(this)
            if effect.tickTimer then
                effect.onEnd(this)
                false
            else true

        effects = effects.filter(sieve(_))

    def canUseWeaponAttack: Boolean = currActions > 0
    def canUseItem: Boolean         = currBonusActions > 0

    def weaponAttack(target: Character): String =
        currActions -= 1
        resolveAttack(target, weapon.name)


    def resolveAttack(target: Character, attackName: String, bonusDice: () => Int = () => 0): String =
        resolveHit(target, attackName, attackBonus, () => weapon.dice() + bonusDice(), weapon.stat(stats), isWeapon = true)

    def spellAttack(target: Character, spellName: String, castingStat: Stats => Int, dice: () => Int): String =
        resolveHit(target, spellName, spellAttackBonus(castingStat), dice, 0, isWeapon = true)

    private def resolveHit(target: Character, attackName: String, bonus: Int, dice: () => Int, damageMod: Int, isWeapon: Boolean): String =
        val (roll, rollNotes) = attackRoll(target)

        // Evasive Roll: +2 AC against this one attack
        val evasive  = target.evasiveAcReady
        val targetAc = target.ac + (if evasive then 2 else 0)
        target.evasiveAcReady = false

        val total = roll + bonus
        val crit  = roll == 20
        val hits  = crit || (roll != 1 && total >= targetAc)

        val evasiveNote = if evasive then " (evasive +2)" else ""
        val rollText = s"$whoAttacks ${target.name} with $attackName$rollNotes: " +
                       s"($total vs AC ${targetAc}$evasiveNote)"

        if !hits then
            s"$rollText. Miss!"
        else
            val diceTotal = if crit then dice() + dice() else dice()
            val damage    = math.max(diceTotal + damageMod, 1)
            val dealt     = -target.applyHp(-damage)
            val critText  = if crit then " CRITICAL HIT!" else ""
            val hitText = s"$rollText. Hit!$critText ${target.does("take", "takes")} $dealt damage (${target.hp}/${target.maxHp} HP)."

            if isWeapon && bladePoisoned then
                bladePoisoned = false
                hitText + "\n" + applyBladePoison(target)
            else
                hitText


    private def applyBladePoison(target: Character): String =
        val dealt = -target.applyHp(-D6.roll)
        val poisonText = s"The poison burns: ${target.does("take", "takes")} $dealt poison damage (${target.hp}/${target.maxHp} HP)."

        if !target.isAlive then
            poisonText
        else
            val dc = Rules.spellSaveDC(this, _.dexMod)
            val (saved, saveText) = Rules.savingThrow(target, "CON", _.conMod, dc)
            if saved then
                s"$poisonText\n$saveText. ${target.does("resist", "resists")} the poison."
            else
                target.addEffect(Poisoned())
                s"$poisonText\n$saveText. ${target.does("are", "is")} poisoned! (disadvantage on attacks)"

    /**
      * Get only the abilities that can be used right now
      * Note: Doesn't guarantee that there exist valid targets,
      *       only that this character is able to use the ability now
      */
    def availableAbilities: Vector[Ability] =
        abilites.filter(_.available(this))

    /**
      * Get every ability that this character knows
      */
    def getKnownAbilities = abilites

    def addEffect(effect: Effect) =
        effect.onBegin(this)
        effects = effects :+ effect

    def activeEffects: Vector[Effect] = effects

    def statusDesc: String =
        val effectText = if effects.isEmpty then "" else "  [" + effects.map(_.name).mkString(", ") + "]"
        s"HP: $hp/$maxHp  AC: $ac$effectText"


    def isYou: Boolean = name.equalsIgnoreCase("you")

    def does(youForm: String, otherForm: String): String =
        if isYou then s"You $youForm" else s"$name $otherForm"

    def objName: String    = if isYou then "you" else name
    def them: String       = if isYou then "you" else "them"
    def their: String      = if isYou then "your" else "their"
    def themselves: String = if isYou then "yourself" else "themselves"

    def whoAttacks: String = does("attack", "attacks")

    override def toString: String =
        characterClass.desc + "\n" + statusDesc + "\n\nAbilities:\n" +
        abilites.foldLeft("")((curr, next) => curr + s"  - ${next.name} (${next.usagesInfo})\n        ${next.desc}\n\n")