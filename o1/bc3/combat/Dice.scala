package o1.bc3.combat

import scala.util.Random

trait Dice(size: Int):
    private val rand = Random()

    def roll: Int = 1 + rand.nextInt(size)
    def rollAdvantage = math.max(roll, roll)
    def rollDisadvantage = math.min(roll, roll)


object D4  extends Dice(4)
object D6  extends Dice(6)
object D8  extends Dice(8)
object D10 extends Dice(10)
object D12 extends Dice(12)
object D16 extends Dice(16)
object D20 extends Dice(20)


object Rules:
    val proficiency = 2

    def spellSaveDC(caster: Character, castingStat: Stats => Int): Int =
        8 + proficiency + castingStat(caster.stats) + caster.playerBonus

    def savingThrow(target: Character, statName: String, stat: Stats => Int, dc: Int): (Boolean, String) =
        val evasive = statName == "DEX" && target.evasiveSaveReady
        if evasive then target.evasiveSaveReady = false

        val roll  = if evasive then math.max(D20.roll, D20.roll) else D20.roll
        val total = roll + stat(target.stats)
        val saved = total >= dc
        val advText = if evasive then " (evasive, advantage)" else ""
        val text  = s"${target.does("make", "makes")} a $statName save$advText: $roll + ${stat(target.stats)} = $total vs DC $dc"
        (saved, text)