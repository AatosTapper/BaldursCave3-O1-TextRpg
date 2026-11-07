package o1.bc3.combat



//
// Cleric abilities
//

class HealingRune extends Ability("Healing Rune", "Restores 2d8 + WIS modifier HP to yourself or an ally.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end HealingRune

class RunicBinding extends Ability("Runic Binding", "Casts a binding rune that ensnares an enemy. Target failing a Strength saving throw becomes restrained for one round, giving attacks against it advantage.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end RunicBinding

class SacredFlame extends Ability("Sacred Flame", "Calls down magical fire, dealing 1d8 radiant damage to an enemy that fails a DEX saving throw.", None):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end SacredFlame




//
// Fighter abilities
//

class PowerStrike extends Ability("Power Strike", "Performs a powerful melee attack, dealing an additional 1d8 damage.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end PowerStrike

class ShieldBash extends Ability("Shield Bash", "Deals 1d6 damage and forces a STR saving throw. Failure causes the enemy to become staggered, giving it disadvantage on its next attack.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end ShieldBash

class SecondWind extends Ability("Second Wind", "Restores 1d10 + fighter level (3) HP to yourself.", Some(1)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end SecondWind




//
// Wizard abilities
//

class ArcaneBolt extends Ability("Arcane Bolt", "Fires a projectile of magical energy, dealing 1d10 force damage to an enemy.", None):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end ArcaneBolt

class FrostBind extends Ability("Frost Bind", "Deals 1d6 cold damage and forces a DEX saving throw. Failure slows the target for one round.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end FrostBind

class Fireburst extends Ability("Fireburst", "Creates an explosion of flames, dealing 3d6 fire damage to all enemies. A successful DEX saving throw halves the damage.", Some(1)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end Fireburst




//
// Rogue abilities
//

class Feint extends Ability("Feint", "Performs a deceptive manuver, gaining advantage on the next attack roll.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end Feint

class EvasiveRoll extends Ability("Evasive Roll", "Performs an evasive maneuver, granting advantage on the next DEX saving throw and +2 AC against the next incoming attack.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end EvasiveRoll

class PoisonedBlade extends Ability("Poisoned Blade", "Coats your weapon in poison. Your next successful weapon attack deals an additional 1d6 poison damage and forces a CON saving throw to resist being poisoned.", Some(2)):
    override def isTargetValid(receiver: Character): Boolean = true
    override protected def canUseNow(user: Character): Boolean = true
    override protected def onUse(user: Character, receivers: Seq[Character]): String = ""
end PoisonedBlade