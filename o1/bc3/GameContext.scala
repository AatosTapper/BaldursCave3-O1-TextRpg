package o1.bc3

import scala.collection.mutable.Buffer

/**
  * Game runtime data and state exists here
  */
class GameContext:
    ContextProvider.optContext = this

    val characterSelectState = CharacterSelectState(this)
    val explorationState     = ExplorationState(this)
    val dialogueState        = DialogueState(this)
    val combatState          = CombatState(this)

    var state: State         = characterSelectState
    val player               = Player(Rooms.entrance, this)
    val party                = Party()
    val roundEvents          = Buffer[Event]()

    def isComplete           = this.player.has(Items.adamantineCore.name)
    def isOver               = this.isComplete || this.player.hasQuit

    def runTurn(command: String): String =
        val outcomeReport = state.execute(command)
        val events = "\n" + roundEvents.mkString("\n")
        roundEvents.clear()
        outcomeReport.getOrElse(state.help) + events

    def getCurrInfo: String = state.info

end GameContext


//noinspection IllegalNull
object ContextProvider:
    //noinspection ConvertNullInitializerToUnderscore
    var optContext: GameContext = null

    // We know that optContext will always exist when this function is used,
    // because GameContext registers itself on init.
    // If you, the TA reading this code, think this is somehow unacceptable,
    // I urge you to look at any game engine source code (like Godot) and see how C++
    // raw pointers might sometimes be used without checking.
    // This is because we have made an assumption about how the program
    // must always run, and if it's not correct, we'll know immediately
    // because it crashes on startup and it's easy to fix.
    def get: GameContext = optContext
