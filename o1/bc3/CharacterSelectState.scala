package o1.bc3

class CharacterSelectState(context: GameContext) extends State:
    val playerClasses = Vector(combat.CharacterClass.Fighter, combat.CharacterClass.Wizard, combat.CharacterClass.Rogue)
    var selected: Option[combat.Character] = None


    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match {
            case "fighter" => Some(combat.CharacterClass.Fighter.toString + "\n\n" + combat.Explanations.fighter)
            case "wizard"  => Some(combat.CharacterClass.Wizard.toString  + "\n\n" + combat.Explanations.wizard)
            case "rogue"   => Some(combat.CharacterClass.Rogue.toString   + "\n\n" + combat.Explanations.rogue)
            case "select"  => Some(select(modifiers))
            case "yes"     => finalizeSelect
            case "no"      => cancelSelect
            case "what"    => Some(infoForNoobies(modifiers))
            case other     => None
        }


    override def help: String =
        "You are selecting a character class.\n" +
        "Commands:\n" +
        "    [class name]: to inspect a class further\n" +
        "    select [class name]: to pick the class\n" +
        "    what [stat name]: What is STR? What's DEX?\n"


    override def info: String =
        selected match
            case Some(c) =>
                "Do you want to select?\n\n" +
                c.toString + "\nyes/no\n"
            case None =>
                "Select character class: \n" +
                playerClasses.map(c => s"        ${c.name}\n").mkString("")


    private def select(name: String): String =
        playerClasses.find(_.name.toLowerCase == name) match
            case Some(c) =>
                selected = Some(c.defaultCharacter)
                "Selecting character..."
            case None => s"$name is not a valid class."


    private def finalizeSelect: Option[String] =
        selected match
            case Some(c) =>
                context.player.setCombatData(c)
                context.party.playerData = Some(context.player.getCombatData)
                context.state = context.explorationState
                Some(MiscContent.enterDungeonMessage)
            case None => None


    private def cancelSelect: Option[String] =
        selected match
            case Some(_) =>
                selected = None
                Some("Selection cancelled")
            case None => None

    private def infoForNoobies(arg: String): String =
        combat.Explanations.allStats.find(_._1 == arg.toLowerCase) match {
            case Some(name, exp) => exp
            case None => "Invalid stat name"
        }

end CharacterSelectState