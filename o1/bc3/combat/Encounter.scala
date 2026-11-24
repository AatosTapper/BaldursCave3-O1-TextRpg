package o1.bc3.combat

/**
  * Used by characters to take turns
  */
class TurnContext(
    val self:      Character,
    val allies:    Seq[Character],
    val enemies:   Seq[Character],
    val encounter: Encounter)


/**
  * Represents a combat scenario with characters. Handles stuff like taking turns and rolling initiative
  */
class Encounter(var characters: Vector[Character]):
    private var currTurn = 0

    enum Stage:
        case Begin  extends Stage
        case Middle extends Stage
        case End    extends Stage

    var stage = Stage.Begin
    def ended = stage == Stage.End

    private def sideDefeated(badGuys: Boolean) =
        characters.filter(_.isBadGuy == badGuys).forall(!_.isAlive)

    def isDecided = sideDefeated(badGuys = true) || sideDefeated(badGuys = false)
    def playerLost = ended && sideDefeated(badGuys = false)

    def tick(): String =
        stage match
            case Stage.Begin  => rollInitiative
            case Stage.Middle => runTurn
            case Stage.End    => endCombat


    def infoText: String =
        def charDesc(c: Character): String =
            if c.isAlive then
                s"    ${c.name}: ${c.characterClass.name} ${c.statusDesc}"
            else
                s"    DEAD (${c.name}: ${c.characterClass.name})"

        val (allies, enemies) = characters.partition(c => !c.isBadGuy)

        "Your party:\n" + allies.map(charDesc(_)).mkString("\n") +
        "\n\nEnemy party:\n" + enemies.map(charDesc(_)).mkString("\n")


    def devKillAllEnemies(): Unit = characters.filter(_.isBadGuy).foreach(_.hp = 0)

    private def rollInitiative: String =
        val initiativeOrder = characters
            .map(c => (c, D20.roll + c.stats.dexMod))
            .sortBy((c, totalRoll) => (-totalRoll, -c.stats.dex))

        characters = initiativeOrder.map(_._1)
        characters.foreach(c =>
            c.resetAbilityUses()
            c.clearCombatBuffs())

        stage = Stage.Middle

        "Combat started with initiatives (turn order):\n"
        + initiativeOrder.map((c, roll) => s"    ${c.name} (initiative: $roll)").mkString("\n")


    private def runTurn: String =
        if isDecided then
            endCombat
        else
            def takeNextCharacter =
                val c = characters(currTurn)
                currTurn = (currTurn + 1) % characters.size
                c

            var turnCharacter = takeNextCharacter
            while !turnCharacter.isAlive do
                turnCharacter = takeNextCharacter

            turnCharacter.startTurn()

            val (allies, enemies) = characters
                .filter(c => c != turnCharacter && c.isAlive)
                .partition(c => c.isBadGuy == turnCharacter.isBadGuy)

            val turnContext = TurnContext(turnCharacter, allies, enemies, this)
            val report = turnCharacter.takeTurn(turnContext)
            val msg = s"${whoseTurnText(turnCharacter.name)}\n$report"

            if isDecided then msg + s"\n$endCombat" else msg


    private def endCombat: String =
        stage = Stage.End
        "Combat ended"

    private def whoseTurnText(charName: String): String =
        if charName.toLowerCase == "you" then
            "Your turn:"
        else
            s"${charName}'s turn:"