package o1.bc3

class PlayerTurnState(context: GameContext) extends State:
    /**
      * Can never be None since transition to PlayerTurnState always first sets turnContext
      */
    var turnContext: Option[combat.TurnContext] = None

    //noinspection IllegalOptionGet
    def character = turnContext.get.self
    //noinspection IllegalOptionGet
    def otherCharacters = turnContext.get.allies ++ turnContext.get.enemies


    override protected def handleCmd(verb: String, modifiers: String): Option[String] =
        verb match
            case "attack"    => tryAttack(modifiers)
            case "cast"      => Some(tryCast(modifiers))
            case "use"       => tryUseItem(modifiers)
            case "inspect"   => Some(inspectAbility(modifiers))
            case "inventory" => Some(context.player.inventory)
            case "examine"   => Some(context.player.examine(modifiers))
            case "end"       => Some(endTurn)
            case other       => None


    override def help: String =
        def attackInfo: String =
            if character.canUseWeaponAttack then
                "    attack [target name]: use main weapon on target (1 A)\n"
            else ""

        def castInfo: String =
            if character.availableAbilities.nonEmpty then
                "    cast [ability] on [target]\n"
            else ""

        def useItemInfo: String =
            if character.canUseItem then
                "    use [item name]: use item from inventory (1 BA)\n"
            else ""

        "Use actions (A) and bonus actions (BA).\n" +
        "Commands:\n" +
             attackInfo +
             castInfo +
             useItemInfo +
        "    inspect [ability name]\n" +
        "    inventory: see current items\n" +
        "    examine [item in inventory]\n" +
        "    end: ends your turn\n"


    override def info: String =
        context.combatState.info +
        s"\n\nActions: ${character.currActions}A, Bonus actions: ${character.currBonusActions}BA (both reset every turn)\n" +
        s"Main weapon: ${character.weapon.name}: ${character.weapon.desc}\n" +
        s"Abilities:\n" + character.availableAbilities.map(a => "    " + s"${a.name} (${a.costInfo}) (${a.usesLeftInfo})").mkString("\n")


    private def getTarget(name: String): Option[combat.Character] = otherCharacters.find(_.name.toLowerCase == name.toLowerCase)


    /**
      * Returns None if attack isn't available (not even shown with help)
      * Otherwise returns a valid string even if the target is invalid etc.
      */
    private def tryAttack(name: String): Option[String] =
        if character.canUseWeaponAttack then
            //noinspection IllegalOptionGet
            val enemies = turnContext.get.enemies.filter(_.isAlive)

            findTarget(name, enemies) match
                case Some(target) => Some(character.weaponAttack(target))
                case None         => Some(s"$name is an invalid target.")
        else
            None


    private def tryCast(input: String): String =
        val (abilityName, targetName) = input.split(" on ", 2) match
            case Array(a, t) => (a.trim, t.trim)
            case Array(a)    => (a.trim, "")

        character.getKnownAbilities.find(_.name.equalsIgnoreCase(abilityName)) match
            case None =>
                s"Unknown ability \"$abilityName\"."
            case Some(ability) if !ability.available(character) =>
                s"${ability.name} can't be used right now."
            case Some(ability) =>
                val valid = (character +: otherCharacters).filter(c => c.isAlive && ability.isTargetValid(character, c))
                if ability.hitsAllTargets then
                    ability.use(character, valid)
                else
                    findTarget(targetName, valid) match
                        case Some(target) => ability.use(character, Seq(target))
                        case None         => s"Invalid target.\nChoose a target: ${valid.map(_.name).mkString(", ")}\n(cast ${ability.name} on [target])"


    private def tryUseItem(name: String): Option[String] =
        def useItem(item: Item): Option[String] =
            item.onUse match
                case Some(onUse) =>
                    character.currBonusActions -= 1
                    context.player.items.remove(name)
                    Some(onUse(character))
                case None => Some(s"Item $name can't be used")

        if character.canUseItem then
            context.player.items.get(name) match
                case Some(item) => useItem(item)
                case None => Some(s"You don't have $name.")
        else None


    private def inspectAbility(name: String): String =
        character.getKnownAbilities.find(_.name.toLowerCase == name.toLowerCase) match
            case Some(ability) => s"${ability.name} (${ability.costInfo}) (${ability.usagesInfo}):\n    ${ability.desc}"
            case None          => s"Unknown ability \"$name\""


    private def endTurn: String =
        context.state = context.combatState
        "Turn ended."


    private def findTarget(name: String, valid: Seq[combat.Character]): Option[combat.Character] =
        if name.isEmpty && valid.size == 1 then
            valid.headOption
        else
            valid.find(_.name.equalsIgnoreCase(name))