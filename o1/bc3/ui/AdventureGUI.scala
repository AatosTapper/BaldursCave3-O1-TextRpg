package o1.bc3.ui

import scala.swing.*
import scala.swing.event.*
import javax.swing.UIManager
import o1.bc3.{GameContext, MiscContent}

import java.awt.{Dimension, Insets, Point}
import scala.language.adhocExtensions // enable extension of Swing classes

////////////////// NOTE TO STUDENTS //////////////////////////
// For the purposes of our course, it’s not necessary
// that you understand or even look at the code in this file.
//////////////////////////////////////////////////////////////

/** Starts a GUI version of the Adventure game application in a separate window.
  * (Cf. `startAdventureTextUI`.) The GUI reads its input from a text field and displays
  * information about the game world in uneditable text areas.
  *
  * **NOTE TO STUDENTS: In this course, you don’t need to understand how this object works
  * on the inside. It’s enough to know that you can use this file to start the program.** */
@main def startAdventureGUI() =
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName)

    def top = new MainFrame:

        // Access to the application’s internal logic:

        val game = GameContext()
        val player = game.player

        // Components:

        val infoDisplay = new TextArea(8, 80):
            editable = false
            wordWrap = true
            lineWrap = true
        val turnOutput = new TextArea(8, 80):
            editable = false
            wordWrap = true
            lineWrap = true
        val input = new TextField(40):
            minimumSize = preferredSize
        this.listenTo(input.keys)

        // Events:

        this.reactions += {
            case keyEvent: KeyPressed =>
                if keyEvent.source == this.input && keyEvent.key == Key.Enter && !this.game.isOver then
                    val command = this.input.text.trim
                    this.input.text = ""
                    this.playTurn(command)
        }

        // Layout:

        this.contents = new GridBagPanel:
            import scala.swing.GridBagPanel.Anchor.*
            import scala.swing.GridBagPanel.Fill
            layout += Label("Info:")     -> Constraints(0, 0, 1, 1, 0, 1, NorthWest.id, Fill.None.id, Insets(8, 5, 5, 5), 0, 0)
            layout += Label("Command:")  -> Constraints(0, 1, 1, 1, 0, 0, NorthWest.id, Fill.None.id, Insets(8, 5, 5, 5), 0, 0)
            layout += Label("Events:")   -> Constraints(0, 2, 1, 1, 0, 0, NorthWest.id, Fill.None.id, Insets(8, 5, 5, 5), 0, 0)
            layout += infoDisplay        -> Constraints(1, 0, 1, 1, 1, 1, NorthWest.id, Fill.Both.id, Insets(5, 5, 5, 5), 0, 0)
            layout += input              -> Constraints(1, 1, 1, 1, 1, 0, NorthWest.id, Fill.None.id, Insets(5, 5, 5, 5), 0, 0)
            layout += turnOutput         -> Constraints(1, 2, 1, 1, 1, 1, SouthWest.id, Fill.Both.id, Insets(5, 5, 5, 5), 0, 0)

        // Menu:
        this.menuBar = new MenuBar:
            contents += new Menu("Program"):
                val quitAction = Action("Quit")( dispose() )
                contents += MenuItem(quitAction)

        // Set up the GUI’s initial state:
        this.title = MiscContent.title
        this.updateInfo(MiscContent.welcomeMessage)
        this.location = Point(50, 50)
        this.minimumSize = Dimension(200, 200)
        this.pack()
        this.input.requestFocusInWindow()


        def playTurn(command: String) =
            val turnReport = game.runTurn(command)
            if player.hasQuit then
                dispose()
            else
                updateInfo(turnReport)
                input.enabled = !this.game.isOver


        def updateInfo(info: String) =
            if !game.isOver then
                turnOutput.text = info
            else
                turnOutput.text = info + "\n\n" + MiscContent.goodbyeMessage(game.isComplete)
            infoDisplay.text = game.getCurrInfo

    end top

    top.open()

    // Enable this code to work even under the -language:strictEquality compiler option:
    given CanEqual[Component, Component] = CanEqual.derived
    given CanEqual[Key.Value, Key.Value] = CanEqual.derived

end startAdventureGUI


