package o1.bc3

/**
  * Allows for different execution contexts during gameplay,
  * like exploration, combat and conversation
  *
  * Basically we want to have different command sets, info etc. for different gameplay states
  */
trait State:
    protected def handleCmd(verb: String, modifiers: String): Option[String]

    def help: String

    def execute(command: String): Option[String] =
        val cmd       = command.trim.toLowerCase
        val verb      = cmd.takeWhile( _ != ' ' )
        val modifiers = cmd.drop(verb.length).trim

        handleCmd(verb, modifiers)

    def info: String

end State