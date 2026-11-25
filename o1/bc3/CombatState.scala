package o1.bc3

class CombatState(context: GameContext) extends State:
    var encounter: Option[combat.Encounter] = None

    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match
            case ""     => tick()
            case "devexit" => // Dev shortcut for testing, if you can read this, i forgot to remove it
                handleCombatEnd()
                Some("Dev devexit")
            case "killall" =>
                encounter.foreach(_.devKillAllEnemies())
                Some("Dev killall")
            case other  => None


    override def help: String =
        "In combat.\n" +
        "Commands:\n" +
        "    [Enter]: next turn\n"


    override def info: String =
        encounter match
            case Some(enc) => "In combat:\n\n" + enc.infoText
            case None => "Not in combat"


    private def tick(): Option[String] =
        encounter match
            case Some(enc) =>
                if enc.ended then
                    handleCombatEnd()
                    Some("Combat ended")
                else
                    val result = enc.tick()
                    if enc.ended then handleCombatEnd()
                    Some(result)
            case None => None

    private def handleCombatEnd() =
        context.player.location.removeDeadNpcs()
        context.party.garnData match
            case Some(garn) =>
                if !garn.isAlive then
                    garn.hp = 1
                    context.roundEvents += Event("You help Garn up. Probably should rest now.")
            case None => ()

        context.state = context.explorationState
