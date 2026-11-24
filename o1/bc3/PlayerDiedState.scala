package o1.bc3

class PlayerDiedState(context: GameContext) extends State:
    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match
            case "restart" =>
                context.reset()
                Some("Restarted game.")
            case "quit" => None
                Some(context.player.quit())
            case other => None

    override def help: String =
        "Commands:\n" +
        "    restart: restart game\n" +
        "    quit: quit game\n"

    override def info: String =
        "You died.\n\n\nYou can begin a new adventure or quit."