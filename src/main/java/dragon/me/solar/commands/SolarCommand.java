package dragon.me.solar.commands;

import dragon.me.solar.Solar;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.configs.records.KitEditorLocationRecord;
import dragon.me.solar.configs.records.LobbyRecord;
import io.github.khstov.stringveil.annotations.Obfuscate;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

@Obfuscate
public class SolarCommand {

    private final ConfigManager configManager;
    private final MiniMessage miniMessage;

    public SolarCommand(ConfigManager configManager, MiniMessage miniMessage) {

        this.configManager = configManager;
        this.miniMessage = miniMessage;
    }

    @Command("solar setlobby")
    @Permission("solar.setlobby")
    public void setLobby(CommandSourceStack stack) {

        if (!(stack.getSender() instanceof Player player)) {
            stack.getSender()
                    .sendMessage(Solar.miniMessage.deserialize(
                            Solar.configManager.languageRecord().consoleCantRun(),
                            Placeholder.parsed(
                                    "prefix",
                                    Solar.configManager.languageRecord().prefix())));
            return;
        }

        LobbyRecord lobby = new LobbyRecord(
                player.getLocation().getX(),
                player.getLocation().getY(),
                player.getLocation().getZ(),
                player.getLocation().getYaw(),
                player.getLocation().getPitch(),
                player.getWorld().getName());

        Solar.configManager.setLobbyLocation(lobby);

        player.sendMessage(Solar.miniMessage.deserialize(
                Solar.configManager.languageRecord().lobbySet(),
                Placeholder.parsed(
                        "prefix", Solar.configManager.languageRecord().prefix())));
    }

    @Command("solar setkiteditor")
    @Permission("solar.setkiteditor")
    public void setKitEditor(CommandSourceStack stack) {

        if (!(stack.getSender() instanceof Player player)) {
            stack.getSender()
                    .sendMessage(Solar.miniMessage.deserialize(
                            Solar.configManager.languageRecord().consoleCantRun(),
                            Placeholder.parsed(
                                    "prefix",
                                    Solar.configManager.languageRecord().prefix())));
            return;
        }

        KitEditorLocationRecord loc = new KitEditorLocationRecord(
                player.getLocation().getX(),
                player.getLocation().getY(),
                player.getLocation().getZ(),
                player.getLocation().getYaw(),
                player.getLocation().getPitch(),
                player.getWorld().getName());

        Solar.configManager.setKitEditorLocation(loc);

        player.sendMessage(Solar.miniMessage.deserialize(
                Solar.configManager.languageRecord().kitEditorSet(),
                Placeholder.parsed(
                        "prefix", Solar.configManager.languageRecord().prefix())));
    }

    @Command("solar reload")
    @Permission("solar.reload")
    public void reload(CommandSourceStack stack) {

        if (!(stack.getSender() instanceof Player player)) {
            stack.getSender()
                    .sendMessage(Solar.miniMessage.deserialize(
                            Solar.configManager.languageRecord().consoleCantRun(),
                            Placeholder.parsed(
                                    "prefix",
                                    Solar.configManager.languageRecord().prefix())));
            return;
        }

        try {
            Solar.configManager.reloadAll();
            player.sendMessage(Solar.miniMessage.deserialize(
                    "<prefix><gray>Configuration reloaded.</gray>",
                    Placeholder.parsed(
                            "prefix", Solar.configManager.languageRecord().prefix())));
        } catch (Exception e) {
            e.printStackTrace();
            player.sendMessage(Solar.miniMessage.deserialize(
                    "<prefix><red>Failed to reload configuration.</red>",
                    Placeholder.parsed(
                            "prefix", Solar.configManager.languageRecord().prefix())));
        }
    }

    @Command("solar maintenance")
    @Permission("solar.maintanance")
    public void maintenance(CommandSourceStack stack) {

        if (stack.getSender() instanceof Player p) {

            Solar.MAINTENANCE_MODE = !Solar.MAINTENANCE_MODE;

            p.sendMessage(Solar.miniMessage.deserialize(
                    Solar.configManager.languageRecord().maintenanceChanged(),
                    Placeholder.parsed(
                            "prefix", Solar.configManager.languageRecord().prefix()),
                    Placeholder.parsed("status", Solar.MAINTENANCE_MODE ? "<b>ON</b>" : "<b>OFF</b>")));

        } else {

            stack.getSender()
                    .sendMessage(Solar.miniMessage.deserialize(
                            Solar.configManager.languageRecord().consoleCantRun(),
                            Placeholder.parsed(
                                    "prefix",
                                    Solar.configManager.languageRecord().prefix())));

            return;
        }
    }

    @Command("solar")
    public void noArgCommand(CommandSourceStack stack) {

        List<String> unparsed = configManager.languageRecord().solarHelp();

        for (String s : unparsed) {

            stack.getSender()
                    .sendMessage(miniMessage.deserialize(
                            s,
                            Placeholder.parsed(
                                    "prefix", configManager.languageRecord().prefix())));
        }
    }

    @Command("solar help")
    public void helpCommand(CommandSourceStack stack) {

        List<String> unparsed = configManager.languageRecord().solarHelp();

        for (String s : unparsed) {

            stack.getSender()
                    .sendMessage(miniMessage.deserialize(
                            s,
                            Placeholder.parsed(
                                    "prefix", configManager.languageRecord().prefix())));
        }
    }
}
