package net.lordofthetimes.characterCard.commands;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.GreedyStringArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import net.lordofthetimes.characterCard.CharacterCard;
import net.lordofthetimes.characterCard.database.DatabaseManager;
import net.lordofthetimes.characterCard.utils.MessageSender;
import org.apache.logging.log4j.util.TriConsumer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;
import java.util.function.BiConsumer;

public class CharacterCommandAdmin {

    private final CharacterCard plugin;
    private final DatabaseManager db;
    private final HashMap<UUID, Long> lastUse = new HashMap<>();
    private final YamlDocument config;

    private String ageMode;

    public String nameMessage;
    public String ageMessage;
    public String raceMessage;
    public String genderMessage;
    public String religionMessage;
    public String descriptionMessage;
    public String loreMessage;
    public String landsTownsMessage;
    public String landsNationsMessage;
    public String townyTownMessage;
    public String townyNationMessage;

    public String tanTownMessage;
    public String tanRegionMessage;
    public String tanNationMessage;

    public CharacterCommandAdmin(CharacterCard plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
        this.config = plugin.config;

        loadCharacterConfig();

        CommandAPICommand character =  new CommandAPICommand("charactercard-admin")
                .withPermission("charactercard.admin")
                .withAliases("card-admin", "profile-admin")
                .withSubcommand(
                        new CommandAPICommand("clear")
                                .withPermission("charactercard.character.clear")
                                .withArguments(new StringArgument("player")
                                        .replaceSuggestions(suggestPlayers())
                                        .withPermission("charactercard.admin.clear"))
                                .executes((sender,args)->{
                                    if(sender.hasPermission("charactercard.admin.clear")){
                                        executeCommandClear(args.get("player").toString(),sender, this::clearData);
                                    }
                                })
                );


        CommandAPICommand characterSet = new CommandAPICommand("set")
                .withPermission("charactercard.admin.set");

        if(config.getBoolean("name.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("name")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("name"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("name"),sender, this::setName);
                            })
            );
        }

        if(ageMode.equals("SET") && config.getBoolean("age.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("age")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("age"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("age"),sender, this::setAge);
                            })
            );
        }

        if(config.getBoolean("race.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("race")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                    .replaceSuggestions(suggestPlayers())
                                    .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("race"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("race"),sender, this::setRace);
                            })
            );
        }

        if(config.getBoolean("gender.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("gender")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("gender"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("gender"),sender, this::setGender);
                            })             );
        }

        if(config.getBoolean("religion.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("religion")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("religion"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("religion"),sender, this::setReligion);
                            })             );
        }

        if(config.getBoolean("description.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("description")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("description"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("description"),sender, this::setDescription);
                            })             );
        }

        if(config.getBoolean("lore.enabled")){
            characterSet.withSubcommand(
                    new CommandAPICommand("lore")
                            .withPermission("charactercard.admin.set")
                            .withArguments(new StringArgument("player")
                                            .replaceSuggestions(suggestPlayers())
                                            .withPermission("charactercard.admin.set"),
                                    new GreedyStringArgument("lore"))
                            .executes((sender,args) -> {
                                executeCommand((String)args.get("player"), (String) args.get("lore"),sender, this::setLore);
                            })             );
        }

        character.withSubcommand(characterSet).register();

    }


    private void setName(CommandSender sender, OfflinePlayer offlinePlayer, String name){

        if(plugin.essentialsXEnabled){
            plugin.essentials.updateNickname(offlinePlayer,name);
        }

        db.updateName(name.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (success) {
                    MessageSender.sendMessage(sender,"<green>Character name has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save name for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setLore(CommandSender sender, OfflinePlayer offlinePlayer, String lore){

        db.updateLore(lore.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character lore has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save lore for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setAge(CommandSender sender, OfflinePlayer offlinePlayer, String age){

        db.updateAge(age.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character age has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save age for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setRace(CommandSender sender, OfflinePlayer offlinePlayer, String updateRace){

        db.updateRace(updateRace.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character race has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save race for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setDescription(CommandSender sender, OfflinePlayer offlinePlayer, String description){

        db.updateDescription(description.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character description has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save description for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setGender(CommandSender sender, OfflinePlayer offlinePlayer, String gender){

        db.updateGender(gender.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character gender has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save gender for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void setReligion(CommandSender sender, OfflinePlayer offlinePlayer, String religion){

        db.updateReligion(religion.replaceAll("&(#[0-9a-fA-F]{6}|[0-9a-fk-orA-FK-OR])", ""),offlinePlayer.getUniqueId()).thenAccept(success ->{
            Bukkit.getScheduler().runTask(plugin, () -> {
                if(success) {
                    MessageSender.sendMessage(sender,"<green>Character religion has been set for " + offlinePlayer.getName() + "!</green>");
                } else {
                    MessageSender.sendMessage(sender,"<red>Failed to save gender for " + offlinePlayer.getName() + "!</red>");
                }
            });
        });
    }

    private void clearData(CommandSender sender, OfflinePlayer player){
        if(plugin.essentialsXEnabled){
            plugin.essentials.updateNickname(player,null);
        }
        db.clearPlayerDataCache(player.getUniqueId());
        db.resetPlayerData(player.getUniqueId());
        MessageSender.sendMessage(sender,"<yellow>Character data was cleared to default state for " + player.getName() + "!</yellow>");
    }

    private void executeCommandClear(String arg, CommandSender sender, BiConsumer<CommandSender, OfflinePlayer> command){

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            Player online = Bukkit.getPlayerExact(arg);
            OfflinePlayer offlinePlayer = online != null ? online : Bukkit.getOfflinePlayer(arg);

            boolean offline = !offlinePlayer.isOnline();

            if (!offlinePlayer.hasPlayedBefore() && offline) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    MessageSender.sendMessage(sender, "<yellow>Player " + arg + " has never joined the server before!</yellow>");
                });
                return;
            }
            command.accept(sender, offlinePlayer);
        });

    }

    private void executeCommand(String playerName, String value,CommandSender sender, TriConsumer<CommandSender, OfflinePlayer, String> command){

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

            Player online = Bukkit.getPlayerExact(playerName);
            OfflinePlayer offlinePlayer = online != null ? online : Bukkit.getOfflinePlayer(playerName);

            boolean offline = !offlinePlayer.isOnline();

            if (!offlinePlayer.hasPlayedBefore() && offline) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    MessageSender.sendMessage(sender, "<yellow>Player " + playerName + " has never joined the server before!</yellow>");
                });
                return;
            }
            else{
                command.accept(sender,offlinePlayer,value);
            }

        });
    }

    private ArgumentSuggestions<CommandSender> suggestPlayers(){
        return ArgumentSuggestions.strings(info ->
                Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .toArray(String[]::new));
    }

    public void loadCharacterConfig(){
        this.ageMode = plugin.config.getString("age.mode");

        this.nameMessage = plugin.config.getString("name.message");
        this.ageMessage = plugin.config.getString("age.message");
        this.raceMessage = plugin.config.getString("race.message");
        this.genderMessage = plugin.config.getString("gender.message");
        this.religionMessage = plugin.config.getString("religion.message");
        this.descriptionMessage = plugin.config.getString("description.message");
        this.loreMessage = plugin.config.getString("lore.message");
        this.landsTownsMessage = plugin.config.getString("lands.townsMessage");
        this.landsNationsMessage = plugin.config.getString("lands.nationsMessage");
        this.townyTownMessage = plugin.config.getString("towny.townMessage");
        this.townyNationMessage = plugin.config.getString("towny.nationMessage");
        this.tanTownMessage = plugin.config.getString("tan.townMessage");
        this.tanRegionMessage = plugin.config.getString("tan.regionMessage");
        this.tanNationMessage = plugin.config.getString("tan.nationMessage");
    }

}
