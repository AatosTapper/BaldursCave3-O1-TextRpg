package o1.bc3

import scala.collection.mutable.Map
import scala.collection.mutable.LinkedHashMap

class Area(var name: String, var description: String, var sideNotes: String = ""):

    // Paths should be shown in a certain order so normal Map isn't good for this
    private val neighbors = LinkedHashMap[String, Path]()
    private val items     = Map[String, Item]()
    private val npcs      = Map[String, NPC]()

    val onEnter = Delegate()

    def addItem(item: Item): Unit               = items += item.name -> item
    def removeItem(itemName: String)            = items.remove(itemName)
    def getItem(itemName: String): Option[Item] = items.get(itemName.toLowerCase)
    def containsItem(itemName: String): Boolean = items.exists(_._1 == itemName)

    def addNpc(npc: NPC): Unit                      = npcs += npc.name.toLowerCase -> npc
    def removeNpc(npcName: String)                  = npcs.remove(npcName.toLowerCase)
    def getNpc(npcName: String): Option[NPC]        = npcs.get(npcName.toLowerCase)
    def containsNpc(npcName: String): Boolean       = npcs.exists(_._1 == npcName.toLowerCase)
    def hostileCombatNpcs: Vector[combat.Character] = npcs.map((name, npc) => npc.characterData).filter(_.isBadGuy).toVector

    def removeDeadNpcs(): Unit =
        def dropLoot(npc: NPC) =
            npc.loot.foreach { item =>
                addItem(item)
                ContextProvider.get.roundEvents += Event(s"${npc.name} dropped a ${item.name}.")
            }

        npcs.filter(!_._2.characterData.isAlive).foreach((name, npc) => dropLoot(npc))
        npcs.filterInPlace((name, npc) => npc.characterData.isAlive)

    def neighbor(direction: String) = neighbors.get(direction)

    def setNeighbor(direction: String, neighbor: Path) =
        neighbors += direction -> neighbor

    def setNeighbors(exits: Vector[(String, Path)]) =
        neighbors ++= exits

    def fullDescription: String =
        val exitList = "\n\nPaths available:    " + this.neighbors.keys.mkString(",    ")
        this.description + s"\n\n$sideNotes" + getItemList + getNpcsList + exitList

    private def getItemList: String =
        if items.nonEmpty then
            var str = "\nItems in room:"
            items.foreach((name, item) => str += s"    $name")
            str
        else
            ""

    private def getNpcsList =
        if npcs.nonEmpty then
            var str = "\nCharacters in room:"
            npcs.foreach((name, npc) => str += s"    ${npc.name}")
            str
        else
            ""

    override def toString = this.name + ": " + this.description.replaceAll("\n", " ").take(150)

end Area

