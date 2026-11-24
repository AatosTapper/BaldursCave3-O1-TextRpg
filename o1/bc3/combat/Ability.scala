package o1.bc3.combat

trait Ability(val name: String, val desc: String, val encounterUsageLimit: Option[Int]):
    private var usesLeft = encounterUsageLimit.getOrElse(0)

    def resetUses() = usesLeft = encounterUsageLimit.getOrElse(0)

    def available(user: Character): Boolean =
        hasActionFor(user) &&
        encounterUsageLimit.forall(_ => usesLeft > 0) &&
        canUseNow(user)


    def isTargetValid(user: Character, receiver: Character): Boolean // Whether ability can be used on this target

    def hitsAllTargets: Boolean  = false
    def usesBonusAction: Boolean = false
    def isHealing: Boolean       = false // Used by enemy Ai only

    /**
      * Caller must check if ability is available and targets are valid before calling this
      * Failing to do so is undefined behavior
      */
    def use(user: Character, receivers: Seq[Character]): String =
        spendAction(user)
        if encounterUsageLimit.isDefined then
            usesLeft -= 1
        onUse(user, receivers)


    def usesLeftInfo: String =
        encounterUsageLimit match
            case Some(limit) => s"${usesLeft}/$limit Uses remaining"
            case None => "Unlimited usage"

    def usagesInfo: String =
        encounterUsageLimit match
            case Some(limit) => s"$limit ${if limit == 1 then "Use" else "Uses"} per encounter"
            case None => "Unlimited usage"

    def costInfo: String = if usesBonusAction then "1 BA" else "1 A"


    protected def canUseNow(user: Character): Boolean
    protected def onUse(user: Character, receivers: Seq[Character]): String

    private def hasActionFor(user: Character): Boolean =
        if usesBonusAction then
            user.currBonusActions > 0
        else
            user.currActions > 0

    private def spendAction(user: Character): Unit =
        if usesBonusAction then
            user.currBonusActions -= 1
        else
            user.currActions -= 1

end Ability
