_This repository is the final project for Aalto o1 programming course_

# In general:

I decided to implement a simplified Dungeons & Dragons system for this game.
The DND engine is in "combat" subdirectory, everything related to stats, classes (like wizard or rogue, not OOP),
abilities etc. is there. (So it's probably what you want to look at the most.)
The main directory has the other game logic and data. It's based on the original
"Adventure" project but almost everything has changed during development.

As a side note, the Adventure assignment's architecture came to bite me in the ass multiple times as it's
not at all designed to be anything else than "location -> command -> single message -> repeat", so adding stuff
like dialogue, multiple messages (events like "key used") and character class selection, required me to
refactor the GUI system, action system, player system and much more...


# On AI:
- AI was used for inspiration and co-writing on in-game text AKA. thematic/lore content.
- AI was NOT used for writing code or systems.
- AI was NOT used for creating the dungeon layout or map image.


# Additional notes:
Almost the whole turn based combat system was done in one day (~6h straight grind) so stuff like PlayerTurnState, Encounter
and combat.Character may be a bit messy. A lot of this was also due to the original Adventure assignment's bad architecture