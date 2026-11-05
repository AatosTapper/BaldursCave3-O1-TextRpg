package o1.bc3.combat

case class Stats(
    val str: Int,
    val dex: Int,
    val con: Int,
    val int: Int,
    val wis: Int,
    val cha: Int):

    private def modifier(score: Int): Int =
        (score - 10) / 2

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


// die = the plural of dice...
enum CharacterClass(val baseStats: Stats, val hitDie: Int, setupDefaultCharacter: CharacterClass => Character):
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
  * We don't take proficiency into a count because that's not noticeable in this game
  * Armor isn't equipable by the player so "correctness" can be enforced
  */
enum Armor(basePoints: Int, statContribution: Stats => Int):
    case None(basePoints: Int)   extends Armor(basePoints, _.dexMod)
    case Light(basePoints: Int)  extends Armor(basePoints, _.dexMod)
    case Medium(basePoints: Int) extends Armor(basePoints, s => math.min(s.dexMod, 2))
    case Heavy(basePoints: Int)  extends Armor(basePoints, s => 0)

    def getAC(stats: Stats) = basePoints + statContribution(stats)


/**
  * Represents a combat entity that obeys DND rules (loosely...)
  * Every character is implicitly Level 3 to reduce complexity
  */
class Character(val characterClass: CharacterClass, val armor: Armor):
    var stats = characterClass.baseStats
    var hp    = maxHp
    def ac    = armor.getAC(stats)

    def maxHp: Int =
        val lvl1Hp     = characterClass.hitDie
        val lvl2And3Hp = 2 * characterClass.levelUpAverage
        val conBonus   = 3 * stats.conMod

        lvl1Hp + lvl2And3Hp + conBonus

    def statusDesc: String = s"HP: $hp/$maxHp  AC: $ac"

    override def toString: String = characterClass.desc + "\n" + statusDesc + "\n"