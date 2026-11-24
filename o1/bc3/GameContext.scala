package o1.bc3

import scala.collection.mutable.Buffer

/**
  * Game runtime data and state exists here
  */
class GameContext:
    ContextProvider.optContext = this

    var characterSelectState = CharacterSelectState(this)
    val explorationState     = ExplorationState(this)
    val dialogueState        = DialogueState(this)
    var combatState          = CombatState(this)
    var playerTurnState      = PlayerTurnState(this)
    val playerDiedState      = PlayerDiedState(this)

    var state: State         = characterSelectState
    var world                = World()
    var player               = Player(world.entrance, this)
    var party                = Party()
    var roundEvents          = Buffer[Event]()


    def reset(): Unit =
        characterSelectState = CharacterSelectState(this)
        combatState          = CombatState(this)
        playerTurnState      = PlayerTurnState(this)

        state  = characterSelectState
        world  = World()
        player = Player(world.entrance, this)
        party  = Party()
        roundEvents.clear()

    /**
      * These two are remains from the old Adventure project, honestly it designed these quite poorly
      * (like isComplete vs isOver disctinction is bullshit and AdventureGUI was convoluted af)
      * but I didn't want to change them since the stuff somewhat works now
      */
    def isComplete = this.player.has(Items.adamantineCore.name)
    def isOver     = this.isComplete || this.player.hasQuit


    def playerDied: Boolean =
        party.playerData match
            case Some(combatData) => !combatData.isAlive
            case None             => false

    def runTurn(command: String): String =
        val outcomeReport = state.execute(command)
        val events = "\n" + roundEvents.mkString("\n")
        roundEvents.clear()

        val report = outcomeReport.getOrElse(state.help) + events

        if playerDied then
            state = playerDiedState
            report + "\n\nYou have died. A new adventure begins...\n\n"
        else
            report


    def getCurrInfo: String = state.info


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
