package o1.bc3.combat

trait Effect(val name: String, val desc: String, durationTurns: Int):
    private var turnsLeft = durationTurns

    /**
      * Decrements turns left and returns true if effect should end
      */
    def tickTimer: Boolean =
        turnsLeft -= 1
        turnsLeft <= 0

    def onBegin(target: Character): Unit = ()
    def onUpdate(target: Character): Unit = ()
    def onEnd(target: Character): Unit = ()

    // TODO: effects have to be able to do stuff like restrict actions or modify dice rolls, Fuh

end Effect
