package o1.bc3.combat

case class CharacterStats(
    val strength:     Int,
    val dexterity:    Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom:       Int,
    val charisma:     Int):

    def modifier(score: Int): Int =
        score - 10 / 2

    def strengthMod     = modifier(strength)
    def dexterityMod    = modifier(dexterity)
    def constitutionMod = modifier(constitution)
    def intelligenceMod = modifier(intelligence)
    def wisdomMod       = modifier(wisdom)
    def charismaMod     = modifier(charisma)


enum CharacterClass(val baseStats: CharacterStats):
    case Cleric extends CharacterClass(CharacterStats(13, 10, 14, 8,  15, 12))
    case Figher extends CharacterClass(CharacterStats(15, 13, 14, 8,  12, 10))
    case Wisard extends CharacterClass(CharacterStats(8,  14, 13, 15, 12, 10))
    case Rogue  extends CharacterClass(CharacterStats(8,  15, 13, 12, 14, 10))


class Character(val characterClass: CharacterClass):
    var stats = characterClass.baseStats