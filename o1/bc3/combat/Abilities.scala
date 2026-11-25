package o1.bc3.combat

/**
  *
  * Greetings for TA!
  * This file contains mainly tedious implementations for the 12 main abilities.
  * The code is a little convoluted but there's really no better way because there are specific
  * definitions on how each ability works in DND, and sometimes there just isn't a very clean way to implement them in code
  *
  */

//
// Cleric abilities
//

class HealingRune extends Ability("Healing Rune", "Restores 2d8 + WIS modifier HP to yourself or an ally.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user.isBadGuy == receiver.isBadGuy && receiver.isAlive
    override protected def canUseNow(user: Character): Boolean = true
    override def isHealing: Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        def applyOnTarget(target: Character): String =
            val amount = math.max(D8.roll + D8.roll + user.stats.wisMod, 1)
            val healed = target.applyHp(amount)
            val who = if target == user then user.themselves else target.objName
            s"${user.does("trace", "traces")} a glowing rune over $who, restoring $healed HP (${target.hp}/${target.maxHp} HP)."

        receivers.map(applyOnTarget(_)).mkString("\n")


class RunicBinding extends Ability("Runic Binding", "Casts a binding rune that ensnares an enemy. Target failing a Strength saving throw becomes restrained for one round, giving attacks against it advantage.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user.isBadGuy != receiver.isBadGuy && receiver.isAlive
    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        def applyOnTarget(target: Character): String =
            val dc = Rules.spellSaveDC(user, _.wisMod)
            val (saved, saveText) = Rules.savingThrow(target, "STR", _.strMod, dc)

            if saved then
                s"$saveText. ${target.does("tear", "tears")} free of the runic chains!"
            else
                target.addEffect(Restrained())
                s"$saveText. Glowing chains bind ${target.objName}! Attacks against ${target.them} have advantage."

        receivers.map(applyOnTarget(_)).mkString("\n")


class SacredFlame extends Ability("Sacred Flame", "Calls down magical fire, dealing 1d8 + WIS modifier radiant damage to an enemy that fails a DEX saving throw.", None):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user.isBadGuy != receiver.isBadGuy && receiver.isAlive
    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        val dc = Rules.spellSaveDC(user, _.wisMod)

        receivers.map { target =>
            val (saved, saveText) = Rules.savingThrow(target, "DEX", _.dexMod, dc)

            if saved then
                s"$saveText. ${target.does("dodge", "dodges")} the flame!"
            else
                val dealt = -target.applyHp(-(D8.roll + user.stats.wisMod))
                s"$saveText. Radiant fire engulfs ${target.objName} for $dealt damage (${target.hp}/${target.maxHp} HP)."
        }.mkString("\n")





//
// Fighter abilities
//

class PowerStrike extends Ability("Power Strike", "Performs a powerful melee attack, dealing an additional 1d8 damage.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user.isBadGuy != receiver.isBadGuy && receiver.isAlive
    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        receivers.map(target => user.resolveAttack(target, s"Power Strike (${user.weapon.name})", () => D8.roll)).mkString("\n")


class ShieldBash extends Ability("Shield Bash", "Deals 1d6 damage and forces a STR saving throw. Failure causes the enemy to become staggered, giving it disadvantage on its next attack.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user.isBadGuy != receiver.isBadGuy && receiver.isAlive
    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        val dc = Rules.spellSaveDC(user, _.strMod)

        receivers.map { target =>
            val dealt = -target.applyHp(-D6.roll)
            val bashText = s"${user.name} slams a shield into ${target.name} for $dealt damage (${target.hp}/${target.maxHp} HP)."

            if !target.isAlive then
                bashText
            else
                val (saved, saveText) = Rules.savingThrow(target, "STR", _.strMod, dc)
                if saved then
                    s"$bashText\n$saveText. ${target.does("keep", "keeps")} ${target.their} footing."
                else
                    target.addEffect(Staggered())
                    s"$bashText\n$saveText. ${target.does("are", "is")} staggered!"
        }.mkString("\n")


class SecondWind extends Ability("Second Wind", "Restores 1d10 + fighter level (3) HP to yourself.", Some(1)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user == receiver
    override protected def canUseNow(user: Character): Boolean = user.hp < user.maxHp
    override def usesBonusAction: Boolean = true
    override def isHealing: Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        val healed = user.applyHp(D10.roll + 3)
        s"${user.does("catch", "catches")} a second wind, restoring $healed HP (${user.hp}/${user.maxHp} HP)."




//
// Wizard abilities
//

class ArcaneBolt extends Ability("Arcane Bolt", "Fires a projectile of magical energy, dealing 1d10 force damage to an enemy.", None):
    override def isTargetValid(user: Character, receiver: Character): Boolean =
        user.isBadGuy != receiver.isBadGuy && receiver.isAlive

    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        receivers.map(target => user.spellAttack(target, "Arcane Bolt", _.intMod, () => D10.roll)).mkString("\n")


class FrostBind extends Ability("Frost Bind", "Deals 1d6 cold damage and forces a DEX saving throw. Failure slows the target for one round.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean =
        user.isBadGuy != receiver.isBadGuy && receiver.isAlive

    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        val dc = Rules.spellSaveDC(user, _.intMod)

        receivers.map { target =>
            val dealt = -target.applyHp(-D6.roll)
            val frostText = s"Frost crawls over ${target.objName}, dealing $dealt cold damage (${target.hp}/${target.maxHp} HP)."

            if !target.isAlive then
                frostText
            else
                val (saved, saveText) = Rules.savingThrow(target, "DEX", _.dexMod, dc)
                if saved then
                    s"$frostText\n$saveText. ${target.does("shake", "shakes")} off the ice."
                else
                    target.addEffect(Slowed())
                    s"$frostText\n$saveText. ${target.does("are", "is")} slowed! (-2 AC)"
        }.mkString("\n")


class Fireburst extends Ability("Fireburst", "Creates an explosion of flames, dealing 3d6 fire damage to all enemies. A successful DEX saving throw halves the damage.", Some(1)):
    override def isTargetValid(user: Character, receiver: Character): Boolean =
        user.isBadGuy != receiver.isBadGuy && receiver.isAlive

    override def hitsAllTargets: Boolean = true

    override protected def canUseNow(user: Character): Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        val dc = Rules.spellSaveDC(user, _.intMod)
        val rolled = D6.roll + D6.roll + D6.roll

        val lines = receivers.map { target =>
            val (saved, saveText) = Rules.savingThrow(target, "DEX", _.dexMod, dc)
            val damage            = if saved then rolled / 2 else rolled
            val dealt             = -target.applyHp(-damage)
            val result            = if saved then "half damage" else "full damage"
            s"    $saveText → $result: ${target.does("take", "takes")} $dealt fire damage (${target.hp}/${target.maxHp} HP)."
        }

        val where = if user.isBadGuy then "your party" else "the enemies"
        s"${user.does("conjure", "conjures")} a Fireburst! Flames erupt around $where! ($rolled fire damage)\n" + lines.mkString("\n")





//
// Rogue abilities
//

class Feint extends Ability("Feint", "Performs a deceptive manuver, gaining advantage on the next attack roll.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user == receiver
    override protected def canUseNow(user: Character): Boolean = !user.feintReady
    override def usesBonusAction: Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        user.feintReady = true
        s"${user.does("feint", "feints")}, looking for an opening. Next attack has advantage."


class EvasiveRoll extends Ability("Evasive Roll", "Performs an evasive maneuver, granting advantage on the next DEX saving throw and +2 AC against the next incoming attack.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user == receiver
    override protected def canUseNow(user: Character): Boolean = !(user.evasiveAcReady && user.evasiveSaveReady)
    override def usesBonusAction: Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        user.evasiveAcReady = true
        user.evasiveSaveReady = true
        s"${user.does("roll", "rolls")} into a defensive stance. +2 AC against the next attack and advantage on the next DEX save."



class PoisonedBlade extends Ability("Poisoned Blade", "Coats your weapon in poison. Your next successful weapon attack deals an additional 1d6 poison damage and forces a CON saving throw to resist being poisoned.", Some(2)):
    override def isTargetValid(user: Character, receiver: Character): Boolean = user == receiver
    override protected def canUseNow(user: Character): Boolean = !user.bladePoisoned
    override def usesBonusAction: Boolean = true

    override protected def onUse(user: Character, receivers: Seq[Character]): String =
        user.bladePoisoned = true
        s"${user.does("coat", "coats")} ${user.their} ${user.weapon.name.toLowerCase} in poison."