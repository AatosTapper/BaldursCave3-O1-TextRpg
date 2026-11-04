package o1.bc3

class DialogueState(context: GameContext) extends State:
    private var currNpc: Option[NPC] = None
    private var endMessage = ""


    def startDialogue(npc: NPC) =
        currNpc = Some(npc)
        if npc.isDone then
            endMessage = npc.name + " has nothing to say"
        else
            endMessage = "Dialogue ended"


    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        def endDialogue =
            context.state = context.explorationState
            endMessage

        verb match
            case ""     => currNpc.flatMap(_.speak).orElse(Some(endDialogue))
            case "exit" => Some(endDialogue)
            case other  => None


    override def help: String =
        "In dialogue, you are talking to a character.\n" +
        "Commands:\n" +
        "    [Enter]: continue dialogue\n" +
        "    exit: back to exploring\n"

    override def info: String =
        currNpc match
            case Some(npc) => npc.name + "\n" + npc.description
            case None => "No character to talk to (How are you even here???)"

end DialogueState
