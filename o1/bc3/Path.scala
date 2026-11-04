package o1.bc3

class Path(val to: Area, failMsg: String = "", val condition: () => Boolean = () => true):
    def tryAccess(state: GameContext): (Option[Area], String) =
        if !condition() then
            (None, failMsg)
        else
            (Some(to), "")