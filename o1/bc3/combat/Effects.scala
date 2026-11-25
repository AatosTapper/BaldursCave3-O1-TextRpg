package o1.bc3.combat

class Restrained extends Effect("Restrained", "Bound by runic chains. Attacks against it have advantage, and its own attacks have disadvantage.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.restrainedStacks += 1
    override def onEnd(target: Character): Unit   = target.restrainedStacks -= 1


class Staggered extends Effect("Staggered", "Reeling from a heavy blow. Has disadvantage on its next attack.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.staggeredStacks += 1
    override def onEnd(target: Character): Unit   = target.staggeredStacks -= 1


class Slowed extends Effect("Slowed", "Encased in creeping frost. AC reduced by 2.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.acModifier -= 2
    override def onEnd(target: Character): Unit   = target.acModifier += 2


class Poisoned extends Effect("Poisoned", "Weakened by poison. Has disadvantage on attacks.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.poisonedStacks += 1
    override def onEnd(target: Character): Unit   = target.poisonedStacks -= 1


class Fortified extends Effect("Fortified", "+2 AC.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.acModifier += 2
    override def onEnd(target: Character): Unit   = target.acModifier -= 2
