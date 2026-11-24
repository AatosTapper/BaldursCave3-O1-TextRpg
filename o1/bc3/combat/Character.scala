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

    var stats   = characterClass.baseStats
    var hp      = maxHp
    def ac      = armor.getAC(stats)
    def isAlive = hp > 0

    var currActions      = 1
    var currBonusActions = 1

    // Effect related below
    var restrainedStacks = 0
    def isRestrained = restrainedStacks > 0

    var staggeredStacks = 0
    def isStaggered = staggeredStacks > 0

    def hasDisadvantage = isRestrained || isStaggered


    def maxHp: Int =
        val lvl1Hp     = characterClass.hitDie
        val lvl2And3Hp = 2 * characterClass.levelUpAverage
        val conBonus   = 3 * stats.conMod

        lvl1Hp + lvl2And3Hp + conBonus


    def attackBonus =
        val proficiency = 2
        var playerBonus = 0

        if !isBadGuy then
            playerBonus = 2

        weapon.stat(stats) + proficiency + playerBonus


    def attackRoll(target: Character): (Int, String) =
        val advantage = target.isRestrained
        val disadvantage = hasDisadvantage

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


    def resetAbilityUses() = abilites.foreach(_.resetUses())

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
    def canUseItem: Boolean = currBonusActions > 0
    def canUseAbility: Boolean = currActions > 0

    def weaponAttack(target: Character): String =
        currActions -= 1
        resolveAttack(target, weapon.name)


    def resolveAttack(target: Character, attackName: String, bonusDice: () => Int = () => 0): String =
        val (roll, rollNotes) = attackRoll(target)
        val total             = roll + attackBonus
        val crit              = roll == 20
        val hits              = crit || (roll != 1 && total >= target.ac)

        val rollText = s"$whoAttacks ${target.name} with ${weapon.name}$rollNotes: " +
                       s"($total vs AC ${target.ac})"

        if !hits then
            s"$rollText. Miss!"
        else
            def allDice  = weapon.dice() + bonusDice()
            val dice     = if crit then allDice + allDice else allDice
            val damage   = math.max(dice + weapon.stat(stats), 1)
            val dealt    = -target.applyHp(-damage)
            val critText = if crit then " CRITICAL HIT!" else ""

            s"$rollText. Hit!$critText ${whoTakes(target.name)} $dealt damage (${target.hp}/${target.maxHp} HP)."

    /**
      * Get only the abilities that can be used right now
      * Note: Doesn't guarantee that there exist valid targets,
      *       only that this character is able to use the ability now
      */
    def getAvailableAbilities: Vector[Ability] =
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

    def whoAttacks: String =
        if name.toLowerCase == "you" then "You attack"
        else s"$name attacks"

    def whoTakes(name: String): String =
        if name.toLowerCase == "you" then "You take"
        else s"$name takes"

    override def toString: String =
        characterClass.desc + "\n" + statusDesc + "\n\nAbilities:\n" +
        abilites.foldLeft("")((curr, next) => curr + s"  - ${next.name} (${next.usagesInfo})\n        ${next.desc}\n\n")