package o1.bc3

/**
  * Player and the companion, used for combat and display purposes
  */
class Party:
    var playerData: Option[combat.Character] = None
    var garnData:   Option[combat.Character] = None

    def asVector: Vector[combat.Character] = Vector(playerData, garnData).flatten

    def description: String =
        def characterDesc(name: String, c: combat.Character): String =
            s"    $name:\n        ${c.characterClass}\n        ${c.statusDesc}\n\n"

        playerData match
            case Some(p) =>
                "Your party:\n" +
                characterDesc("You", p) +
                garnData.map(garn => characterDesc(NPCs.garn.name, garn)).getOrElse("")
            case None => "No members"