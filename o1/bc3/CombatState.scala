package o1.bc3

class CombatState(context: GameContext) extends State:
    var encounter: Option[combat.Encounter] = None

    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match
            case ""     => tick()
            case "flee" => // Dev shortcut for testing, if you can read this, i forgot to remove it
                handleCombatEnd()
                Some("Escaped combat. Enemies may remain.")
            case other  => None


    override def help: String =
        "In combat\n" +
        "Commands:\n" +
        "    [Enter]: next turn\n"


    override def info: String =
        encounter match
            case Some(enc) => "In combat:\n\n" + enc.infoText
            case None => "Not in combat"


    private def tick(): Option[String] =
        encounter match
            case Some(enc) =>
                val result = enc.tick()
                if enc.ended then
                    handleCombatEnd()
                Some(result)
            case None => None

    private def handleCombatEnd() =
        context.player.location.removeDeadNpcs()
        context.state = context.explorationState