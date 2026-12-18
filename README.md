##  **Character Cards**

Character Card is a plugin that provides an immersive way for players to build and display personal character cards on your server. Designed for roleplay-focused communities, it introduces character card that store information such as name, age, race, lore, gender, and custom descriptions. Players can access their cards in multiple ways, edit it and view other player's cards. You can also shift click players to see their character card!

There is also integrated local chat, that allows players to talk locally and roleplay without sending everything on global chat, with a command that allows spying on all local chats to ease in moderation

Plugin also provides Lands and Placeholder api optional dependency, allowing character cards to contain information from different plugins on the server

With the essentialsX compatibility, players nickname can be changed based on the name set in the Character Card and optionally /realname command can get support for tab completion, special characters and spaces

You can also shift click on players to see their character cards

Every line of the character card is changeable in the config, with a placeholder for player's values

Players can also use MiniMessage formatting to add color and effects to the text

## If you have any issues, you can join a [discord server](https://discord.gg/RSu4UAbEUW) or open an issue on [github](https://github.com/lordofthetimes/CharacterCards/issues)

![Example image of character card](https://cdn.modrinth.com/data/bmeFJq7B/images/89099f14ee30ea69dfb1553b90ab7cec777724b9.png)
![Statistics](https://bstats.org/signatures/bukkit/CharacterCards.svg)

### Commands:
```
/charactercard-reload - reload config (diasbling commands or changing db settings requires restart!)
/character help
/character book <player> - opens a character card in form of a bug gui
/character chat <player> - shows character card as formatted chat message
/character clear  - clears your character card
/character set <name;age;race;description;lore> <value> - allows players to set their data for character card
/local (message) - without argument it toggles on|off local chat and with argument it sends message in local chat with default radius of 100
/localspy - spy on all messages in local chat
/charactercard-admin clear <player> - clears character card foor another player
/charactercard-admin set <name;age;race;description;lore> <player> <value> - set data for character card of another player
```
### Permissions
```
charactercard.reload
charactercard.character
charactercard.character.set
charactercard.character.book
charactercard.character.chat
charactercard.character.help
charactercard.character.clear.self
charactercard.character.clear.others
charactercard.updateinfo
charactercard.local
charactercard.localspy
charactercard.realname
charactercard.admin
charactercard.admin.clear
charactercard.admin.set
```
### Placeholders (PAPI)
```
%charactercard_name%
%charactercard_age%
%charactercard_race%
%charactercard_description%
%charactercard_lore%
%charactercard_gender%
%charactercard_religion%

%charactercard_name_plain%
%charactercard_age_plain%
%charactercard_race_plain%
%charactercard_description_plain%
%charactercard_lore_plain%
%charactercard_gender_plain%
%charactercard_religion_plain%
```

# DOWNLOAD HERE [Modrinth](https://modrinth.com/plugin/character-cards)