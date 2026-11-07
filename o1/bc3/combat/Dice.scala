package o1.bc3.combat

import scala.util.Random

trait Dice(size: Int):
    private val rand = Random()

    def roll: Int = rand.nextInt(size)
    def rollAdvantage = math.max(roll, roll)
    def rollDisadvantage = math.min(roll, roll)


object D4  extends Dice(4)
object D6  extends Dice(6)
object D8  extends Dice(8)
object D10 extends Dice(10)
object D12 extends Dice(12)
object D16 extends Dice(16)
object D20 extends Dice(20)
