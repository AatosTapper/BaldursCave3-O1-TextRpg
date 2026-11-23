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

        "Your party:\n" +
        allies.map(charDesc(_)).mkString("\n") +
        "\n\nEnemy party:\n" +
        enemies.map(charDesc(_)).mkString("\n")


    private def rollInitiative: String =
        val initiativeOrder = characters
            .map(c => (c, D20.roll + c.stats.dexMod))
            .sortBy((c, totalRoll) => (-totalRoll, -c.stats.dex))

        characters = initiativeOrder.map(_._1)

        stage = Stage.Middle

        "Combat started with initiatives (turn order):\n"
        + initiativeOrder.map((c, roll) => s"    ${c.name} (initiative: $roll)").mkString("\n")


    private def runTurn: String =
        val turnCharacter = characters(currTurn)
        currTurn = (currTurn + 1) % characters.size
        turnCharacter.startTurn()

        val (allies, enemies) = characters
            .filter(c => c != turnCharacter && c.isAlive)
            .partition(c => c.isBadGuy == turnCharacter.isBadGuy)

        val turnContext = TurnContext(turnCharacter, allies, enemies, this)
        val report = turnCharacter.takeTurn(turnContext)

        val msg = s"${turnCharacter.name}'s turn:\n$report"
        if checkForCompletion(turnContext) then
            msg + s"\n${endCombat}"
        else
            msg


    private def endCombat: String =
        stage = Stage.End
        "Combat ended"


    private def checkForCompletion(turnCtx: TurnContext): Boolean =
        (!turnCtx.self.isAlive && !turnCtx.allies.exists(_.isAlive)) ||
        !turnCtx.enemies.exists(_.isAlive)
