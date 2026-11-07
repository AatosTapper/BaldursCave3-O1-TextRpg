package o1.bc3.combat

trait Ability(val name: String, val desc: String, val encounterUsageLimit: Option[Int]):
    private var usesLeft = encounterUsageLimit.getOrElse(0)

    def available(user: Character): Boolean =
        encounterUsageLimit.forall(_ => usesLeft > 0) &&
        canUseNow(user)


    def isTargetValid(receiver: Character): Boolean // Whether ability can be used on this target

    /**
      * Caller must check if ability is available and targets are valid before calling this
      * Failing to do so may result in undefined behavior
      */
    def use(user: Character, receivers: Seq[Character]): String =
        if encounterUsageLimit.isDefined then
            usesLeft -= 1
        onUse(user, receivers)


    /**
      * Shown next to the name
      * For example:
      *
      * Healing rune (1/2 Uses remaining)
      *     *description about spell effects*
      */
    def usesLeftInfo: String =
        encounterUsageLimit match
            case Some(limit) => s"${usesLeft}/$limit Uses remaining"
            case None => "Unlimited usage"

    def usagesInfo: String =
        encounterUsageLimit match
            case Some(limit) => s"$limit ${if limit == 1 then "Use" else "Uses"} per encounter"
            case None => "Unlimited usage"


    protected def canUseNow(user: Character): Boolean
    protected def onUse(user: Character, receivers: Seq[Character]): String

end Ability
