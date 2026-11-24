package o1.bc3.combat

class Restrained extends Effect("Restrained", "Bound by runic chains. Attacks against it have advantage, and its own attacks have disadvantage.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.restrainedStacks += 1
    override def onEnd(target: Character): Unit   = target.restrainedStacks -= 1

class Staggered extends Effect("Staggered", "Reeling from a heavy blow. Has disadvantage on its next attack.", durationTurns = 2):
    override def onBegin(target: Character): Unit = target.staggeredStacks += 1
    override def onEnd(target: Character): Unit   = target.staggeredStacks -= 1