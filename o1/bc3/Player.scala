package o1.bc3

import scala.collection.mutable.Map

class Player(startingArea: Area, context: GameContext):

    private var currentLocation  = startingArea
    private var quitCommandGiven = false
    private var firstItemPickUp  = true
    val         items            = Map[String, Item]()

    private var combatData: Option[combat.Character] = None

    def hasQuit  = this.quitCommandGiven
    def location = this.currentLocation

    def setCombatData(character: combat.Character) =
        character.takeTurn = startCombatTurn
        combatData = Some(character)

    // noinspection IllegalOptionGet
    def getCombatData = combatData.get


    def inventory: String =
        if items.isEmpty then
            "You are empty-handed."
        else
            "You are carrying:" + items.foldLeft("")((curr, next) => curr + s"\n${next._1}")


    def drop(itemName: String) =
        items.remove(itemName) match
            case Some(item) =>
                currentLocation.addItem(item)
                s"You drop the $itemName"
            case None => "You don't have that!"


    def examine(itemName: String) =
        items.get(itemName) match
            case Some(item) => s"You look closely at the $itemName.\n" + item.description
            case None =>
                location.getItem(itemName) match
                    case Some(item) => s"You go check out the $itemName.\n" + item.description + "\n\nYou put it back to its original place."
                    case None => s"There's no $itemName to inspect."


    def get(itemName: String): String =
        currentLocation.removeItem(itemName) match
            case Some(item) =>
                items += itemName -> item
                if firstItemPickUp then
                    firstItemPickUp = false
                    context.roundEvents += Event(s"First item? Inspect it closer with: examine $itemName")
                    context.roundEvents += Event(s"You can also check your inventory with: inventory")
                s"You pick up the $itemName."
            case None =>
                s"There is no $itemName here to pick up."


    def has(itemName: String): Boolean = items.exists(_._1 == itemName)

    def use(itemName: String): String =
        items.get(itemName) match
            case Some(item) =>
                item.onUse match
                    case Some(callback) =>
                        val msg = callback(getCombatData)
                        items.remove(itemName)
                        s"Used item ${item.name}.\n $msg"
                    case None => s"${item.name} can't be used."
            case None => s"$itemName isn't in your inventory."


    def go(direction: String) =
        val path = location.neighbor(direction)
        val (dest, msg) = path.map(_.tryAccess(context)).getOrElse((None, ""))
        currentLocation = dest.getOrElse(currentLocation)

        if dest.isDefined then
            dest.foreach(_.onEnter.trigger())
            s"You go through $direction."
        else if msg.nonEmpty then
            msg
        else
            s"Path \"$direction\" doesn't exist...\n\nIf you intended to go somewhere, just write:\n    go [path name]"


    def talk(npcName: String) =
        def startDialogue(npc: NPC) =
            context.dialogueState.startDialogue(npc)
            context.state = context.dialogueState
            s"Started talking to ${npc.name}. Press Enter to continue."

        location.getNpc(npcName) match
            case Some(npc) => startDialogue(npc)
            case None => "No-one to talk to..."


    def rest() =
        context.party.asVector.foreach(c => c.hp = c.maxHp)
        "You rest for a while. Full health was recovered."

    def quit() =
        this.quitCommandGiven = true
        ""


    def startCombatTurn(turnContext: combat.TurnContext): String =
        context.playerTurnState.turnContext = Some(turnContext)
        context.state = context.playerTurnState
        "\n" + context.playerTurnState.help

    override def toString = "Now at: " + this.location.name

end Player
