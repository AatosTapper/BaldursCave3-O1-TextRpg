package o1.bc3

class ExplorationState(context: GameContext) extends State:
    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match
            case "go"        => Some(context.player.go(modifiers))
            case "rest"      => Some(context.player.rest())
            case "quit"      => Some(context.player.quit())
            case "get"       => Some(context.player.get(modifiers))
            case "drop"      => Some(context.player.drop(modifiers))
            case "examine"   => Some(context.player.examine(modifiers))
            case "inventory" => Some(context.player.inventory)
            case "use"       => Some(context.player.use(modifiers))
            case "talk"      => Some(context.player.talk(modifiers))
            case "party"     => Some(context.party.description)
            case other       => None

    override def help: String =
        "Exploring, you can move around the dungeon.\n" +
        "Commands:\n" +
        "    go [path]\n" +
        "    get [item in room]\n" +
        "    drop [item in inventory]\n" +
        "    examine [item in inventory]\n" +
        "    inventory\n" +
        "    use [item in inventory]\n" +
        "    party\n" +
        "    talk [character name]\n" +
        "    rest\n" +
        "    quit\n"

    override def info: String =
        "--- " + context.player.location.name + " ---\n\n" +  context.player.location.fullDescription

end ExplorationState