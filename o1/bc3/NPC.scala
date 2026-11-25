package o1.bc3


class NPC(
    val name:          String,
    val description:   String,
    val characterData: combat.Character,
    dialogues:         Vector[DialogueSet] = Vector(),
    val loot:          Vector[Item] = Vector()):

    private var currDialogue = 0
    /**
      * Check whether the current dialogue set is finished
      */
    def isDone = dialogues.isEmpty || dialogues(currDialogue).isDone

    /**
      * Get the next line of dialogue
      */
    def speak: Option[String] = dialogues.lift(currDialogue).flatMap(_.nextLine)

    /**
      * Go to the next dialogue set, if it exists
      */
    def advanceToNextDialogue() = currDialogue = math.min(currDialogue + 1, dialogues.size - 1)



/**
  * Represents a single dialogue occasion, with both sides' lines (you + npc)
  */
class DialogueSet(lines: Vector[String], onFinished: () => Unit = () => ()):
    private var currLine = 0
    private var onFinishCalled = false

    def isDone: Boolean = currLine >= lines.size

    def nextLine: Option[String] =
        if isDone then
            if !onFinishCalled then
                onFinishCalled = true
                onFinished()
            None
        else
            val i = currLine
            currLine += 1
            Some(lines(i))
