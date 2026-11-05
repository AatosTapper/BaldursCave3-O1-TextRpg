package o1.bc3.combat

object PlayerClassIntroduction:
    val fighter = "Fighters rely primarily on Strength to deal physical damage. They are durable warriors who excel in close combat and can withstand significant punishment. A good choice for players who prefer straightforward combat and survivability."
    val wizard  = "Wizards use Intelligence to cast powerful spells. They can deal substantial magical damage and manipulate the battlefield, but are generally fragile and rely on their abilities to stay out of danger. A good choice for players who enjoy powerful magic and tactical decisions."
    val rogue   = "Rogues rely primarily on Dexterity to attack with precision and avoid danger. They specialize in quick attacks, exploiting enemy weaknesses, and evading incoming damage. A good choice for players who prefer agility and opportunistic combat."


object DefaultCharacters:
    def cleric(c: CharacterClass)  = new Character(c, Armor.Medium(14))
    def fighter(c: CharacterClass) = new Character(c, Armor.Heavy(17))
    def wizard(c: CharacterClass)  = new Character(c, Armor.None(10))
    def rogue(c: CharacterClass)   = new Character(c, Armor.Light(12))
