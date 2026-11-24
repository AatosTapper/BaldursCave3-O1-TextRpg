package o1.bc3

class Item(
    val name: String,
    val description: String,
    val onUse: Option[combat.Character => String] = None):

    override def toString = this.name
